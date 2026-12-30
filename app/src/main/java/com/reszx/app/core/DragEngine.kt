package com.reszx.app.core

import android.view.MotionEvent
import com.reszx.app.shizuku.ShizukuBridge
import kotlin.math.hypot
import kotlin.random.Random

/**
 * v2.2: SEMUA eksekusi drag lewat Shizuku `input swipe`.
 * AccessibilityService cuma jadi jembatan dapet koordinat (onMotionEvent).
 *
 * Kelebihan: nggak kena rate-limit dispatchGesture, hasilnya PASTI kerasa.
 * Kekurangan: butuh Shizuku aktif. Kalau Shizuku mati, enabled = false.
 */
object DragEngine {

    private val pointerX = mutableMapOf<Int, Float>()
    private val pointerY = mutableMapOf<Int, Float>()
    private val lastDispatchTime = mutableMapOf<Int, Long>()

    var mode: SensitivityMode = SensitivityMode.MEDIUM
    var enabled: Boolean = false
    var jitter: Boolean = true
    var screenHeight: Int = 1920

    private const val MIN_DELTA = 4f
    private const val MIN_DISPATCH_INTERVAL_MS = 20L

    // statistik buat monitor
    var swipesSent: Long = 0L
        private set
    var swipesFailed: Long = 0L
        private set

    fun onTouchEvent(event: MotionEvent) {
        if (!enabled) return
        if (!ShizukuBridge.hasPermission()) return

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val idx = event.actionIndex
                val id = event.getPointerId(idx)
                val x = if (idx == 0) event.rawX else event.getX(idx) + (event.rawX - event.getX(0))
                val y = if (idx == 0) event.rawY else event.getY(idx) + (event.rawY - event.getY(0))
                pointerX[id] = x; pointerY[id] = y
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
                lastDispatchTime.remove(id)
            }
        }
    }

    fun onTouchStart(x: Float, y: Float) {
        pointerX[0] = x; pointerY[0] = y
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

        val jx = if (jitter) Random.nextFloat() * 5f - 2.5f else 0f
        val jy = if (jitter) Random.nextFloat() * 5f - 2.5f else 0f

        val endX = (x + dx + jx).coerceAtLeast(0f)
        val endY = (y + dy + jy).coerceAtLeast(0f)

        // pecah jadi sub-stroke kalau mode minta
        val n = mode.subStrokes.coerceAtLeast(1)
        val segDur = if (jitter) {
            (mode.swipeDurationMs + Random.nextInt(-4, 6)).coerceAtLeast(8).toLong()
        } else mode.swipeDurationMs.toLong()

        if (n == 1) {
            // satu swipe langsung dari titik jari ke titik target
            val ok = ShizukuBridge.inputSwipe(lastX, lastY, endX, endY, segDur)
            if (ok) swipesSent++ else swipesFailed++
        } else {
            // multi-segmen: interpolasi dari lastX,lastY ke endX,endY
            val segs = mutableListOf<Pair<Float, Float>>()
            segs.add(lastX to lastY)
            for (i in 1..n) {
                val t = i.toFloat() / n
                val eased = if (mode.smooth > 0.5f) {
                    1f - (1f - t) * (1f - t) * (1f - t)
                } else t
                val cx = lastX + (endX - lastX) * eased
                val cy = lastY + (endY - lastY) * eased
                segs.add(cx to cy)
            }
            val ok = ShizukuBridge.inputSwipeMulti(segs, segDur)
            if (ok) swipesSent++ else swipesFailed++
        }
    }

    fun reset() {
        pointerX.clear(); pointerY.clear()
        lastDispatchTime.clear()
    }
}
