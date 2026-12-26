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
                        url = item.getString("url")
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
        val promotions = JSONObject(getText(FORGE_PROMOTIONS)).optJSONObject("promos") ?: return emptyList()
        val keys = listOf("$gameVersion-recommended", "$gameVersion-latest")
        return keys.mapNotNull { key ->
            promotions.optString(key, "").takeIf { it.isNotBlank() }?.let {
                LoaderBuild(Loader.FORGE, it, gameVersion)
            }
        }.distinctBy { it.version }
    }

    private fun neoForgeBuilds(gameVersion: String): List<LoaderBuild> {
        // NeoForge version families encode the Minecraft minor line.
        val family = when {
            gameVersion.startsWith("1.20.1") -> "20.1."
            gameVersion.startsWith("1.20.2") -> "20.2."
            gameVersion.startsWith("1.20.4") -> "20.4."
            gameVersion.startsWith("1.21.1") -> "21.1."
            gameVersion.startsWith("1.21.3") -> "21.3."
            gameVersion.startsWith("1.21.4") -> "21.4."
            gameVersion.startsWith("1.21.5") -> "21.5."
            gameVersion.startsWith("1.21.6") -> "21.6."
            gameVersion.startsWith("1.21.8") -> "21.8."
            gameVersion == "1.21" -> "21."
            else -> return emptyList()
        }
        val xml = getText(NEOFORGE_MAVEN)
        val factory = DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }
        val nodes = factory.newDocumentBuilder()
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
        const val NEOFORGE_MAVEN =
            "https://maven.neoforged.net/releases/net/neoforged/neoforge/maven-metadata.xml"
    }
}
