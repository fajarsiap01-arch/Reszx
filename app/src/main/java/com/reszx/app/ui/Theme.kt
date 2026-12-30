package com.reszx.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF1A0B2E)
val BgDark2 = Color(0xFF241242)
val CardBg = Color(0xFF2E1A52)
val Purple = Color(0xFF7C3AED)
val PurpleLight = Color(0xFFA78BFA)
val PurpleDark = Color(0xFF5B21B6)
val White = Color(0xFFFFFFFF)
val TextMuted = Color(0xFF9CA3AF)
val GreenOk = Color(0xFF10B981)
val GreenBtn = Color(0xFF15803D)
val RedWarn = Color(0xFFEF4444)

private val scheme = darkColorScheme(
    primary = Purple,
    onPrimary = White,
    secondary = PurpleLight,
    background = BgDark,
    surface = CardBg,
    onSurface = White
)

@Composable
fun ReszxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}