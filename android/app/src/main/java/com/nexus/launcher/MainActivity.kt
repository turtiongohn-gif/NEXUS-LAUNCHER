package com.nexus.launcher

import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
    val scroll = rememberScrollState()
    val ramLabel = remember(device.totalRamGb) { "%.1f GB".format(device.totalRamGb) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF101A35), Color(0xFF090D19), Color(0xFF24133B))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scroll)
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("NEXUS", color = Color.White, fontSize = 34.sp, letterSpacing = 5.sp)
            Text("MINECRAFT JAVA COMPANION", color = Color(0xFF9BAACB), fontSize = 11.sp, letterSpacing = 2.sp)

            GlassPanel {
                Text("ТВОЯ ИГРОВАЯ СТАНЦИЯ", color = Color(0xFF9EAECE), fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text(device.model, color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(device.chipset, color = Color(0xFFB7C5E2))
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Metric("RAM", ramLabel, Modifier.weight(1f))
                    Metric("ANDROID", device.androidVersion, Modifier.weight(1f))
                }
            }

            GlassPanel {
                Text("ПРОИЗВОДИТЕЛЬНОСТЬ", color = Color(0xFF9EAECE), fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("FPS: ещё не измерен", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(
                    "Мы не показываем выдуманные цифры. Прогноз появится после теста конкретной сборки на этом устройстве.",
                    color = Color(0xFFB7C5E2),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            GlassPanel {
                Text("ВЫБРАННАЯ СБОРКА", color = Color(0xFF9EAECE), fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("Minecraft Java Edition", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("Версии и загрузчики появятся в следующем этапе разработки.", color = Color(0xFFB7C5E2))
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { },
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = Color(0xFF6677A8).copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ЗАПУСК ИГРЫ — СКОРО")
                }
            }

            GlassPanel {
                Text("ПОЧЕМУ NEXUS", color = Color(0xFF9EAECE), fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(8.dp))
                Text("• Подбор оптимизаций по версии и загрузчику", color = Color.White)
                Text("• Профили для разных устройств", color = Color.White)
                Text("• Прозрачные результаты FPS-тестов", color = Color.White)
                Text("• Без автоматической установки несовместимых модов", color = Color.White)
            }

            Text("NEXUS LAUNCHER 0.1.0-ALPHA", color = Color(0xFF7383A5), fontSize = 10.sp)
        }
    }
}

@Composable
private fun GlassPanel(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.075f))
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
private fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, color = Color(0xFF899ABD), fontSize = 10.sp)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium)
    }
}
