package com.reszx.app.core

/**
 * Tuning v2.2: karena injeksi lewat Shizuku `input swipe` (bukan dispatchGesture),
 * parameter durasi dan multiplier di-tune ulang.
 *
 * swipeDurationMs : durasi tiap swipe (ms). Makin kecil = makin responsif.
 * dragMultiplier  : pengali delta jari → panjang swipe.
 * headshotBias    : boost saat drag ke atas (area head).
 * subStrokes      : jumlah swipe beruntun per move (biar karakter nggak lompat)
 */
enum class SensitivityMode(
    val label: String,
    val desc: String,
    val dragMultiplier: Float,
    val headshotBias: Float,
    val smooth: Float,
    val subStrokes: Int,
    val swipeDurationMs: Int
) {
    LOW(
        "Low Sens",
        "Drag bertenaga, kontrol penuh — sensi FF 0",
        1.3f, 0.10f, 0.30f, 1, 45
    ),
    MEDIUM(
        "Medium Sens",
        "Drag ringan, headshot gampang — sensi FF 0",
        2.2f, 0.35f, 0.50f, 1, 30
    ),
    HIGH(
        "High Sensitivity",
        "Drag pelan sudah muter/headshot — sensi FF 0",
        3.6f, 0.70f, 0.75f, 2, 20
    )
}

object MultiplierOverride {
    var value: Float = 1.0f
    fun effective(mode: SensitivityMode): Float =
        (mode.dragMultiplier * value).coerceIn(0.3f, 9.0f)
}
