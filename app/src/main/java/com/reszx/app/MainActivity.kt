package com.reszx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs
import com.reszx.app.shizuku.ShizukuBridge
import com.reszx.app.ui.GameListScreen
import com.reszx.app.ui.HomeScreen
import com.reszx.app.ui.ReszxTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DragEngine.mode = Prefs.getMode(this)
        DragEngine.enabled = Prefs.isEnabled(this)
        DragEngine.jitter = Prefs.isJitter(this)

        setContent {
            ReszxTheme {
                var screen by remember { mutableStateOf("home") }
                when (screen) {
                    "home" -> HomeScreen(onOpenGames = { screen = "games" })
                    "games" -> GameListScreen(onBack = { screen = "home" })
                }
            }
        }
    }
}