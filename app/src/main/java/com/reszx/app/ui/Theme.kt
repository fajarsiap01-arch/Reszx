package com.reszx.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF7C3AED)
val PurpleDark = Color(0xFF5B21B6)
val PurpleLight = Color(0xFFA78BFA)
val White = Color(0xFFFFFFFF)
val Bg = Color(0xFFFAF7FF)

private val scheme = lightColorScheme(
    primary = Purple,
    onPrimary = White,
    secondary = PurpleDark,
    background = Bg,
    surface = White,
    onSurface = Color(0xFF1F1235),
)

@Composable
fun ReszxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}