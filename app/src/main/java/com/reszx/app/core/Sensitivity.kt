package com.reszx.app.core

enum class SensitivityMode(
    val label: String,
    val desc: String,
    val dragMultiplier: Float,
    val headshotBias: Float,
    val smooth: Float,
    val subStrokes: Int
) {
    LOW(
        "Low",
        "Drag bertenaga, kontrol penuh — sensi FF 0",
        1.4f, 0.20f, 0.40f, 3
    ),
    MEDIUM(
        "Medium",
        "Drag ringan, headshot gampang — sensi FF 0",
        2.2f, 0.45f, 0.65f, 4
    ),
    HIGH(
        "High",
        "Drag pelan sudah headshot — sensi FF 0",
        3.4f, 0.80f, 0.85f, 5
    )
}

/**
 * Override manual: kalau user geser slider, multiplier efektif
 * = mode.dragMultiplier * sliderMultiplier (0.5..4.0).
 * Disimpan di Prefs sebagai float.
 */
object MultiplierOverride {
    var value: Float = 1.0f
    fun effective(mode: SensitivityMode): Float =
        (mode.dragMultiplier * value).coerceIn(0.4f, 8.0f)
}
