package com.reszx.app.ui

import android.content.Intent
import android.provider.Settings
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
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
import com.reszx.app.core.*
import com.reszx.app.service.*
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun FreeFireScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var mode by remember { mutableStateOf(Prefs.getMode(ctx)) }
    var fullscreen by remember { mutableStateOf(Prefs.isFullscreen(ctx)) }
    var jitter by remember { mutableStateOf(Prefs.isJitter(ctx)) }

    var touchOptimized by remember { mutableStateOf(false) }
    var lockRefresh by remember { mutableStateOf(false) }
    var dontDisturb by remember { mutableStateOf(false) }
    var noBatterySaver by remember { mutableStateOf(false) }
    var optimizedBoost by remember { mutableStateOf(false) }

    var showCrosshair by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Pilih fitur lalu tekan INJECT.") }

    fun applyAll(): Pair<Boolean, String> {
        val sb = StringBuilder()
        var okAll = true

        fun run(label: String, fn: () -> Pair<Boolean, String>) {
            val (ok, msg) = fn()
            sb.appendLine(if (ok) "✓ $label" else "✗ $label: $msg")
            if (!ok) okAll = false
        }

        if (touchOptimized) run("Touch Optimized") { Tweaks.touchOptimized() }
        if (lockRefresh) run("Kunci refresh rate") { Tweaks.lockRefreshRate() }
        if (dontDisturb) run("Jangan Ganggu") { Tweaks.dontDisturb() }
        if (noBatterySaver) run("Matikan hemat baterai") { Tweaks.disableBatterySaver() }
        if (optimizedBoost) run("Optimized Boost") { Tweaks.optimizedBoost() }

        return okAll to sb.toString().trim()
    }

    if (showCrosshair) {
        var style by remember { mutableStateOf(Prefs.getCrosshairStyle(ctx)) }
        var color by remember { mutableStateOf(Prefs.getCrosshairColor(ctx)) }
        var size by remember { mutableStateOf(Prefs.getCrosshairSize(ctx).toFloat()) }
        var opacity by remember { mutableStateOf(Prefs.getCrosshairOpacity(ctx).toFloat()) }
        val colors = listOf(0xFFFFFFFF.toInt(), 0xFF0080FF.toInt(), 0xFFFF0000.toInt(), 0xFFFFDD00.toInt(), 0xFF00DD44.toInt())
        AlertDialog(
            onDismissRequest = { showCrosshair = false },
            title = { Text("Crosshair") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Gaya")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("+", "⊕", "•", "⌗", "◎").forEachIndexed { i, label ->
                            TextButton(onClick = { style = i; Prefs.setCrosshairStyle(ctx, i) }) {
                                Text(label, color = if (style == i) Color.Red else Color.White, fontSize = 22.sp)
                            }
                        }
                    }
                    Text("Warna")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        colors.forEach { c ->
                            Button(onClick = { color = c; Prefs.setCrosshairColor(ctx, c) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(c)),
                                modifier = Modifier.size(36.dp), contentPadding = PaddingValues(0.dp)) {
                                if (color == c) Text("✓", color = if (c == -1) Color.Black else Color.White)
                            }
                        }
                    }
                    Text("Ukuran: ${size.toInt()}%")
                    Slider(value = size, onValueChange = { size = it; Prefs.setCrosshairSize(ctx, it.toInt()) }, valueRange = 10f..100f)
                    Text("Opasitas: ${opacity.toInt()}%")
                    Slider(value = opacity, onValueChange = { opacity = it; Prefs.setCrosshairOpacity(ctx, it.toInt()) }, valueRange = 0f..100f)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (Settings.canDrawOverlays(ctx)) {
                        Prefs.setCrosshairOn(ctx, true)
                        ctx.startForegroundService(Intent(ctx, CrosshairService::class.java))
                        log = "Crosshair aktif."
                        showCrosshair = false
                    } else log = "Izin overlay belum aktif."
                }) { Text("Aktifkan") }
            },
            dismissButton = { TextButton(onClick = { showCrosshair = false }) { Text("Tutup") } }
        )
    }

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF100E23), Color(0xFF241847)))).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("FREE FIRE", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }

        // Shizuku gate
        Row(
            Modifier.background(BgDark2, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(if (shizukuOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (shizukuOk) "Shizuku: TERHUBUNG" else "Shizuku: BELUM AKTIF",
                fontSize = 11.sp, color = White)
            if (!shizukuOk) {
                Spacer(Modifier.width(6.dp))
                TextButton(onClick = {
                    ShizukuBridge.requestPermission { ok -> shizukuOk = ok }
                }) { Text("Aktifkan", color = PurpleLight, fontSize = 11.sp) }
            }
        }

        Text("Pilih fitur (tombol hijau = dipilih), lalu tekan INJECT.",
            fontSize = 11.sp, color = TextMuted)

        // === SENSITIVITY ===
        Section("Sensitivity Preset")
        ModeButton("High Sensitivity", mode == SensitivityMode.HIGH) {
            mode = SensitivityMode.HIGH; Prefs.setMode(ctx, mode); DragEngine.mode = mode
        }
        ModeButton("Medium Sens", mode == SensitivityMode.MEDIUM) {
            mode = SensitivityMode.MEDIUM; Prefs.setMode(ctx, mode); DragEngine.mode = mode
        }
        ModeButton("Low Sens", mode == SensitivityMode.LOW) {
            mode = SensitivityMode.LOW; Prefs.setMode(ctx, mode); DragEngine.mode = mode
        }

        // === TWEAK ===
        Section("Sistem (via Shizuku)")
        ModeButton("Optimized Boost", optimizedBoost) { optimizedBoost = !optimizedBoost }
        ModeButton("Touch Optimized", touchOptimized) { touchOptimized = !touchOptimized }
        ModeButton("Kunci refresh rate", lockRefresh) { lockRefresh = !lockRefresh }
        ModeButton("Jangan Ganggu", dontDisturb) { dontDisturb = !dontDisturb }
        ModeButton("Matikan hemat baterai", noBatterySaver) { noBatterySaver = !noBatterySaver }

        // === DRAG ===
        Section("Drag Assist")
        ModeButton("Full-screen drag", fullscreen) {
            fullscreen = !fullscreen; Prefs.setFullscreen(ctx, fullscreen)
        }
        ModeButton("Jitter anti-ban", jitter) {
            jitter = !jitter; Prefs.setJitter(ctx, jitter); DragEngine.jitter = jitter
        }

        Spacer(Modifier.height(6.dp))

        // === INJECT ===
        ActionButton("⚡ INJECT", Purple) {
            if (!shizukuOk) {
                log = "✗ Shizuku belum aktif. Tekan Aktifkan dulu."
            } else {
                if (!Settings.canDrawOverlays(ctx)) {
                    log = "✗ Izin tampil di atas aplikasi lain belum aktif."
                } else {
                    scope.launch {
                        val (ok, details) = withContext(Dispatchers.IO) { applyAll() }
                        DragEngine.mode = mode
                        DragEngine.jitter = jitter
                        DragEngine.enabled = true
                        Prefs.setEnabled(ctx, true)
                        ctx.startForegroundService(Intent(ctx, FloatingOverlayService::class.java))
                        log = if (ok) "✓ INJECT selesai.\n$details" else "⚠ Sebagian gagal:\n$details"
                    }
                }
            }
        }

        ActionButton("▶ MASUK FREE FIRE", BgDark2) {
            if (!shizukuOk) {
                log = "✗ Shizuku belum aktif."
            } else {
                DragEngine.enabled = true
                Prefs.setEnabled(ctx, true)
                ctx.startForegroundService(Intent(ctx, FloatingOverlayService::class.java))
                val (ok, msg) = ShizukuBridge.launchApp("com.dts.freefireth")
                log = if (ok) "✓ Free Fire di-launch via Shizuku." else "✗ Launch gagal: $msg"
            }
        }

        ActionButton("Matikan semua", BgDark2) {
            if (shizukuOk) Tweaks.resetAll()
            DragEngine.enabled = false
            Prefs.setEnabled(ctx, false)
            ctx.stopService(Intent(ctx, FloatingOverlayService::class.java))
            ctx.stopService(Intent(ctx, CrosshairService::class.java))
            ctx.stopService(Intent(ctx, MonitorService::class.java))
            Prefs.setMonitorOn(ctx, false)
            Prefs.setCrosshairOn(ctx, false)
            log = "✓ Semua dimatikan."
        }

        ActionButton("Tampilkan Monitoring", BgDark2) {
            if (!Settings.canDrawOverlays(ctx)) {
                log = "Izin overlay belum aktif. Izinkan tampil di atas aplikasi lain."
            } else {
                runCatching {
                    ctx.startForegroundService(Intent(ctx, MonitorService::class.java))
                    Prefs.setMonitorOn(ctx, true)
                }.onSuccess { log = "Permintaan monitor dikirim." }
                 .onFailure { log = "Monitor gagal: ${it.message}" }
            }
        }

        ActionButton("Matikan Monitoring", BgDark2) {
            Prefs.setMonitorOn(ctx, false)
            ctx.stopService(Intent(ctx, MonitorService::class.java))
            log = "✓ Monitor dimatikan."
        }

        ActionButton("Atur Crosshair", BgDark2) { showCrosshair = true }

        ActionButton("Matikan Crosshair", BgDark2) {
            Prefs.setCrosshairOn(ctx, false)
            ctx.stopService(Intent(ctx, CrosshairService::class.java))
            log = "Crosshair dimatikan."
        }

        Spacer(Modifier.height(6.dp))

        Text("LOG", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = BgDark2),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(log, Modifier.padding(12.dp), color = PurpleLight, fontSize = 11.sp)
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun Section(title: String) {
    Text(title, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
}

@Composable
private fun ModeButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) GreenBtn else BgDark2,
            contentColor = White
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(44.dp).border(1.dp, Color(0xFF7056A3), RoundedCornerShape(14.dp))
    ) {
        Text(if (selected) "✓ $label" else label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Composable
private fun ActionButton(label: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp).border(1.dp, Color(0xFF7056A3), RoundedCornerShape(14.dp))
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}