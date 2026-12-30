package com.reszx.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.reszx.app.R
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Foreground
import com.reszx.app.core.MultiplierOverride
import com.reszx.app.core.Prefs
import com.reszx.app.shizuku.ShizukuBridge

class FloatingOverlayService : Service() {

    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private val handler = Handler(Looper.getMainLooper())
    private var lastAutoEnabled = false

    private val tick = object : Runnable {
        override fun run() {
            val pkg = Foreground.currentPackage(this@FloatingOverlayService)
            DragEngine.mode = Prefs.resolveMode(this@FloatingOverlayService, pkg)
            DragEngine.jitter = Prefs.isJitter(this@FloatingOverlayService)
            DragEngine.screenHeight = resources.displayMetrics.heightPixels
            MultiplierOverride.value = Prefs.getMultOverride(this@FloatingOverlayService)

            if (Prefs.isAutoEnable(this@FloatingOverlayService)) {
                val games = Prefs.getGames(this@FloatingOverlayService)
                val inGame = pkg != null && games.contains(pkg)
                val canInject = ShizukuBridge.hasPermission()
                if (inGame && !lastAutoEnabled && canInject) {
                    DragEngine.enabled = true
                    lastAutoEnabled = true
                } else if (!inGame && lastAutoEnabled) {
                    DragEngine.enabled = Prefs.isEnabled(this@FloatingOverlayService)
                    lastAutoEnabled = false
                }
            }

            if (!ShizukuBridge.hasPermission() && DragEngine.enabled) {
                DragEngine.enabled = false
            }

            // Fullscreen touch = ON kalau fullscreen mode aktif
            val fullscreen = Prefs.isFullscreen(this@FloatingOverlayService)
            if (fullscreen) {
                // start fullscreen service kalau belum
                runCatching {
                    startForegroundService(Intent(this@FloatingOverlayService, FullscreenTouchService::class.java))
                }
            } else {
                runCatching {
                    stopService(Intent(this@FloatingOverlayService, FullscreenTouchService::class.java))
                }
            }

            // Bubble = cuma muncul kalau fullscreen OFF (biar nggak dobel)
            val wantBubble = Prefs.isBubbleVisible(this@FloatingOverlayService) && !fullscreen
            if (wantBubble && bubble == null) attachBubble()
            if (!wantBubble && bubble != null) detachBubble()

            handler.postDelayed(this, 1500)
        }
    }

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(1, buildNotif())

        DragEngine.enabled = Prefs.isEnabled(this) && ShizukuBridge.hasPermission()
        DragEngine.jitter = Prefs.isJitter(this)
        DragEngine.screenHeight = resources.displayMetrics.heightPixels
        MultiplierOverride.value = Prefs.getMultOverride(this)

        if (Prefs.isBubbleVisible(this) && !Prefs.isFullscreen(this)) attachBubble()
        handler.post(tick)
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel(
            "reszx",
            getString(R.string.notif_channel),
            NotificationManager.IMPORTANCE_LOW
        )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "reszx")
            .setContentTitle("Reszx aktif")
            .setContentText("Drag via Shizuku — sensi FF 0")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
    }

    fun attachBubble() {
        if (bubble != null) return
        val size = (Prefs.getBubbleSize(this) * resources.displayMetrics.density).toInt()
        val v = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Prefs.getBubbleColor(this@FloatingOverlayService))
                setStroke((3 * resources.displayMetrics.density).toInt(), 0xFFFFFFFF.toInt())
            }
        }
        val params = WindowManager.LayoutParams(
            size, size,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = Prefs.getBubbleX(this@FloatingOverlayService)
            y = Prefs.getBubbleY(this@FloatingOverlayService)
        }

        v.setOnTouchListener(object : View.OnTouchListener {
            var startX = 0f
            var startY = 0f
            var touchDownX = 0f
            var touchDownY = 0f

            override fun onTouch(view: View, e: MotionEvent): Boolean {
                when (e.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x.toFloat()
                        startY = params.y.toFloat()
                        touchDownX = e.rawX
                        touchDownY = e.rawY
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = (startX + (e.rawX - touchDownX)).toInt()
                        params.y = (startY + (e.rawY - touchDownY)).toInt()
                        wm.updateViewLayout(view, params)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        Prefs.setBubbleX(this@FloatingOverlayService, params.x)
                        Prefs.setBubbleY(this@FloatingOverlayService, params.y)
                    }
                }
                DragEngine.onTouchEvent(e)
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
