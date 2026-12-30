package com.reszx.app.core

import com.reszx.app.shizuku.ShizukuBridge

object Tweaks {

    fun touchOptimized(): Pair<Boolean, String> = ShizukuBridge.shellMulti(listOf(
        "settings put secure touch_blocking_period 0",
        "settings put system pointer_speed 7"
    ))

    fun lockRefreshRate(): Pair<Boolean, String> = ShizukuBridge.shellMulti(listOf(
        "settings put system peak_refresh_rate 120",
        "settings put system min_refresh_rate 120"
    ))

    fun dontDisturb(): Pair<Boolean, String> = ShizukuBridge.shellMulti(listOf(
        "settings put global zen_mode 1",
        "settings put global window_animation_scale 0",
        "settings put global transition_animation_scale 0",
        "settings put global animator_duration_scale 0"
    ))

    fun disableBatterySaver(): Pair<Boolean, String> = ShizukuBridge.shellMulti(listOf(
        "settings put global low_power 0",
        "cmd power set-adaptive-power-saver-enabled false"
    ))

    fun optimizedBoost(): Pair<Boolean, String> = ShizukuBridge.shellMulti(listOf(
        "cmd power set-mode 0",
        "settings put global always_finish_activities 0"
    ))

    fun resetAll(): Pair<Boolean, String> = ShizukuBridge.shellMulti(listOf(
        "settings put secure touch_blocking_period 400",
        "settings put system pointer_speed 1",
        "settings delete system peak_refresh_rate",
        "settings delete system min_refresh_rate",
        "settings put global zen_mode 0",
        "settings put global window_animation_scale 1",
        "settings put global transition_animation_scale 1",
        "settings put global animator_duration_scale 1",
        "settings put global low_power 0",
        "settings put global always_finish_activities 0"
    ))

    /** Kirim broadcast ke sistem buat reload setting (trigger frame refresh) */
    fun reloadSystemUi(): Pair<Boolean, String> = ShizukuBridge.shell(
        "killall -HUP system_server 2>/dev/null || true"
    )
}