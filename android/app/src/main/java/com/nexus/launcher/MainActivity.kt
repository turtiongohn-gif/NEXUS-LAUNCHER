package com.nexus.launcher

import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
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
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFFC9B4FF),
                    onPrimary = Color(0xFF21143C),
                    secondary = Color(0xFF91E5E8),
                    background = Color(0xFF080B16),
                    surface = Color(0xFF171B2C),
                    onSurface = Color(0xFFF4F2FF)
                ),
                typography = MaterialTheme.typography.copy(
                    headlineLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = (-0.5).sp),
                    titleLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 22.sp),
                    titleMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
                    bodyLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
                    bodyMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp)
                )
            ) {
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
                    listOf(Color(0xFF111B36), Color(0xFF080B16), Color(0xFF24143A))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 26.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("NEXUS", style = MaterialTheme.typography.headlineLarge, color = Color.White, letterSpacing = 4.sp)
            Text("MINECRAFT JAVA · ANDROID LAUNCHER", color = Color(0xFFB8C5E5), fontSize = 12.sp, letterSpacing = 1.2.sp)
            Text("ALPHA 0.4", color = Color(0xFF9D8BDB), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }

        GlassPanel {
            Text("ТВОЁ УСТРОЙСТВО", color = Color(0xFFBCA8FF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(device.model, color = Color.White, style = MaterialTheme.typography.titleLarge)
            Text(device.chipset, color = Color(0xFFD2D9EC), style = MaterialTheme.typography.bodyMedium)
            Text("Android ${device.androidVersion}  ·  RAM %.1f ГБ".format(device.totalRamGb),
                color = Color(0xFFB7C5E2), style = MaterialTheme.typography.bodyMedium)
        }

        GlassPanel {
            Text("ПРОИЗВОДИТЕЛЬНОСТЬ", color = Color(0xFFBCA8FF), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("FPS  —  не измерен", color = Color.White, style = MaterialTheme.typography.titleLarge)
            Text(
                "Точный FPS появится после подключения игрового runtime и тестового запуска. Сейчас число не подменяется выдуманным прогнозом.",
                color = Color(0xFFB7C5E2), style = MaterialTheme.typography.bodyMedium
            )
            Text("Статус: ожидание игрового теста", color = Color(0xFF91E5E8), fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }

        GlassPanel {
            CatalogAndProfiles()
        }

        Text("NEXUS LAUNCHER · 0.4.0-ALPHA", color = Color(0xFF8290B1), fontSize = 11.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun GlassPanel(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.065f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.055f), Color(0xFFB59BFF).copy(alpha = 0.035f), Color.Transparent)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                content()
            }
        }
    }
}
