package com.reszx.app.core

enum class SensitivityMode(
    val label: String,
    val desc: String,
    val dragMultiplier: Float,
    val headshotBias: Float,
    val smooth: Float,
    val subStrokes: Int
) {
    LOW("Low Sens", "Drag bertenaga — sensi FF 0", 1.2f, 0.15f, 0.35f, 3),
    MEDIUM("Medium Sens", "Drag seimbang, headshot gampang — sensi FF 0", 2.0f, 0.40f, 0.60f, 4),
    HIGH("High Sensitivity", "Drag pelan sudah muter/headshot — sensi FF 0", 3.2f, 0.75f, 0.85f, 5)
}

object MultiplierOverride {
    var value: Float = 1.0f
    fun effective(mode: SensitivityMode): Float =
        (mode.dragMultiplier * value).coerceIn(0.3f, 8.0f)
}