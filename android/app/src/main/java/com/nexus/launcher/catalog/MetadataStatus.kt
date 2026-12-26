package com.nexus.launcher.catalog

data class MetadataState(
    val loading: Boolean = false,
    val error: String? = null,
    val lastUpdated: Long? = null
)
