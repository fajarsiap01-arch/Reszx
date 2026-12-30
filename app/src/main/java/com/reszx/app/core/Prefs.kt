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

    private fun sp(ctx: Context) = ctx.getSharedPreferences(P, Context.MODE_PRIVATE)

    // --- mode ---
    fun getMode(ctx: Context): SensitivityMode {
        val v = sp(ctx).getString(K_MODE, "MEDIUM")
        return runCatching { SensitivityMode.valueOf(v ?: "MEDIUM") }
            .getOrDefault(SensitivityMode.MEDIUM)
    }
    fun setMode(ctx: Context, m: SensitivityMode) =
        sp(ctx).edit().putString(K_MODE, m.name).apply()

    // --- games ---
    fun getGames(ctx: Context): Set<String> =
        sp(ctx).getStringSet(K_GAMES, emptySet()) ?: emptySet()
    fun addGame(ctx: Context, pkg: String) {
        val s = getGames(ctx).toMutableSet(); s.add(pkg)
        sp(ctx).edit().putStringSet(K_GAMES, s).apply()
    }
    fun removeGame(ctx: Context, pkg: String) {
        val s = getGames(ctx).toMutableSet(); s.remove(pkg)
        sp(ctx).edit().putStringSet(K_GAMES, s).apply()
    }

    // --- enabled state ---
    fun isEnabled(ctx: Context) = sp(ctx).getBoolean(K_ENABLED, false)
    fun setEnabled(ctx: Context, v: Boolean) =
        sp(ctx).edit().putBoolean(K_ENABLED, v).apply()

    // --- jitter ---
    fun isJitter(ctx: Context) = sp(ctx).getBoolean(K_JITTER, true)
    fun setJitter(ctx: Context, v: Boolean) =
        sp(ctx).edit().putBoolean(K_JITTER, v).apply()

    // --- bubble visible ---
    fun isBubbleVisible(ctx: Context) = sp(ctx).getBoolean(K_BUBBLE_VISIBLE, true)
    fun setBubbleVisible(ctx: Context, v: Boolean) =
        sp(ctx).edit().putBoolean(K_BUBBLE_VISIBLE, v).apply()

    // --- per-game mode ---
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

    // --- bubble position ---
    fun getBubbleX(ctx: Context) = sp(ctx).getInt(K_BUBBLE_X, 60)
    fun setBubbleX(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_X, v).apply()
    fun getBubbleY(ctx: Context) = sp(ctx).getInt(K_BUBBLE_Y, 300)
    fun setBubbleY(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_Y, v).apply()

    // --- bubble size (dp) ---
    fun getBubbleSize(ctx: Context) = sp(ctx).getInt(K_BUBBLE_SIZE, 72)
    fun setBubbleSize(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_SIZE, v).apply()

    // --- bubble color (ARGB int) ---
    fun getBubbleColor(ctx: Context) = sp(ctx).getInt(K_BUBBLE_COLOR, 0xFF7C3AED.toInt())
    fun setBubbleColor(ctx: Context, v: Int) = sp(ctx).edit().putInt(K_BUBBLE_COLOR, v).apply()

    // --- auto-enable saat game foreground ---
    fun isAutoEnable(ctx: Context) = sp(ctx).getBoolean(K_AUTO_ENABLE, true)
    fun setAutoEnable(ctx: Context, v: Boolean) =
        sp(ctx).edit().putBoolean(K_AUTO_ENABLE, v).apply()

    // --- multiplier override slider ---
    fun getMultOverride(ctx: Context) = sp(ctx).getFloat(K_MULT_OVERRIDE, 1.0f)
    fun setMultOverride(ctx: Context, v: Float) =
        sp(ctx).edit().putFloat(K_MULT_OVERRIDE, v.coerceIn(0.5f, 4.0f)).apply()

    // --- Shizuku fallback ---
    fun isShizukuFallback(ctx: Context) = sp(ctx).getBoolean(K_SHIZUKU_FALLBACK, true)
    fun setShizukuFallback(ctx: Context, v: Boolean) =
        sp(ctx).edit().putBoolean(K_SHIZUKU_FALLBACK, v).apply()
}
