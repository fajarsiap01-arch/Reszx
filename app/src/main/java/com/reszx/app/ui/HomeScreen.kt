package com.reszx.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Foreground
import com.reszx.app.core.MultiplierOverride
import com.reszx.app.core.Prefs
import com.reszx.app.core.SensitivityMode
import com.reszx.app.service.FloatingOverlayService
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun HomeScreen(onOpenGames: () -> Unit) {
    val ctx = LocalContext.current
    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var accessibilityOk by remember { mutableStateOf(false) }
    var usageOk by remember { mutableStateOf(Foreground.hasUsageAccess(ctx)) }
    var enabled by remember { mutableStateOf(Prefs.isEnabled(ctx)) }
    var mode by remember { mutableStateOf(Prefs.getMode(ctx)) }
    var jitter by remember { mutableStateOf(Prefs.isJitter(ctx)) }
    var bubble by remember { mutableStateOf(Prefs.isBubbleVisible(ctx)) }
    var autoEnable by remember { mutableStateOf(Prefs.isAutoEnable(ctx)) }
    var shizukuFallback by remember { mutableStateOf(Prefs.isShizukuFallback(ctx)) }
    var multOverride by remember { mutableStateOf(Prefs.getMultOverride(ctx)) }
    var bubbleSize by remember { mutableStateOf(Prefs.getBubbleSize(ctx)) }
    var bubbleColor by remember { mutableStateOf(Prefs.getBubbleColor(ctx)) }

    LaunchedEffect(Unit) {
        val acc = Settings.Secure.getString(
            ctx.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        accessibilityOk = acc.contains(ctx.packageName + "/")
        usageOk = Foreground.hasUsageAccess(ctx)
    }

    val scroll = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .verticalScroll(scroll)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FlashOn, null, tint = Purple, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Text("Reszx", fontSize = 28.sp, fontWeight = FontWeight.Black, color = PurpleDark)
        }
        Text("Drag assist headshot — sensi FF 0", color = Color.Gray, fontSize = 13.sp)

        // Info box
        Card(
            colors = CardDefaults.cardColors(containerColor = Purple.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = Purple)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Set sensi FF ke 0", fontWeight = FontWeight.Bold, color = PurpleDark, fontSize = 13.sp)
                    Text("Reszx handle semua gerakan drag.", fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        // Status
        StatusCard("Shizuku", shizukuOk, "Aktif" to "Belum aktif") {
            ShizukuBridge.requestPermission { ok -> shizukuOk = ok }
        }
        StatusCard("Accessibility", accessibilityOk, "Aktif" to "Belum aktif") {
            ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        StatusCard("Usage Access", usageOk, "Aktif" to "Belum aktif") {
            ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

        // Preset
        Text("Preset Kekuatan Drag", fontWeight = FontWeight.Bold, color = PurpleDark)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SensitivityMode.values().forEach { m ->
                val selected = m == mode
                ElevatedButton(
                    onClick = { mode = m; Prefs.setMode(ctx, m); DragEngine.mode = m },
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = if (selected) Purple else White,
                        contentColor = if (selected) White else PurpleDark
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(m.label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        Text(mode.desc, fontSize = 12.sp, color = PurpleDark)

        // Slider multiplier override (fitur #2)
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Multiplier Override", fontWeight = FontWeight.Bold, color = PurpleDark, modifier = Modifier.weight(1f))
                    Text("${"%.2f".format(multOverride)}×", color = Purple, fontWeight = FontWeight.Black)
                }
                Slider(
                    value = multOverride,
                    onValueChange = {
                        multOverride = it
                        Prefs.setMultOverride(ctx, it)
                        MultiplierOverride.value = it
                    },
                    valueRange = 0.5f..4.0f,
                    steps = 6,
                    colors = SliderDefaults.colors(
                        thumbColor = Purple,
                        activeTrackColor = Purple
                    )
                )
                Text("Efektif: ${"%.2f".format(MultiplierOverride.effective(mode))}×",
                    fontSize = 11.sp, color = Color.Gray)
            }
        }

        // Bubble settings (fitur #5, #6)
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
