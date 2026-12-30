package com.reszx.app.core

/**
 * Referensi koordinat head Free Fire — bukan memory offset,
 * ini cuma normalisasi arah drag ke atas (screen-space).
 * Dipakai DragEngine buat bias headshot: kalau drag terjadi
 * di area atas-layar (kemungkinan besar arah head), boost lebih besar.
 */
object Offsets {
    // Rasio area headshot: 35% atas layar
    const val HEAD_ZONE_TOP_RATIO = 0.35f

    // Ambang minimal drag ke atas (px) supaya dianggap "aim ke head"
    const val MIN_UPWARD_PX = 8f

    // Rentang jari: 0..1, makin ke atas makin besar boost
    fun upwardBias(y: Float, screenHeight: Int): Float {
        if (screenHeight <= 0) return 0f
        val ratio = (y / screenHeight).coerceIn(0f, 1f)
        return if (ratio < HEAD_ZONE_TOP_RATIO) {
            // di area atas → boost penuh
            1f
        } else {
            // di area bawah → boost menurun linear
            (1f - (ratio - HEAD_ZONE_TOP_RATIO) / (1f - HEAD_ZONE_TOP_RATIO))
                .coerceIn(0f, 1f)
        }
    }
}
