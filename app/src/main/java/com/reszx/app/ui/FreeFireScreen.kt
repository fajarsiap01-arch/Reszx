package com.reszx.app.ui

import android.content.Intent
import androidx.compose.foundation.background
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

    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var inputOk by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(Prefs.getMode(ctx)) }
    var jitter by remember { mutableStateOf(Prefs.isJitter(ctx)) }

    var touchOptimized by remember { mutableStateOf(false) }
    var lockRefresh by remember { mutableStateOf(false) }
    var dontDisturb by remember { mutableStateOf(false) }
    var noBatterySaver by remember { mutableStateOf(false) }
    var optimizedBoost by remember { mutableStateOf(false) }

    var log by remember { mutableStateOf("Pilih fitur lalu tekan INJECT.") }

    // cek input command sekali pas masuk
    LaunchedEffect(shizukuOk) {
        if (shizukuOk) {
            inputOk = ShizukuBridge.checkInputAvailable()
        } else {
            inputOk = false
        }
    }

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

    Column(
        Modifier.fillMaxSize().background(BgDark).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("FREE FIRE", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }

        // Status gate
        Row(
            Modifier.background(BgDark2, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(if (shizukuOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (shizukuOk) "Shizuku: ON" else "Shizuku: OFF",
                fontSize = 11.sp, color = White)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.size(8.dp).background(if (inputOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (inputOk) "input: OK" else "input: ??",
                fontSize = 11.sp, color = White)
            if (!shizukuOk) {
                Spacer(Modifier.width(6.dp))
                TextButton(onClick = {
                    ShizukuBridge.requestPermission { ok -> shizukuOk = ok }
                }) { Text("Aktifkan", color = PurpleLight, fontSize = 11.sp) }
            }
        }

        Text("v2.2: semua drag lewat Shizuku `input swipe`. Wajib Shizuku ON.",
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
        ModeButton("Jitter anti-ban", jitter) {
            jitter = !jitter; Prefs.setJitter(ctx, jitter); DragEngine.jitter = jitter
        }

        Spacer(Modifier.height(6.dp))

        // === INJECT ===
        ActionButton("⚡ INJECT", Purple) {
            if (!shizukuOk) {
                log = "✗ Shizuku belum aktif. Tekan Aktifkan dulu."
            } else if (!inputOk) {
                log = "✗ `input` command nggak tersedia di shell Shizuku."
            } else {
                val (ok, details) = applyAll()
                DragEngine.mode = mode
                DragEngine.jitter = jitter
                DragEngine.enabled = true
                Prefs.setEnabled(ctx, true)
                ctx.startForegroundService(Intent(ctx, FloatingOverlayService::class.java))
                log = if (ok) "✓ INJECT berhasil. Drag via Shizuku aktif.\n$details"
                else "⚠ Sebagian tweak gagal:\n$details"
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
            log = "✓ Semua dimatikan."
        }

        ActionButton("Tampilkan Monitoring", BgDark2) {
            Prefs.setMonitorOn(ctx, true)
            ctx.startForegroundService(Intent(ctx, MonitorService::class.java))
            log = "✓ Monitor aktif."
        }

        ActionButton("Matikan Monitoring", BgDark2) {
            Prefs.setMonitorOn(ctx, false)
            ctx.stopService(Intent(ctx, MonitorService::class.java))
            log = "✓ Monitor dimatikan."
        }

        ActionButton("Atur Crosshair", BgDark2) {
            Prefs.setCrosshairOn(ctx, true)
            ctx.startForegroundService(Intent(ctx, CrosshairService::class.java))
            log = "Crosshair aktif."
        }

        ActionButton("Matikan Crosshair", BgDark2) {
            Prefs.setCrosshairOn(ctx, false)
            ctx.stopService(Intent(ctx, CrosshairService::class.java))
            log = "Crosshair dimatikan."
        }

        // Statistik swipe
        Text("Statistik", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = BgDark2),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                Text("✓ ${DragEngine.swipesSent}", color = GreenOk, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("✗ ${DragEngine.swipesFailed}", color = RedWarn, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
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
        modifier = Modifier.fillMaxWidth().height(44.dp)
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
        modifier = Modifier.fillMaxWidth().height(46.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
