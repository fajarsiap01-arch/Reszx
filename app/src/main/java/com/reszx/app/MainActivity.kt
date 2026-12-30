package com.reszx.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs
import com.reszx.app.ui.*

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
                    "home" -> HomeScreen(
                        onOpenFreeFire = { screen = "ff" },
                        onOpenGames = { screen = "games" },
                        onOpenSettings = { screen = "settings" }
                    )
                    "ff" -> FreeFireScreen(onBack = { screen = "home" })
                    "games" -> GameListScreen(onBack = { screen = "home" })
                    "settings" -> SettingsScreen(onBack = { screen = "home" })
                }
            }
        }
    }
}