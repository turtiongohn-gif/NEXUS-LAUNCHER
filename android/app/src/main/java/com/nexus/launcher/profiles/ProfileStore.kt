package com.nexus.launcher.profiles

import android.content.Context
import com.nexus.launcher.catalog.LauncherProfile
import com.nexus.launcher.catalog.Loader
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class ProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences("nexus_profiles", Context.MODE_PRIVATE)

    fun all(): List<LauncherProfile> {
        val array = JSONArray(preferences.getString(KEY_PROFILES, "[]"))
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val loader = runCatching { Loader.valueOf(item.getString("loader")) }
                    .getOrDefault(Loader.VANILLA)
                add(
                    LauncherProfile(
                        id = item.getString("id"),
                        name = item.getString("name"),
                        gameVersion = item.getString("gameVersion"),
                        loader = loader,
                        loaderVersion = item.optString("loaderVersion"),
                        createdAt = item.optLong("createdAt")
                    )
                )
            }
        }
    }

    fun activeId(): String? = preferences.getString(KEY_ACTIVE_PROFILE, null)

    fun setActive(id: String) {
        if (all().any { it.id == id }) {
            preferences.edit().putString(KEY_ACTIVE_PROFILE, id).apply()
        }
    }

    fun add(name: String, gameVersion: String, loader: Loader, loaderVersion: String): LauncherProfile {
        val profile = LauncherProfile(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            gameVersion = gameVersion,
            loader = loader,
            loaderVersion = loaderVersion,
            createdAt = System.currentTimeMillis()
        )
        val profiles = all().toMutableList().apply { add(0, profile) }
        save(profiles)
        setActive(profile.id)
        return profile
    }

    fun remove(id: String) {
        save(all().filterNot { it.id == id })
        if (activeId() == id) {
            preferences.edit().remove(KEY_ACTIVE_PROFILE).apply()
        }
    }

    private fun save(profiles: List<LauncherProfile>) {
        val array = JSONArray()
        profiles.forEach { profile ->
            array.put(
                JSONObject()
                    .put("id", profile.id)
                    .put("name", profile.name)
                    .put("gameVersion", profile.gameVersion)
                    .put("loader", profile.loader.name)
                    .put("loaderVersion", profile.loaderVersion)
                    .put("createdAt", profile.createdAt)
            )
        }
        preferences.edit().putString(KEY_PROFILES, array.toString()).apply()
    }

    private companion object {
        const val KEY_PROFILES = "profiles_json"
        const val KEY_ACTIVE_PROFILE = "active_profile_id"
    }
}
