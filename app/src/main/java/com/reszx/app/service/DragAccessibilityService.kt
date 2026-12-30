package com.reszx.app.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs

/**
 * v2.2-fix: onMotionEvent() DIHAPUS.
 * Alasan: (1) SDK 34 butuh setMotionEventSources() manual,
 *         (2) FLAG_REQUEST_TOUCH_EXPLORATION_MODE blokir touchscreen event,
 *         (3) signature override di Kotlin nggak valid tanpa itu.
 *
 * Touch sekarang ditangkep lewat BUBBLE OVERLAY (FloatingOverlayService),
 * feed ke DragEngine.onTouchEvent(). Fullscreen mode dihapus —
 * bubble = satu-satunya jalur input yang reliable.
 */
class DragAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("Reszx", "DragAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
            DragEngine.onTouchEnd()
        }
    }

    override fun onInterrupt() {
        DragEngine.reset()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
