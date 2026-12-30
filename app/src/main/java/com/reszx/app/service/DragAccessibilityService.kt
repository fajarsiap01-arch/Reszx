package com.reszx.app.service

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs

class DragAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        DragEngine.service = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        // Fallback API < 34: event kasar (bukan delta real, tapi cukup buat trigger)
        when (event.eventType) {
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_START -> {
                // nggak ada koordinat di sini, cuma tanda interaksi mulai
            }
            AccessibilityEvent.TYPE_TOUCH_INTERACTION_END -> {
                DragEngine.onTouchEnd()
            }
        }
    }

    /**
     * API 34+ (Android 14+): MotionEvent global datang ke sini.
     * Ini yang bikin drag full-screen bisa jalan tanpa bubble.
     * Di bawah API 34, method ini nggak dipanggil sistem.
     */
    override fun onMotionEvent(event: MotionEvent?) {
        if (event == null) return
        if (Build.VERSION.SDK_INT < 34) return
        if (!Prefs.isFullscreen(this)) return
        DragEngine.onTouchEvent(event)
    }

    override fun onInterrupt() {
        DragEngine.reset()
    }

    override fun onDestroy() {
        DragEngine.service = null
        super.onDestroy()
    }

    fun forwardTouch(event: MotionEvent) {
        DragEngine.onTouchEvent(event)
    }
}
