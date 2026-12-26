package com.nexus.launcher.catalog

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Reads public version metadata from Mojang and loader maintainers.
 * This module discovers versions only; it does not download game files or install loaders.
 */
class VersionCatalogRepository {
    fun gameVersions(): List<GameVersion> {
        val root = JSONObject(getText(MOJANG_MANIFEST))
        val versions = root.getJSONArray("versions")
        return buildList {
            for (i in 0 until versions.length()) {
                val item = versions.getJSONObject(i)
                add(
                    GameVersion(
                        id = item.getString("id"),
                        type = item.optString("type", "unknown"),
                        releaseTime = item.optString("releaseTime"),
                        url = item.getString("url"),
                        sha1 = item.optString("sha1")
                    )
                )
            }
        }
    }

    fun loaderBuilds(loader: Loader, gameVersion: String): List<LoaderBuild> {
        if (loader == Loader.VANILLA) return emptyList()
        return when (loader) {
            Loader.FABRIC -> jsonLoaderBuilds(
                "https://meta.fabricmc.net/v2/versions/loader/$gameVersion",
                loader,
                gameVersion
            ) { it.getJSONObject("loader").getString("version") }
            Loader.QUILT -> jsonLoaderBuilds(
                "https://meta.quiltmc.org/v3/versions/loader/$gameVersion",
                loader,
                gameVersion
            ) { it.getJSONObject("loader").getString("version") }
            Loader.FORGE -> forgeBuilds(gameVersion)
            Loader.NEOFORGE -> neoForgeBuilds(gameVersion)
            Loader.VANILLA -> emptyList()
        }
    }

    private fun jsonLoaderBuilds(
        endpoint: String,
        loader: Loader,
        gameVersion: String,
        versionOf: (JSONObject) -> String
    ): List<LoaderBuild> {
        val array = JSONArray(getText(endpoint))
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(LoaderBuild(loader, versionOf(item), gameVersion))
            }
        }.distinctBy { it.version }
    }

    private fun forgeBuilds(gameVersion: String): List<LoaderBuild> {
        val xml = getText(FORGE_MAVEN)
        val nodes = secureXmlFactory().newDocumentBuilder()
            .parse(xml.byteInputStream())
            .getElementsByTagName("version")
        val allVersions = buildList {
            for (i in 0 until nodes.length) {
                val value = nodes.item(i).textContent.trim()
                val prefix = "$gameVersion-"
                if (value.startsWith(prefix)) add(value.removePrefix(prefix))
            }
        }.distinct().sortedDescending()

        // Keep recommended/latest promotions at the top when available.
        val promotions = JSONObject(getText(FORGE_PROMOTIONS)).optJSONObject("promos")
        val preferred = listOf(
            promotions?.optString("$gameVersion-recommended", "").orEmpty(),
            promotions?.optString("$gameVersion-latest", "").orEmpty()
        ).filter { it.isNotBlank() }
        val ordered = (preferred + allVersions).distinct()
        return ordered.map { LoaderBuild(Loader.FORGE, it, gameVersion) }
    }

    private fun neoForgeBuilds(gameVersion: String): List<LoaderBuild> {
        // NeoForge artifact versions follow the Minecraft minor line, e.g. 21.1.x.
        val parts = gameVersion.split(".")
        if (parts.size < 2 || parts[0] != "1") return emptyList()
        val minor = parts[1]
        val patch = parts.getOrNull(2)
        val family = when {
            minor == "20" && patch != null && patch in setOf("1", "2", "4") -> "20.$patch."
            minor == "21" && patch != null -> "21.$patch."
            minor == "21" && patch == null -> "21."
            else -> return emptyList()
        }

        val xml = getText(NEOFORGE_MAVEN)
        val nodes = secureXmlFactory().newDocumentBuilder()
            .parse(xml.byteInputStream())
            .getElementsByTagName("version")
        val versions = buildList {
            for (i in 0 until nodes.length) {
                val value = nodes.item(i).textContent.trim()
                if (value.startsWith(family)) add(value)
            }
        }.distinct().sortedDescending()
        return versions.map { LoaderBuild(Loader.NEOFORGE, it, gameVersion) }
    }

    private fun secureXmlFactory(): DocumentBuilderFactory =
        DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }

    private fun getText(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        connection.connectTimeout = 12_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("User-Agent", "NEXUS-Launcher/0.2 (version metadata)")
        return try {
            val status = connection.responseCode
            if (status !in 200..299) error("Metadata server returned HTTP $status")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val MOJANG_MANIFEST =
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
        const val FORGE_PROMOTIONS =
            "https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json"
        const val FORGE_MAVEN =
            "https://maven.minecraftforge.net/net/minecraftforge/forge/maven-metadata.xml"
        const val NEOFORGE_MAVEN =
            "https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml"
    }
}
