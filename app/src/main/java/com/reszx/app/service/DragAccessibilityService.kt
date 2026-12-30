package com.reszx.app.service

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.util.Log
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs

/**
 * AccessibilityService v2.2 = cuma jembatan koordinat.
 * Semua eksekusi drag lewat Shizuku di DragEngine.
 * onMotionEvent() wajib dipanggil (API 34+).
 */
class DragAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("Reszx", "DragAccessibilityService connected, API=${Build.VERSION.SDK_INT}")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
            DragEngine.onTouchEnd()
        }
    }

    override fun onMotionEvent(event: MotionEvent?) {
        if (event == null) return
        if (Build.VERSION.SDK_INT < 34) return
        // v2.2: fullscreen selalu aktif selama enabled — nggak gantung Prefs.fullscreen
        if (!Prefs.isEnabled(this)) return
        DragEngine.onTouchEvent(event)
    }

    override fun onInterrupt() {
        DragEngine.reset()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
