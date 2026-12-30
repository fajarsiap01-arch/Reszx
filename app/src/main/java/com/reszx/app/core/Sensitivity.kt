package com.reszx.app.core

/**
 * Konsep: user set sensi FF ke 0 (paling rendah).
 * Reszx yang inject gerakan drag lewat dispatchGesture.
 * Jadi angka di bawah = kekuatan dorongan Reszx, bukan sensi game.
 *
 * dragMultiplier   : pengali delta jari → swipe (makin tinggi = makin licin)
 * headshotBias     : bias tambahan saat drag ke atas (arah head)
 * smooth           : 0..1, makin tinggi = makin dipecah sub-stroke (halus)
 * subStrokes       : jumlah pecahan gesture (biar nggak overshoot)
 */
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