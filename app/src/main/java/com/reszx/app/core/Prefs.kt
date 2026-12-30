package com.reszx.app.core

import android.content.Context

object Prefs {
    private const val P = "reszx_prefs"
    private const val K_MODE = "mode"
    private const val K_GAMES = "games"
    private const val K_ENABLED = "enabled"
    private const val K_JITTER = "jitter"
    private const val K_PER_GAME = "per_game_"
    private const val K_BUBBLE_VISIBLE = "bubble_visible"
    private const val K_BUBBLE_X = "bubble_x"
    private const val K_BUBBLE_Y = "bubble_y"
    private const val K_BUBBLE_SIZE = "bubble_size"
    private const val K_BUBBLE_COLOR = "bubble_color"
    private const val K_AUTO_ENABLE = "auto_enable"
    private const val K_MULT_OVERRIDE = "mult_override"
    private const val K_SHIZUKU_FALLBACK = "shizuku_fallback"
    private const val K_FULLSCREEN = "fullscreen"
    private const val K_CROSSHAIR_ON = "crosshair_on"
    private const val K_CROSSHAIR_COLOR = "crosshair_color"
    private const val K_MONITOR_ON = "monitor_on"

    private fun sp(ctx: Context) = ctx.getSharedPreferences(P, Context.MODE_PRIVATE)

    fun getMode(ctx: Context): SensitivityMode {
        val v = sp(ctx).getString(K_MODE, "MEDIUM")
        return runCatching { SensitivityMode.valueOf(v ?: "MEDIUM") }.getOrDefault(SensitivityMode.MEDIUM)
    }
    fun setMode(ctx: Context, m: SensitivityMode) = sp(ctx).edit().putString(K_MODE, m.name).apply()

    fun getGames(ctx: Context): Set<String> = sp(ctx).getStringSet(K_GAMES, emptySet()) ?: emptySet()
    fun addGame(ctx: Context, pkg: String) {
        val s = getGames(ctx).toMutableSet(); s.add(pkg)
        sp(ctx).edit().putStringSet(K_GAMES, s).apply()
    }
    fun removeGame(ctx: Context, pkg: String) {
        val s = getGames(ctx).toMutableSet(); s.remove(pkg)
        sp(ctx).edit().putStringSet(K_GAMES, s).apply()
    }

    fun isEnabled(ctx: Context) = sp(ctx).getBoolean(K_ENABLED, false)
    fun setEnabled(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_ENABLED, v).apply()
    fun isJitter(ctx: Context) = sp(ctx).getBoolean(K_JITTER, true)
    fun setJitter(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_JITTER, v).apply()
    fun isBubbleVisible(ctx: Context) = sp(ctx).getBoolean(K_BUBBLE_VISIBLE, true)
    fun setBubbleVisible(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_BUBBLE_VISIBLE, v).apply()

    fun getGameMode(ctx: Context, pkg: String): SensitivityMode? {
        val v = sp(ctx).getString(K_PER_GAME + pkg, null) ?: return null
        return runCatching { SensitivityMode.valueOf(v) }.getOrNull()
    }
    fun setGameMode(ctx: Context, pkg: String, m: SensitivityMode?) {
        val e = sp(ctx).edit()
        if (m == null) e.remove(K_PER_GAME + pkg) else e.putString(K_PER_GAME + pkg, m.name)
        e.apply()
    }
    fun resolveMode(ctx: Context, pkg: String?): SensitivityMode =
        pkg?.let { getGameMode(ctx, it) } ?: getMode(ctx)

    fun getBubbleX(ctx: Context) = sp(ctx).getInt(K_BUBBLE_X, 60)
    fun setBubbleX(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_X, v).apply()
    fun getBubbleY(ctx: Context) = sp(ctx).getInt(K_BUBBLE_Y, 300)
    fun setBubbleY(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_Y, v).apply()
    fun getBubbleSize(ctx: Context) = sp(ctx).getInt(K_BUBBLE_SIZE, 72)
    fun setBubbleSize(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_SIZE, v).apply()
    fun getBubbleColor(ctx: Context) = sp(ctx).getInt(K_BUBBLE_COLOR, 0xFF7C3AED.toInt())
    fun setBubbleColor(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_COLOR, v).apply()

    fun isAutoEnable(ctx: Context) = sp(ctx).getBoolean(K_AUTO_ENABLE, true)
    fun setAutoEnable(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_AUTO_ENABLE, v).apply()
    fun getMultOverride(ctx: Context) = sp(ctx).getFloat(K_MULT_OVERRIDE, 1.0f)
    fun setMultOverride(ctx: Context, v: Float) = sp(ctx).edit().putFloat(K_MULT_OVERRIDE, v.coerceIn(0.5f, 4.0f)).apply()
    fun isShizukuFallback(ctx: Context) = sp(ctx).getBoolean(K_SHIZUKU_FALLBACK, true)
    fun setShizukuFallback(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_SHIZUKU_FALLBACK, v).apply()
    fun isFullscreen(ctx: Context) = sp(ctx).getBoolean(K_FULLSCREEN, false)
    fun setFullscreen(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_FULLSCREEN, v).apply()

    fun isCrosshairOn(ctx: Context) = sp(ctx).getBoolean(K_CROSSHAIR_ON, false)
    fun setCrosshairOn(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_CROSSHAIR_ON, v).apply()
    fun getCrosshairColor(ctx: Context) = sp(ctx).getInt(K_CROSSHAIR_COLOR, 0xFFFF0000.toInt())
    fun setCrosshairColor(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_CROSSHAIR_COLOR, v).apply()

    fun isMonitorOn(ctx: Context) = sp(ctx).getBoolean(K_MONITOR_ON, false)
    fun setMonitorOn(ctx: Context, v: Boolean) = sp(ctx).edit().putBoolean(K_MONITOR_ON, v).apply()
    fun getCrosshairStyle(ctx: Context) = sp(ctx).getInt("cross_style", 0)
    fun setCrosshairStyle(ctx: Context, v: Int) = sp(ctx).edit().putInt("cross_style", v.coerceIn(0, 4)).apply()
    fun getCrosshairSize(ctx: Context) = sp(ctx).getInt("cross_size", 50)
    fun setCrosshairSize(ctx: Context, v: Int) = sp(ctx).edit().putInt("cross_size", v.coerceIn(10, 100)).apply()
    fun getCrosshairOpacity(ctx: Context) = sp(ctx).getInt("cross_opacity", 100)
    fun setCrosshairOpacity(ctx: Context, v: Int) = sp(ctx).edit().putInt("cross_opacity", v.coerceIn(0, 100)).apply()
}
