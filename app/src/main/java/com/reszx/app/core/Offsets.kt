package com.reszx.app.core

object Offsets {
    const val HEAD_ZONE_TOP_RATIO = 0.35f
    const val MIN_UPWARD_PX = 8f

    fun upwardBias(y: Float, screenHeight: Int): Float {
        if (screenHeight <= 0) return 0f
        val ratio = (y / screenHeight).coerceIn(0f, 1f)
        return if (ratio < HEAD_ZONE_TOP_RATIO) 1f
        else (1f - (ratio - HEAD_ZONE_TOP_RATIO) / (1f - HEAD_ZONE_TOP_RATIO)).coerceIn(0f, 1f)
    }
}