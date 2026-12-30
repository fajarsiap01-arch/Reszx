package com.reszx.app.core

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.MotionEvent
import kotlin.math.hypot
import kotlin.random.Random

object DragEngine {
    private val pointerX = mutableMapOf<Int, Float>()
    private val pointerY = mutableMapOf<Int, Float>()
    private val dispatchX = mutableMapOf<Int, Float>()
    private val dispatchY = mutableMapOf<Int, Float>()
    private val lastDispatchTime = mutableMapOf<Int, Long>()

    var service: AccessibilityService? = null
    var mode: SensitivityMode = SensitivityMode.MEDIUM
    var enabled: Boolean = false
    var jitter: Boolean = true
    var screenHeight: Int = 1920
    var shizukuFallback: ((Float, Float, Float, Float, Long) -> Unit)? = null

    private const val MIN_DELTA = 6f
    private const val STROKE_DUR = 14L
    private const val MIN_DISPATCH_INTERVAL_MS = 40L

    fun onTouchEvent(event: MotionEvent) {
        if (!enabled) return
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                val x = if (idx == 0) event.rawX else event.getX(idx) + (event.rawX - event.getX(0))
                val y = if (idx == 0) event.rawY else event.getY(idx) + (event.rawY - event.getY(0))
                pointerX[id] = x; pointerY[id] = y
                dispatchX[id] = x; dispatchY[id] = y
                lastDispatchTime[id] = 0L
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val x = if (i == 0) event.rawX else event.getX(i) + (event.rawX - event.getX(0))
                    val y = if (i == 0) event.rawY else event.getY(i) + (event.rawY - event.getY(0))
                    val lastX = pointerX[id] ?: continue
                    val lastY = pointerY[id] ?: continue
                    handleMove(id, lastX, lastY, x, y)
                    pointerX[id] = x; pointerY[id] = y
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                pointerX.remove(id); pointerY.remove(id)
                dispatchX.remove(id); dispatchY.remove(id)
                lastDispatchTime.remove(id)
            }
        }
    }

    fun onTouchStart(x: Float, y: Float) {
        pointerX[0] = x; pointerY[0] = y
        dispatchX[0] = x; dispatchY[0] = y
        lastDispatchTime[0] = 0L
    }
    fun onTouchMove(x: Float, y: Float) {
        val lastX = pointerX[0] ?: x
        val lastY = pointerY[0] ?: y
        handleMove(0, lastX, lastY, x, y)
        pointerX[0] = x; pointerY[0] = y
    }
    fun onTouchEnd() {
        pointerX.remove(0); pointerY.remove(0)
        dispatchX.remove(0); dispatchY.remove(0)
        lastDispatchTime.remove(0)
    }

    private fun handleMove(id: Int, lastX: Float, lastY: Float, x: Float, y: Float) {
        val rawDx = x - lastX
        val rawDy = y - lastY
        if (hypot(rawDx, rawDy) < MIN_DELTA) return

        val now = System.currentTimeMillis()
        val last = lastDispatchTime[id] ?: 0L
        if (now - last < MIN_DISPATCH_INTERVAL_MS) return
        lastDispatchTime[id] = now

        val mult = MultiplierOverride.effective(mode)
        val upward = if (rawDy < 0f) 1f else 0f
        val zoneBias = Offsets.upwardBias(y, screenHeight)
        val bias = mode.headshotBias * upward * zoneBias

        val dx = rawDx * mult * (1f + bias)
        val dy = rawDy * mult * (1f + bias)

        val jx = if (jitter) Random.nextFloat() * 6f - 3f else 0f
        val jy = if (jitter) Random.nextFloat() * 6f - 3f else 0f
        val dur = if (jitter) Random.nextLong(10L, 22L) else STROKE_DUR

        val startX = dispatchX[id] ?: lastX
        val startY = dispatchY[id] ?: lastY
        val endX = x + dx + jx
        val endY = y + dy + jy

        val n = if (jitter) (mode.subStrokes + Random.nextInt(-1, 2)).coerceAtLeast(1)
        else mode.subStrokes

        dispatchChained(startX, startY, endX, endY, n, mode.smooth)
        dispatchX[id] = endX; dispatchY[id] = endY
    }

    private fun dispatchChained(x1: Float, y1: Float, x2: Float, y2: Float, strokes: Int, smooth: Float) {
        val svc = service
        if (svc == null) {
            shizukuFallback?.invoke(x1, y1, x2, y2, STROKE_DUR * strokes)
            return
        }
        val n = strokes.coerceIn(1, 8)
        // A gesture cannot contain overlapping strokes for the same pointer.
        // Use one continuous path instead of simultaneous independent strokes.
        val path = Path().apply {
            moveTo(x1.coerceAtLeast(0f), y1.coerceAtLeast(0f))
            for (i in 1..n) {
                val t = i.toFloat() / n
                val eased = if (smooth > 0.5f) 1f - (1f - t) * (1f - t) * (1f - t) else t
                lineTo((x1 + (x2 - x1) * eased).coerceAtLeast(0f),
                    (y1 + (y2 - y1) * eased).coerceAtLeast(0f))
            }
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0L, (STROKE_DUR * n).coerceAtLeast(1L)))
            .build()
        svc.dispatchGesture(gesture, null, null)
    }

    fun reset() {
        pointerX.clear(); pointerY.clear()
        dispatchX.clear(); dispatchY.clear()
        lastDispatchTime.clear()
    }
}