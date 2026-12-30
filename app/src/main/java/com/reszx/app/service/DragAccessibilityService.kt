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
        if (Build.VERSION.SDK_INT >= 34) {
            val info = serviceInfo
            info.setMotionEventSources(android.view.InputDevice.SOURCE_TOUCHSCREEN)
            serviceInfo = info
        }
        DragEngine.mode = Prefs.getMode(this)
        DragEngine.enabled = Prefs.isEnabled(this)
        DragEngine.jitter = Prefs.isJitter(this)
        DragEngine.screenHeight = resources.displayMetrics.heightPixels
        com.reszx.app.core.MultiplierOverride.value = Prefs.getMultOverride(this)
        DragEngine.service = this
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_TOUCH_INTERACTION_END) {
            DragEngine.onTouchEnd()
        }
    }
    override fun onMotionEvent(event: MotionEvent) {
        if (Build.VERSION.SDK_INT < 34) return
        if (!com.reszx.app.shizuku.ShizukuBridge.hasPermission()) { DragEngine.reset(); return }
        if (!Prefs.isFullscreen(this)) return
        DragEngine.onTouchEvent(event)
    }
    override fun onInterrupt() { DragEngine.reset() }
    override fun onDestroy() { DragEngine.service = null; super.onDestroy() }
}