package com.nexus.launcher.installer

import com.nexus.launcher.catalog.GameVersion
import com.nexus.launcher.catalog.InstallProgress
import com.nexus.launcher.catalog.InstalledGame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Downloads official Mojang client, library artifacts and asset objects.
 * Native classifiers are deliberately not installed here: Android needs an
 * Android-compatible runtime/native layer before the game can be launched.
 */
class GameInstaller(private val filesDirectory: File) {
    suspend fun install(
        version: GameVersion,
        onProgress: (InstallProgress) -> Unit = {}
    ): InstalledGame = withContext(Dispatchers.IO) {
        require(version.id.matches(Regex("[A-Za-z0-9._-]+"))) { "Invalid Minecraft version id" }

        val root = File(filesDirectory, "nexus/game").canonicalFile
        val versionDir = safeChild(root, "versions/${version.id}")
        val librariesDir = safeChild(root, "libraries")
        val assetsDir = safeChild(root, "assets")
        versionDir.mkdirs()
        librariesDir.mkdirs()
        assetsDir.mkdirs()

        val versionJsonFile = File(versionDir, "${version.id}.json")
        val versionJsonText = getText(version.url)
        if (version.sha1.isNotBlank()) {
            require(sha1(versionJsonText.toByteArray()) == version.sha1.lowercase()) {
                "Minecraft version metadata SHA-1 mismatch"
            }
        }
        writeAtomically(versionJsonFile, versionJsonText.toByteArray())
        val metadata = JSONObject(versionJsonText)

        val client = metadata.getJSONObject("downloads").getJSONObject("client")
        val assetIndex = metadata.getJSONObject("assetIndex")
        val assetIndexId = assetIndex.getString("id")
        val indexFile = safeChild(assetsDir, "indexes/$assetIndexId.json")
        val indexUrl = assetIndex.getString("url")
        val libraries = metadata.optJSONArray("libraries")
        val libraryArtifacts = buildList {
            if (libraries != null) {
                for (i in 0 until libraries.length()) {
                    val library = libraries.getJSONObject(i)
                    if (!isAllowedOnAndroid(library)) continue
                    val artifact = library.optJSONObject("downloads")?.optJSONObject("artifact") ?: continue
                    val path = artifact.optString("path")
                    val url = artifact.optString("url")
                    if (path.isBlank() || url.isBlank()) continue
                    add(DownloadItem(url, path, artifact.optString("sha1")))
                }
            }
        }

        val indexText = getText(indexUrl)
        val indexSha1 = assetIndex.optString("sha1")
        if (indexSha1.isNotBlank()) {
            require(sha1(indexText.toByteArray()) == indexSha1.lowercase()) {
                "Asset index SHA-1 mismatch"
            }
        }
        writeAtomically(indexFile, indexText.toByteArray())
        val objects = JSONObject(indexText).getJSONObject("objects")
        val assetItems = buildList {
            val keys = objects.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val hash = objects.getJSONObject(key).getString("hash")
                if (!hash.matches(Regex("[a-fA-F0-9]{40}"))) continue
                add(DownloadItem(
                    url = "https://resources.download.minecraft.net/${hash.substring(0, 2)}/$hash",
                    relativePath = "objects/${hash.substring(0, 2)}/$hash",
                    sha1 = hash
                ))
            }
        }

        val clientItem = DownloadItem(
            url = client.getString("url"),
            relativePath = "versions/${version.id}/${version.id}.jar",
            sha1 = client.optString("sha1")
        )
        // Asset indexes can reference one content hash from multiple logical names.
        // Objects are stored by hash, so each destination must be downloaded only once.
        val allItems = (listOf(clientItem) + libraryArtifacts + assetItems)
            .distinctBy { it.relativePath }
        val totalFiles = allItems.size
        val completed = AtomicInteger(0)
        val bytes = AtomicLong(0L)
        val semaphore = Semaphore(4)

        suspend fun fetch(item: DownloadItem) {
            semaphore.withPermit {
                val destination = safeChild(root, item.relativePath)
                val count = download(item, destination)
                bytes.addAndGet(count)
                val done = completed.incrementAndGet()
                onProgress(InstallProgress(done, totalFiles, bytes.get(), destination.name))
            }
        }

        for (batch in allItems.chunked(48)) {
            coroutineScope {
                batch.map { item -> async(Dispatchers.IO) { fetch(item) } }.awaitAll()
            }
        }

        InstalledGame(
            versionId = version.id,
            gameDirectory = root.absolutePath,
            mainClass = metadata.optString("mainClass"),
            assetIndexId = assetIndexId,
            librariesDirectory = librariesDir.absolutePath,
            filesDownloaded = completed.get()
        )
    }

    private fun isAllowedOnAndroid(library: JSONObject): Boolean {
        val rules = library.optJSONArray("rules") ?: return true
        var allowed = false
        for (i in 0 until rules.length()) {
            val rule = rules.getJSONObject(i)
            val os = rule.optJSONObject("os")
            val nameMatches = os == null || !os.has("name") || os.optString("name") == "linux"
            val arch = os?.optString("arch")
            val deviceArch = System.getProperty("os.arch").orEmpty()
            val archMatches = arch.isNullOrBlank() ||
                (arch == "x86_64" && (deviceArch.contains("64") || deviceArch.contains("amd64"))) ||
                (arch == "x86" && deviceArch.contains("86")) ||
                (arch == "arm64" && (deviceArch.contains("aarch64") || deviceArch.contains("arm64")))
            if (nameMatches && archMatches) {
                allowed = rule.optString("action") == "allow"
            }
        }
        return allowed
    }

    private fun download(item: DownloadItem, destination: File): Long {
        destination.parentFile?.mkdirs()
        if (destination.isFile && destination.length() > 0L) {
            if (item.sha1.isBlank() || sha1(destination) == item.sha1.lowercase()) return 0L
            destination.delete()
        }

        val connection = URL(item.url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "NEXUS-Launcher/0.3")
        val temporary = File(destination.parentFile, destination.name + ".part")
        return try {
            val status = connection.responseCode
            if (status !in 200..299) error("Download failed (HTTP $status): ${item.url}")
            val digest = MessageDigest.getInstance("SHA-1")
            var count = 0L
            connection.inputStream.use { input ->
                FileOutputStream(temporary).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 4)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        count += read
                    }
                    output.fd.sync()
                }
            }
            val actualHash = digest.digest().joinToString("") { "%02x".format(it) }
            if (item.sha1.isNotBlank() && actualHash != item.sha1.lowercase()) {
                error("SHA-1 mismatch for ${destination.name}")
            }
            finalizeFile(temporary, destination)
            count
        } catch (error: Exception) {
            temporary.delete()
            throw error
        } finally {
            connection.disconnect()
        }
    }

    private fun finalizeFile(temporary: File, destination: File) {
        try {
            Files.move(
                temporary.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(
                temporary.toPath(),
                destination.toPath(),
                StandardCopyOption.REPLACE_EXISTING
            )
        }
    }

    private fun getText(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "NEXUS-Launcher/0.3")
        return try {
            val status = connection.responseCode
            if (status !in 200..299) error("Metadata request failed (HTTP $status)")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun writeAtomically(destination: File, data: ByteArray) {
        destination.parentFile?.mkdirs()
        val temporary = File(destination.parentFile, destination.name + ".part")
        FileOutputStream(temporary).use {
            it.write(data)
            it.fd.sync()
        }
        if (destination.exists()) destination.delete()
        check(temporary.renameTo(destination)) { "Could not save ${destination.name}" }
    }

    private fun safeChild(parent: File, relativePath: String): File {
        require(!relativePath.startsWith("/") && !relativePath.contains("\\"))
        val child = File(parent, relativePath).canonicalFile
        require(child.path.startsWith(parent.canonicalPath + File.separator)) {
            "Unsafe install path"
        }
        return child
    }

    private fun sha1(file: File): String = FileInputStream(file).use { input ->
        val digest = MessageDigest.getInstance("SHA-1")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE * 4)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            digest.update(buffer, 0, read)
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha1(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }

    private data class DownloadItem(val url: String, val relativePath: String, val sha1: String)
}
