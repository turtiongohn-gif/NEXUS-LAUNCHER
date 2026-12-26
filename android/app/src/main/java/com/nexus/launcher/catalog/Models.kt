package com.nexus.launcher.catalog

enum class Loader(val label: String) {
    VANILLA("Vanilla"), FABRIC("Fabric"), FORGE("Forge"), NEOFORGE("NeoForge"), QUILT("Quilt")
}

data class GameVersion(
    val id: String,
    val type: String,
    val releaseTime: String,
    val url: String,
    val sha1: String = ""
)

data class LoaderBuild(
    val loader: Loader,
    val version: String,
    val gameVersion: String
)

data class LauncherProfile(
    val id: String,
    val name: String,
    val gameVersion: String,
    val loader: Loader,
    val loaderVersion: String,
    val createdAt: Long
)

data class InstallProgress(
    val completedFiles: Int,
    val totalFiles: Int,
    val bytesDownloaded: Long,
    val currentFile: String
) {
    val fraction: Float
        get() = if (totalFiles <= 0) 0f else
            (completedFiles.toFloat() / totalFiles.toFloat()).coerceIn(0f, 1f)
}

data class InstalledGame(
    val versionId: String,
    val gameDirectory: String,
    val mainClass: String,
    val assetIndexId: String,
    val librariesDirectory: String,
    val filesDownloaded: Int
)
