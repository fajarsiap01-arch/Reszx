package com.reszx.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import androidx.core.app.NotificationCompat
import com.reszx.app.R
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Foreground
import com.reszx.app.core.Prefs

class FloatingOverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val pkg = Foreground.currentPackage(this@FloatingOverlayService)
            DragEngine.mode = Prefs.resolveMode(this@FloatingOverlayService, pkg)
            DragEngine.jitter = Prefs.isJitter(this@FloatingOverlayService)
            handler.postDelayed(this, 1500)
        }
    }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(1, buildNotif())
        DragEngine.enabled = Prefs.isEnabled(this)
        DragEngine.jitter = Prefs.isJitter(this)
        if (Prefs.isBubbleVisible(this)) attachBubble()
        handler.post(tick)
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel("reszx", getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "reszx")
            .setContentTitle("Reszx aktif")
            .setContentText("Drag assist berjalan")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
    }

    fun attachBubble() {
        if (bubble != null) return
        val size = (72 * resources.displayMetrics.density).toInt()
        val v = ImageView(this).apply { setImageResource(R.drawable.ic_bubble) }
        val params = WindowManager.LayoutParams(
            size, size,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 60; y = 300
        }

        v.setOnTouchListener(object : View.OnTouchListener {
            var dx = 0f; var dy = 0f; var dragging = false
            override fun onTouch(view: View, e: MotionEvent): Boolean {
                when (e.action) {
                    MotionEvent.ACTION_DOWN -> {
                        dragging = true; dx = e.rawX - params.x; dy = e.rawY - params.y
                        DragEngine.onTouchStart(e.rawX, e.rawY)
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (dragging) {
                            params.x = (e.rawX - dx).toInt()
                            params.y = (e.rawY - dy).toInt()
                            wm.updateViewLayout(view, params)
                        }
                        DragEngine.onTouchMove(e.rawX, e.rawY)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        dragging = false
                        DragEngine.onTouchEnd()
                    }
                }
                return true
            }
        })

        wm.addView(v, params)
        bubble = v
    }

    fun detachBubble() {
        bubble?.let { runCatching { wm.removeView(it) } }
        bubble = null
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        detachBubble()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}