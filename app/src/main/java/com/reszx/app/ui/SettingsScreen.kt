package com.reszx.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reszx.app.core.MultiplierOverride
import com.reszx.app.core.Prefs

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var mult by remember { mutableStateOf(Prefs.getMultOverride(ctx)) }
    var bubbleSize by remember { mutableStateOf(Prefs.getBubbleSize(ctx)) }
    var bubbleColor by remember { mutableStateOf(Prefs.getBubbleColor(ctx)) }

    Column(Modifier.fillMaxSize().background(BgDark).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = White) }
            Text("Pengaturan", fontWeight = FontWeight.Black, fontSize = 18.sp, color = White)
        }

        Text("Multiplier Override", color = White, fontWeight = FontWeight.Bold)
        Text("${"%.2f".format(mult)}×", color = PurpleLight)
        Slider(
            value = mult, onValueChange = { mult = it; Prefs.setMultOverride(ctx, it); MultiplierOverride.value = it },
            valueRange = 0.5f..4f, steps = 6
        )

        Text("Ukuran Bubble ${bubbleSize}dp", color = White, fontWeight = FontWeight.Bold)
        Slider(
            value = bubbleSize.toFloat(), onValueChange = { bubbleSize = it.toInt(); Prefs.setBubbleSize(ctx, bubbleSize) },
            valueRange = 48f..120f, steps = 7
        )

        Text("Warna Bubble", color = White, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0xFF7C3AED, 0xFFEC4899, 0xFF3B82F6, 0xFF10B981, 0xFFF59E0B, 0xFFEF4444).forEach { c ->
                val colorInt = c.toInt()
                Box(
                    Modifier.size(36.dp).background(androidx.compose.ui.graphics.Color(colorInt), androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                        .then(Modifier)
                )
                IconButton(onClick = { bubbleColor = colorInt; Prefs.setBubbleColor(ctx, colorInt) }) {
                    Icon(
                        if (bubbleColor == colorInt) Icons.Default.CheckCircle else Icons.Default.Circle,
                        null, tint = androidx.compose.ui.graphics.Color(colorInt)
                    )
                }
            }
        }
    }
}