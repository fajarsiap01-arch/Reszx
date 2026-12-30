package com.reszx.app.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.reszx.app.core.DragEngine

/**
 * v2.3: AccessibilityService cuma buat TANDA interaksi selesai (reset state).
 * Touch real ditangkep di FullscreenTouchService (overlay fullscreen) +
 * FloatingOverlayService (bubble).
 * onMotionEvent() dihapus — nggak reliable tanpa setMotionEventSources().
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
