package com.nexus.launcher

import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val memory = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
        val device = DeviceSnapshot(
            model = listOfNotNull(Build.MANUFACTURER, Build.MODEL).joinToString(" "),
            chipset = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else Build.HARDWARE,
            androidVersion = Build.VERSION.RELEASE,
            totalRamGb = memory.totalMem / 1024.0 / 1024.0 / 1024.0
        )
        setContent {
            MaterialTheme {
                Surface(color = Color(0xFF080B16)) {
                    NexusHome(device)
                }
            }
        }
    }
}

private data class DeviceSnapshot(
    val model: String,
    val chipset: String,
    val androidVersion: String,
    val totalRamGb: Double
)

@Composable
private fun NexusHome(device: DeviceSnapshot) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF101A35), Color(0xFF090D19), Color(0xFF24133B))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("NEXUS", color = Color.White, fontSize = 34.sp, letterSpacing = 5.sp)
        Text("MINECRAFT JAVA LAUNCHER · 0.2 ALPHA", color = Color(0xFF9BAACB), fontSize = 11.sp, letterSpacing = 1.5.sp)
        Text(device.model, color = Color.White, style = MaterialTheme.typography.titleLarge)
        Text("${device.chipset} · Android ${device.androidVersion} · RAM %.1f GB".format(device.totalRamGb),
            color = Color(0xFFB7C5E2))
        Text("FPS: ещё не измерен", color = Color.White, style = MaterialTheme.typography.titleMedium)
        Text("Прогноз FPS не подменяет реальный тест конкретной сборки.", color = Color(0xFFB7C5E2))
        CatalogAndProfiles()
        Text("NEXUS 0.2 · Каталог метаданных и локальные профили", color = Color(0xFF7383A5), fontSize = 10.sp)
    }
}
