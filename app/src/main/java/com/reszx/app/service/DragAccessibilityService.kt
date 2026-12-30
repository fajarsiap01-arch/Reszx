package com.reszx.app.service

import android.accessibilityservice.AccessibilityService
import android.view.MotionEvent
import android.view.accessibility.AccessibilityEvent
import com.reszx.app.core.DragEngine

class DragAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        DragEngine.service = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* no-op */ }

    override fun onInterrupt() { DragEngine.reset() }

    override fun onDestroy() {
        DragEngine.service = null
        super.onDestroy()
    }

    @Suppress("unused")
    fun forwardTouch(event: MotionEvent) {
        DragEngine.onTouchEvent(event)
    }
}
