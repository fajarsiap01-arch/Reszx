package com.reszx.app.ui

import android.content.Intent
import android.os.Build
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

    // Status
    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var accessibilityOk by remember { mutableStateOf(false) }
    var usageOk by remember { mutableStateOf(Foreground.hasUsageAccess(ctx)) }

    // State fitur
    var enabled by remember { mutableStateOf(Prefs.isEnabled(ctx)) }
    var mode by remember { mutableStateOf(Prefs.getMode(ctx)) }
    var jitter by remember { mutableStateOf(Prefs.isJitter(ctx)) }
    var bubble by remember { mutableStateOf(Prefs.isBubbleVisible(ctx)) }
    var autoEnable by remember { mutableStateOf(Prefs.isAutoEnable(ctx)) }
    var shizukuFallback by remember { mutableStateOf(Prefs.isShizukuFallback(ctx)) }
    var fullscreen by remember { mutableStateOf(Prefs.isFullscreen(ctx)) }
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
        shizukuOk = ShizukuBridge.hasPermission()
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
        // ===== HEADER =====
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.FlashOn, null, tint = Purple, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Text("Reszx", fontSize = 28.sp, fontWeight = FontWeight.Black, color = PurpleDark)
        }
        Text("Drag assist headshot — sensi FF 0", color = Color.Gray, fontSize = 13.sp)

        // ===== INFO BOX =====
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

        // ===== STATUS CARDS =====
        StatusCard("Shizuku", shizukuOk, "Aktif" to "Belum aktif") {
            ShizukuBridge.requestPermission { ok -> shizukuOk = ok }
        }
        StatusCard("Accessibility", accessibilityOk, "Aktif" to "Belum aktif") {
            ctx.startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
        StatusCard("Usage Access", usageOk, "Aktif" to "Belum aktif") {
            ctx.startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }

        // ===== PRESET PICKER =====
        Text("Preset Kekuatan Drag", fontWeight = FontWeight.Bold, color = PurpleDark)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SensitivityMode.values().forEach { m ->
                val selected = m == mode
                ElevatedButton(
                    onClick = {
                        mode = m
                        Prefs.setMode(ctx, m)
                        DragEngine.mode = m
                    },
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

        // ===== DETAIL PRESET =====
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

        // ===== SLIDER MULTIPLIER =====
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Multiplier Override",
                        fontWeight = FontWeight.Bold,
                        color = PurpleDark,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "${"%.2f".format(multOverride)}×",
                        color = Purple,
                        fontWeight = FontWeight.Black
                    )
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
                Text(
                    "Efektif: ${"%.2f".format(MultiplierOverride.effective(mode))}×",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        // ===== BUBBLE SETTINGS =====
        Card(
            colors = CardDefaults.cardColors(containerColor = White),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(12.dp)) {
                Text("Bubble", fontWeight = FontWeight.Bold, color = PurpleDark)
                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Ukuran ${bubbleSize}dp",
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        color = PurpleDark
                    )
                    Slider(
                        value = bubbleSize.toFloat(),
                        onValueChange = {
                            bubbleSize = it.toInt()
                            Prefs.setBubbleSize(ctx, bubbleSize)
                        },
                        valueRange = 48f..120f,
                        steps = 7,
                        modifier = Modifier.width(160.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = Purple,
                            activeTrackColor = Purple
                        )
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text("Warna", fontSize = 12.sp, color = PurpleDark)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        0xFF7C3AED.toInt(), // purple
                        0xFFEC4899.toInt(), // pink
                        0xFF3B82F6.toInt(), // blue
                        0xFF10B981.toInt(), // green
                        0xFFF59E0B.toInt(), // amber
                        0xFFEF4444.toInt()  // red
                    ).forEach { c ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(c), RoundedCornerShape(18.dp))
                                .clickable {
                                    bubbleColor = c
                                    Prefs.setBubbleColor(ctx, c)
                                }
                        )
                    }
                }
            }
        }

        // ===== TOGGLES =====
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Jitter gesture", Modifier.weight(1f), color = PurpleDark)
            Switch(
                checked = jitter,
                onCheckedChange = {
                    jitter = it
                    Prefs.setJitter(ctx, it)
                    DragEngine.jitter = it
                }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Bubble overlay", Modifier.weight(1f), color = PurpleDark)
            Switch(
                checked = bubble,
                onCheckedChange = {
                    bubble = it
                    Prefs.setBubbleVisible(ctx, it)
                }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Auto-enable saat game", Modifier.weight(1f), color = PurpleDark)
            Switch(
                checked = autoEnable,
                onCheckedChange = {
                    autoEnable = it
                    Prefs.setAutoEnable(ctx, it)
                }
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Shizuku fallback", Modifier.weight(1f), color = PurpleDark)
            Switch(
                checked = shizukuFallback,
                onCheckedChange = {
                    shizukuFallback = it
                    Prefs.setShizukuFallback(ctx, it)
                }
            )
        }

        // ===== FULLSCREEN DRAG (v1.4) =====
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Full-screen drag", color = PurpleDark)
                Text(
                    if (Build.VERSION.SDK_INT >= 34)
                        "Tangkep touch di seluruh layar (Android 14+)"
                    else
                        "Butuh Android 14+ (API ${Build.VERSION.SDK_INT})",
                    fontSize = 10.sp,
                    color = Color.Gray
                )
            }
            Switch(
                checked = fullscreen,
                enabled = Build.VERSION.SDK_INT >= 34,
                onCheckedChange = {
                    fullscreen = it
                    Prefs.setFullscreen(ctx, it)
                }
            )
        }

        // ===== MAIN TOGGLE =====
        Button(
            onClick = {
                enabled = !enabled
                Prefs.setEnabled(ctx, enabled)
                DragEngine.enabled = enabled
                if (enabled) {
                    ctx.startForegroundService(
                        Intent(ctx, FloatingOverlayService::class.java)
                    )
                } else {
                    ctx.stopService(Intent(ctx, FloatingOverlayService::class.java))
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (enabled) PurpleDark else Purple,
                contentColor = White
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(if (enabled) Icons.Default.Stop else Icons.Default.PlayArrow, null)
            Spacer(Modifier.width(8.dp))
            Text(
                if (enabled) "Matikan Drag Assist" else "Aktifkan Drag Assist",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        // ===== KELOLA GAME =====
        OutlinedButton(
            onClick = onOpenGames,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(Icons.Default.Gamepad, null, tint = Purple)
            Spacer(Modifier.width(8.dp))
            Text("Kelola Game", fontWeight = FontWeight.Bold, color = PurpleDark)
        }

        Spacer(Modifier.height(12.dp))
        Text(
            "Reszx v1.4 — full-screen drag, 53 fitur jalan.",
            fontSize = 11.sp,
            color = Color.Gray
        )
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
fun StatusCard(
    title: String,
    ok: Boolean,
    labels: Pair<String, String>,
    onFix: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (ok) Icons.Default.CheckCircle else Icons.Default.Warning,
                null,
                tint = if (ok) Color(0xFF10B981) else Color(0xFFEF4444)
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = PurpleDark)
                Text(
                    if (ok) labels.first else labels.second,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            if (!ok) {
                TextButton(onClick = onFix) {
                    Text("Aktifkan", color = Purple)
                }
            }
        }
    }
}
