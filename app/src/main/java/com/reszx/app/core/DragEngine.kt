package com.reszx.app.core

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

object DragEngine {

    private var lastX = 0f
    private var lastY = 0f
    private var lastDispatchX = 0f
    private var lastDispatchY = 0f
    private var active = false

    var service: AccessibilityService? = null
    var mode: SensitivityMode = SensitivityMode.MEDIUM
    var enabled: Boolean = false
    var jitter: Boolean = true

    // throttle: minimal jarak (px) sebelum dispatch gesture baru
    private const val MIN_DELTA = 6f
    // durasi total gesture per sub-stroke (ms)
    private const val STROKE_DUR = 14L

    fun onTouchStart(x: Float, y: Float) {
        if (!enabled) return
        lastX = x; lastY = y
        lastDispatchX = x; lastDispatchY = y
        active = true
    }

    fun onTouchMove(x: Float, y: Float) {
        if (!enabled || !active) return

        // throttle: skip kalau gerakan terlalu kecil
        val rawDx = x - lastX
        val rawDy = y - lastY
        if (hypot(rawDx, rawDy) < MIN_DELTA) return

        // apply multiplier + headshot bias (bias hanya kalau drag ke atas = y negatif)
        val bias = if (rawDy < 0f) mode.headshotBias else 0f
        val dx = rawDx * mode.dragMultiplier * (1f + bias)
        val dy = rawDy * mode.dragMultiplier * (1f + bias)

        // jitter random micro-offset
        val jx = if (jitter) Random.nextFloat() * 3f - 1.5f else 0f
        val jy = if (jitter) Random.nextFloat() * 3f - 1.5f else 0f

        val startX = lastDispatchX
        val startY = lastDispatchY
        val endX = x + dx + jx
        val endY = y + dy + jy

        // smooth: pecah gesture jadi N sub-stroke biar karakter nggak lompat
        dispatchChained(startX, startY, endX, endY, mode.subStrokes, mode.smooth)

        lastX = x; lastY = y
        lastDispatchX = endX; lastDispatchY = endY
    }

    fun onTouchEnd() { active = false }

    /**
     * Pecah satu swipe jadi N sub-stroke berurutan, dengan overlap kecil
     * dan durasi total = subStrokes * STROKE_DUR.
     * smooth 0..1 mengatur seberapa halus kurva (interpolation linear vs eased).
     */
    private fun dispatchChained(
        x1: Float, y1: Float, x2: Float, y2: Float,
        strokes: Int, smooth: Float
    ) {
        val svc = service ?: return
        val n = strokes.coerceIn(1, 8)
        val builder = GestureDescription.Builder()

        var prevX = x1
        var prevY = y1
        for (i in 1..n) {
            // eased interpolation: smooth tinggi = ease-out (cepat di awal, pelan di akhir)
            val t = i.toFloat() / n
            val eased = if (smooth > 0.5f) {
                // ease-out cubic
                1f - (1f - t) * (1f - t) * (1f - t)
            } else {
                // linear
                t
            }
            val cx = x1 + (x2 - x1) * eased
            val cy = y1 + (y2 - y1) * eased

            val path = Path().apply {
                moveTo(prevX, prevY)
                lineTo(cx, cy)
            }
            builder.addStroke(
                GestureDescription.StrokeDescription(
                    path,
                    0,
                    STROKE_DUR
                )
            )
            prevX = cx; prevY = cy
        }

        runCatching { svc.dispatchGesture(builder.build(), null, null) }
    }

    fun reset() {
        active = false
    }
}