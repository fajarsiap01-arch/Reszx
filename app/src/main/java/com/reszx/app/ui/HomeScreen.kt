package com.reszx.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.Prefs
import com.reszx.app.core.Tweaks
import com.reszx.app.service.CrosshairService
import com.reszx.app.service.FloatingOverlayService
import com.reszx.app.service.MonitorService
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun HomeScreen(
    onOpenFreeFire: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val ctx = LocalContext.current
    var shizukuOk by remember { mutableStateOf(ShizukuBridge.hasPermission()) }
    var toast by remember { mutableStateOf<String?>(null) }
    var logText by remember { mutableStateOf("Reszx ready.") }

    fun action(label: String, block: () -> Pair<Boolean, String>) {
        if (!shizukuOk) {
            logText = "[FAIL] Shizuku belum aktif."
            toast = "✗ Aktifkan Shizuku dulu"
            return
        }
        val (ok, msg) = block()
        logText = "[${if (ok) "OK" else "FAIL"}] $label → $msg"
        toast = if (ok) "✓ $label" else "✗ $label"
    }

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF100E23), Color(0xFF241847)))).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // HEADER
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(Brush.verticalGradient(listOf(Color(0xFF534578), Color(0xFF292044))), RoundedCornerShape(12.dp)).border(1.dp, Color(0xFF7056A3), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.Star, null, tint = PurpleLight) }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("RESZX TOOLS", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
                Text("Tools terbaik untuk kamu!", fontSize = 11.sp, color = TextMuted)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, null, tint = PurpleLight)
            }
        }

        // Shizuku status pill
        Row(
            Modifier.background(BgDark2, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).background(if (shizukuOk) GreenOk else RedWarn, RoundedCornerShape(4.dp)))
            Spacer(Modifier.width(6.dp))
            Text(if (shizukuOk) "Shizuku: TERHUBUNG (ON)" else "Shizuku: BELUM AKTIF",
                fontSize = 11.sp, color = White)
        }

        // BANNER
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF30264F)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF66518D), RoundedCornerShape(18.dp))
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Selamat Datang\ndi RESZX TOOLS!", fontWeight = FontWeight.Black, color = White, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Atur fitur dan sensitivitas Reszx.", fontSize = 11.sp, color = TextMuted)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onOpenFreeFire,
                        colors = ButtonDefaults.buttonColors(containerColor = Purple),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Mulai →", fontWeight = FontWeight.Bold) }
                }
                Icon(Icons.Default.Android, null, tint = PurpleLight, modifier = Modifier.size(80.dp))
            }
        }

        // FITUR UTAMA
        Text("Fitur Utama", fontWeight = FontWeight.Bold, color = White, fontSize = 14.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MainTile("FREE FIRE", Icons.Default.GpsFixed, Modifier.weight(1f)) { onOpenFreeFire() }
            MainTile("GAMES", Icons.Default.Gamepad, Modifier.weight(1f)) { onOpenGames() }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MainTile("AKTIFKAN SHIZUKU", Icons.Default.PowerSettingsNew, Modifier.weight(1f)) {
                ShizukuBridge.requestPermission { ok ->
                    shizukuOk = ok
                    toast = if (ok) "✓ Shizuku aktif" else "✗ Izin ditolak"
                }
            }
            MainTile("RESET SEMUA", Icons.Default.Refresh, Modifier.weight(1f)) {
                action("Reset semua") { Tweaks.resetAll() }
                ctx.stopService(Intent(ctx, FloatingOverlayService::class.java))
                ctx.stopService(Intent(ctx, CrosshairService::class.java))
                ctx.stopService(Intent(ctx, MonitorService::class.java))
                Prefs.setEnabled(ctx, false)
                Prefs.setCrosshairOn(ctx, false)
                Prefs.setMonitorOn(ctx, false)
            }
        }

        // INFO
        Card(
            colors = CardDefaults.cardColors(containerColor = BgDark2),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Campaign, null, tint = PurpleLight)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Info Penting!", fontWeight = FontWeight.Bold, color = White)
                    Text("Set sensi FF ke 0 di game. Reszx handle drag.",
                        fontSize = 11.sp, color = TextMuted)
                }
            }
        }

        // LOG
        Text("LOG", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Bold)
        Card(
            colors = CardDefaults.cardColors(containerColor = BgDark2),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(logText, Modifier.padding(12.dp), color = PurpleLight, fontSize = 11.sp)
        }

        Spacer(Modifier.height(20.dp))
    }

    toast?.let {
        LaunchedEffect(it) {
            kotlinx.coroutines.delay(1500)
            toast = null
        }
        Box(Modifier.fillMaxSize().padding(bottom = 40.dp), contentAlignment = Alignment.BottomCenter) {
            Card(
                colors = CardDefaults.cardColors(containerColor = White),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(it, Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = BgDark, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MainTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = BgDark2),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(64.dp).border(1.dp, Color(0xFF69529B), RoundedCornerShape(14.dp))
    ) {
        Row(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF493D69), Color(0xFF292044)))).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = PurpleLight, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, color = White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}