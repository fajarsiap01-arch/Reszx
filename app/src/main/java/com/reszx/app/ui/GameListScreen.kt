package com.reszx.app.ui

import android.content.pm.PackageManager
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
import com.reszx.app.shizuku.ShizukuBridge

@Composable
fun GameListScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var games by remember { mutableStateOf(Prefs.getGames(ctx)) }
    var installed by remember { mutableStateOf(emptyList<Pair<String, String>>()) }
    var q by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val pm = ctx.packageManager
        installed = pm.getInstalledPackages(PackageManager.GET_META_DATA).mapNotNull { p ->
            val ai = p.applicationInfo ?: return@mapNotNull null
            pm.getApplicationLabel(ai).toString() to p.packageName
        }.sortedBy { it.first }
    }

    val filtered = installed.filter { q.isBlank() || it.first.contains(q, true) || it.second.contains(q, true) }

    Column(Modifier.fillMaxSize().background(BgDark).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("Kelola Game", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = q, onValueChange = { q = it },
            placeholder = { Text("Cari game...", color = TextMuted) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered) { (label, pkg) ->
                val added = games.contains(pkg)
                Card(colors = CardDefaults.cardColors(containerColor = BgDark2), shape = RoundedCornerShape(12.dp)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(label, color = White, fontWeight = FontWeight.Bold)
                            Text(pkg, color = TextMuted, fontSize = 11.sp)
                        }
                        IconButton(onClick = {
                            if (added) Prefs.removeGame(ctx, pkg) else Prefs.addGame(ctx, pkg)
                            games = Prefs.getGames(ctx)
                        }) {
                            Icon(if (added) Icons.Default.CheckCircle else Icons.Default.AddCircleOutline,
                                null, tint = if (added) GreenOk else PurpleLight)
                        }
                        IconButton(onClick = { ShizukuBridge.launchApp(pkg) }) {
                            Icon(Icons.Default.Launch, null, tint = PurpleLight)
                        }
                    }
                }
            }
        }
    }
}