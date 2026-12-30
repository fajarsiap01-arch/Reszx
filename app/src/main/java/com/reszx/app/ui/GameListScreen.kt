package com.reszx.app.ui

import android.content.pm.PackageManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.reszx.app.core.Prefs
import com.reszx.app.core.SensitivityMode
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun GameListScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var games by remember { mutableStateOf(Prefs.getGames(ctx)) }
    var installed by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var modeEdit by remember { mutableStateOf<Pair<String, String>?>(null) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val pm = ctx.packageManager
        val pkgs = pm.getInstalledPackages(PackageManager.GET_META_DATA)
        installed = pkgs.mapNotNull { p ->
            val app = p.applicationInfo ?: return@mapNotNull null
            pm.getApplicationLabel(app).toString() to p.packageName
        }.sortedBy { it.first }
    }

    val filtered = remember(installed, query) {
        if (query.isBlank()) installed
        else installed.filter {
            it.first.contains(query, true) || it.second.contains(query, true)
        }
    }

    Column(Modifier.fillMaxSize().background(Bg).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = PurpleDark) }
            Text("Kelola Game", fontSize = 22.sp, fontWeight = FontWeight.Black, color = PurpleDark)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Cari game...", color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Purple) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Text("✓ tambah/hapus  ·  ⚙ mode per-game  ·  ▶ launch",
            fontSize = 11.sp, color = Color.Gray)
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { (label, pkg) ->
                val added = games.contains(pkg)
                val perMode = Prefs.getGameMode(ctx, pkg)
                Card(
                    colors = CardDefaults.cardColors(containerColor = White),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(label, fontWeight = FontWeight.Bold, color = PurpleDark, fontSize = 14.sp)
                            Text(pkg + (perMode?.let { "  ·  ${it.label}" } ?: ""),
                                fontSize = 11.sp, color = Color.Gray)
                        }
                        IconButton(onClick = {
                            if (added) Prefs.removeGame(ctx, pkg) else Prefs.addGame(ctx, pkg)
                            games = Prefs.getGames(ctx)
                        }) {
                            Icon(
                                if (added) Icons.Default.CheckCircle else Icons.Default.AddCircleOutline,
                                if (added) "Hapus" else "Tambah",
                                tint = if (added) Color(0xFF10B981) else Purple
                            )
                        }
                        IconButton(onClick = { modeEdit = label to pkg }) {
                            Icon(Icons.Default.Settings, "Set mode", tint = PurpleDark)
                        }
                        IconButton(onClick = { ShizukuBridge.launchApp(pkg) }) {
                            Icon(Icons.Default.Launch, "Launch", tint = PurpleDark)
                        }
                    }
                }
            }
        }
    }

    modeEdit?.let { (label, pkg) ->
        AlertDialog(
            onDismissRequest = { modeEdit = null },
            title = { Text("Mode untuk $label", color = PurpleDark) },
            text = {
                Column {
                    Text("Default (global)",
                        modifier = Modifier.fillMaxWidth().clickable {
                            Prefs.setGameMode(ctx, pkg, null); modeEdit = null
                        }.padding(12.dp), color = PurpleDark)
                    SensitivityMode.values().forEach { m ->
                        Text(m.label,
                            modifier = Modifier.fillMaxWidth().clickable {
                                Prefs.setGameMode(ctx, pkg, m); modeEdit = null
                            }.padding(12.dp), color = PurpleDark)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { modeEdit = null }) { Text("Tutup") } }
        )
    }
}

