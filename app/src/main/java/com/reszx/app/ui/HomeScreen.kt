package com.reszx.app.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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

    LaunchedEffect(Unit) {
        val acc = Settings.Secure.getString(ctx.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        accessibilityOk = acc.contains(ctx.packageName + "/")
        usageOk = Foreground.hasUsageAccess(ctx)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FlashOn, null, tint = Purple, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Text("Reszx", fontSize = 28.sp, fontWeight = FontWeight.Black, color = PurpleDark)
        }
        Text("Drag assist headshot — sensi FF 0, headshot tetap jalan",
            color = Color.Gray, fontSize = 13.sp)

        // Info box: sensi FF harus 0
        Card(
            colors = CardDefaults.cardColors(containerColor = Purple.copy(alpha = 0.08f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, null, tint = Purple)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Set sensi FF ke 0 (paling rendah)",
                        fontWeight = FontWeight.Bold, color = PurpleDark, fontSize = 13.sp)
                    Text("Reszx handle semua gerakan drag. Makin tinggi preset = makin licin.",
                        fontSize = 11.sp, color = Color.Gray)
                }
            }
        }

        // Status cards
        StatusCard("Shizuku", shizukuOk, "Aktif" to "Belum aktif") {
            ShizukuBridge.requestPermission { ok -> shizukuOk = ok }
        }
        StatusCard("Accessibility", accessibilityOk, "Aktif" to "Belum aktif") {
            ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        StatusCard("Usage Access", usageOk, "Aktif" to "Belum aktif") {
            ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }

        // Preset picker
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

        // Detail preset aktif
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                MiniStat("Multiplier", "${mode.dragMultiplier}×")
                MiniStat("Headshot", "+${(mode.headshotBias * 100).toInt()}%")
                MiniStat("Halus", "${(mode.smooth * 100).toInt()}%")
                MiniStat("Sub", "${mode.subStrokes}")
            }
        }

        // Toggles
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Jitter gesture", Modifier.weight(1f), color = PurpleDark)
            Switch(checked = jitter, onCheckedChange = {
                jitter = it; Prefs.setJitter(ctx, it); DragEngine.jitter = it
            })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Bubble overlay", Modifier.weight(1f), color = PurpleDark)
            Switch(checked = bubble, onCheckedChange = {
                bubble = it; Prefs.setBubbleVisible(ctx, it)
            })
        }

        // Main toggle
        Button(
            onClick = {
                enabled = !enabled
                Prefs.setEnabled(ctx, enabled)
                DragEngine.enabled = enabled
                if (enabled) {
                    ctx.startForegroundService(Intent(ctx, FloatingOverlayService::class.java))
                } else {
                    ctx.stopService(Intent(ctx, FloatingOverlayService::class.java))
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (enabled) PurpleDark else Purple,
                contentColor = White
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(if (enabled) Icons.Default.Stop else Icons.Default.PlayArrow, null)
            Spacer(Modifier.width(8.dp))
            Text(if (enabled) "Matikan Drag Assist" else "Aktifkan Drag Assist",
                fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        // Tombol Kelola Game
        OutlinedButton(
            onClick = onOpenGames,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Icon(Icons.Default.Gamepad, null, tint = Purple)
            Spacer(Modifier.width(8.dp))
            Text("Kelola Game", fontWeight = FontWeight.Bold, color = PurpleDark)
        }

        Spacer(Modifier.weight(1f))
        Text("Reszx v1.2 — drag assist, sensi FF 0, bukan cheat.",
            fontSize = 11.sp, color = Color.Gray)
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Black, color = Purple, fontSize = 15.sp)
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun StatusCard(title: String, ok: Boolean, labels: Pair<String, String>, onFix: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
                null,
                tint = if (ok) Color(0xFF10B981) else Color(0xFFEF4444)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = PurpleDark)
                Text(if (ok) labels.first else labels.second, fontSize = 12.sp, color = Color.Gray)
            }
            if (!ok) TextButton(onClick = onFix) { Text("Aktifkan", color = Purple) }
        }
    }
}