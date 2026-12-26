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
