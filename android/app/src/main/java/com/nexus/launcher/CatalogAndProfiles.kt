package com.nexus.launcher

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.nexus.launcher.catalog.GameVersion
import com.nexus.launcher.catalog.InstallProgress
import com.nexus.launcher.catalog.Loader
import com.nexus.launcher.catalog.LoaderBuild
import com.nexus.launcher.catalog.VersionCatalogRepository
import com.nexus.launcher.profiles.ProfileStore
import com.nexus.launcher.installer.GameInstaller
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CatalogAndProfiles() {
    val context = LocalContext.current
    val repository = remember { VersionCatalogRepository() }
    val profileStore = remember { ProfileStore(context) }
    val scope = rememberCoroutineScope()

    var versions by remember { mutableStateOf<List<GameVersion>>(emptyList()) }
    var selectedVersion by remember { mutableStateOf("") }
    var selectedLoader by remember { mutableStateOf(Loader.VANILLA) }
    var loaderBuilds by remember { mutableStateOf<List<LoaderBuild>>(emptyList()) }
    var selectedBuild by remember { mutableStateOf<LoaderBuild?>(null) }
    var profiles by remember { mutableStateOf(profileStore.all()) }
    var activeProfileId by remember { mutableStateOf(profileStore.activeId()) }
    var profileName by remember { mutableStateOf("Моя сборка") }
    var versionMenuOpen by remember { mutableStateOf(false) }
    var buildMenuOpen by remember { mutableStateOf(false) }
    var loadingVersions by remember { mutableStateOf(false) }
    var loadingBuilds by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var installProgress by remember { mutableStateOf<InstallProgress?>(null) }
    var installing by remember { mutableStateOf(false) }
    var installMessage by remember { mutableStateOf<String?>(null) }

    fun refreshVersions() {
        scope.launch {
            loadingVersions = true
            errorMessage = null
            try {
                val result = withContext(Dispatchers.IO) { repository.gameVersions() }
                versions = result
                if (selectedVersion.isBlank() || result.none { it.id == selectedVersion }) {
                    selectedVersion = result.firstOrNull { it.type == "release" }?.id
                        ?: result.firstOrNull()?.id.orEmpty()
                }
                infoMessage = "Получено версий: ${result.size}"
            } catch (error: Exception) {
                errorMessage = "Не удалось загрузить версии: ${error.message ?: "ошибка сети"}"
            } finally {
                loadingVersions = false
            }
        }
    }

    fun refreshLoaderBuilds() {
        if (selectedVersion.isBlank() || selectedLoader == Loader.VANILLA) {
            loaderBuilds = emptyList()
            selectedBuild = null
            return
        }
        scope.launch {
            loadingBuilds = true
            errorMessage = null
            try {
                val result = withContext(Dispatchers.IO) {
                    repository.loaderBuilds(selectedLoader, selectedVersion)
                }
                loaderBuilds = result
                selectedBuild = result.firstOrNull()
                infoMessage = if (result.isEmpty()) {
                    "Для этой версии не найдено сборок ${selectedLoader.label}."
                } else {
                    "Найдено сборок ${selectedLoader.label}: ${result.size}"
                }
            } catch (error: Exception) {
                loaderBuilds = emptyList()
                selectedBuild = null
                errorMessage = "Ошибка метаданных ${selectedLoader.label}: ${error.message ?: "сервер недоступен"}"
            } finally {
                loadingBuilds = false
            }
        }
    }

    LaunchedEffect(Unit) { refreshVersions() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("КАТАЛОГ MINECRAFT JAVA", color = Color(0xFF9EAECE), style = MaterialTheme.typography.labelLarge)
        Text("Метаданные загружаются с официального манифеста Mojang и публичных API загрузчиков.",
            color = Color(0xFFB7C5E2), style = MaterialTheme.typography.bodySmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { refreshVersions() }, enabled = !loadingVersions) {
                Text(if (loadingVersions) "Загрузка…" else "Обновить версии")
            }
            if (loadingVersions) CircularProgressIndicator(modifier = Modifier.height(28.dp), strokeWidth = 2.dp)
        }

        Text("Версия игры", color = Color.White)
        androidx.compose.foundation.layout.Box {
            TextButton(onClick = { versionMenuOpen = true }, enabled = versions.isNotEmpty()) {
                Text(if (selectedVersion.isBlank()) "Выбрать версию" else selectedVersion)
            }
            DropdownMenu(expanded = versionMenuOpen, onDismissRequest = { versionMenuOpen = false }) {
                versions.forEach { version ->
                    DropdownMenuItem(
                        text = { Text("${version.id} · ${version.type}") },
                        onClick = {
                            selectedVersion = version.id
                            versionMenuOpen = false
                            loaderBuilds = emptyList()
                            selectedBuild = null
                        }
                    )
                }
            }
        }

        Text("Загрузчик модов", color = Color.White)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Loader.values().toList().chunked(3).forEach { group ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.forEach { loader ->
                        FilterChip(
                            selected = selectedLoader == loader,
                            onClick = {
                                selectedLoader = loader
                                loaderBuilds = emptyList()
                                selectedBuild = null
                            },
                            label = { Text(loader.label) }
                        )
                    }
                }
            }
        }

        if (selectedLoader != Loader.VANILLA) {
            Button(onClick = { refreshLoaderBuilds() }, enabled = !loadingBuilds && selectedVersion.isNotBlank()) {
                Text(if (loadingBuilds) "Ищем сборки…" else "Загрузить версии ${selectedLoader.label}")
            }
            if (loaderBuilds.isNotEmpty()) {
                Text("Версия загрузчика", color = Color.White)
                androidx.compose.foundation.layout.Box {
                    TextButton(onClick = { buildMenuOpen = true }) {
                        Text(selectedBuild?.version ?: "Выбрать сборку")
                    }
                    DropdownMenu(expanded = buildMenuOpen, onDismissRequest = { buildMenuOpen = false }) {
                        loaderBuilds.forEach { build ->
                            DropdownMenuItem(
                                text = { Text(build.version) },
                                onClick = {
                                    selectedBuild = build
                                    buildMenuOpen = false
                                }
                            )
                        }
                    }
                }
            }
        } else {
            Text("Vanilla не требует отдельного загрузчика.", color = Color(0xFFB7C5E2))
        }

        if (selectedLoader == Loader.VANILLA) {
            Button(
                onClick = {
                    val selected = versions.firstOrNull { it.id == selectedVersion }
                    if (selected != null) {
                        scope.launch {
                            installing = true
                            installProgress = null
                            installMessage = null
                            try {
                                val result = GameInstaller(context.filesDir).install(selected) { progress ->
                                    scope.launch { installProgress = progress }
                                }
                                installMessage = "Minecraft ${result.versionId} установлен. Файлов обработано: ${result.filesDownloaded}. Клиент пока не запускается: Android runtime ещё не подключён."
                            } catch (error: Exception) {
                                installMessage = "Ошибка установки: ${error.message ?: "неизвестная ошибка"}"
                            } finally {
                                installing = false
                            }
                        }
                    }
                },
                enabled = !installing && selectedVersion.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (installing) "Установка Minecraft…" else "Установить Minecraft")
            }
            installProgress?.let { progress ->
                LinearProgressIndicator(
                    progress = { progress.fraction },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "${progress.completedFiles}/${progress.totalFiles} файлов · ${progress.currentFile}",
                    color = Color(0xFFB7C5E2),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            installMessage?.let {
                Text(it, color = if (it.startsWith("Ошибка")) Color(0xFFFF9B9B) else Color(0xFF9BCFB5),
                    style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Text(
                "Установка ${selectedLoader.label} будет добавлена отдельным шагом. Сейчас доступен каталог версий загрузчика.",
                color = Color(0xFFB7C5E2),
                style = MaterialTheme.typography.bodySmall
            )
        }

        errorMessage?.let { Text(it, color = Color(0xFFFF9B9B), style = MaterialTheme.typography.bodySmall) }
        infoMessage?.let { Text(it, color = Color(0xFF9BCFB5), style = MaterialTheme.typography.bodySmall) }

        Spacer(Modifier.height(4.dp))
        Text("СОХРАНИТЬ ПРОФИЛЬ", color = Color(0xFF9EAECE), style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = profileName,
            onValueChange = { profileName = it },
            label = { Text("Название профиля") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        val canSave = profileName.isNotBlank() && selectedVersion.isNotBlank() &&
            (selectedLoader == Loader.VANILLA || selectedBuild != null)
        Button(
            onClick = {
                val buildVersion = selectedBuild?.version.orEmpty()
                profileStore.add(profileName, selectedVersion, selectedLoader, buildVersion)
                profiles = profileStore.all()
                activeProfileId = profileStore.activeId()
                infoMessage = "Профиль сохранён и выбран активным."
            },
            enabled = canSave,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Сохранить профиль") }

        Text("МОИ ПРОФИЛИ · ${profiles.size}", color = Color(0xFF9EAECE), style = MaterialTheme.typography.labelLarge)
        if (profiles.isEmpty()) {
            Text("Пока нет сохранённых профилей.", color = Color(0xFFB7C5E2))
        } else {
            profiles.forEach { profile ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.06f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, color = Color.White)
                            Text(
                                "${profile.gameVersion} · ${profile.loader.label}" +
                                    if (profile.loaderVersion.isNotBlank()) " ${profile.loaderVersion}" else "",
                                color = Color(0xFFB7C5E2),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                            TextButton(onClick = {
                                profileStore.setActive(profile.id)
                                activeProfileId = profileStore.activeId()
                            }) { Text(if (activeProfileId == profile.id) "Активен" else "Выбрать") }
                            TextButton(onClick = {
                                profileStore.remove(profile.id)
                                profiles = profileStore.all()
                                activeProfileId = profileStore.activeId()
                            }) { Text("Удалить") }
                        }
                    }
                }
            }
        }
    }
}
