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

    private fun sp(ctx: Context) = ctx.getSharedPreferences(P, Context.MODE_PRIVATE)

    fun getMode(ctx: Context): SensitivityMode {
        val v = sp(ctx).getString(K_MODE, "MEDIUM")
        return runCatching { SensitivityMode.valueOf(v ?: "MEDIUM") }.getOrDefault(SensitivityMode.MEDIUM)
    }
    fun setMode(ctx: Context, m: SensitivityMode) = sp(ctx).edit().putString(K_MODE, m.name).apply()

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
}