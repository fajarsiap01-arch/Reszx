package com.reszx.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.reszx.app.R
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Prefs
import com.reszx.app.shizuku.ShizukuBridge

/**
 * Fullscreen touch observer.
 * Overlay transparan penuh layar yang:
 *  - NGGAK blokir sentuhan ke game (FLAG_NOT_TOUCH_MODAL + return false)
 *  - NGGAK fokus (FLAG_NOT_FOCUSABLE)
 *  - NGAMATI touch event lewat OnTouchListener
 *  - Forward koordinat ke DragEngine → Shizuku input swipe
 *
 * Karena overlay ada di atas game, OnTouchListener dapet event duluan.
 * Return false = event diteruskan ke bawah = game tetap bisa dimainkan.
 */
class FullscreenTouchService : Service() {

    private lateinit var wm: WindowManager
    private var overlay: View? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(4, buildNotif())
        attachOverlay()
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel(
            "reszx_fs",
            getString(R.string.notif_channel),
            NotificationManager.IMPORTANCE_LOW
        )
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "reszx_fs")
            .setContentTitle("Reszx Fullscreen Touch")
            .setContentText("Observer fullscreen aktif")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    private fun attachOverlay() {
        if (overlay != null) return

        val v = object : View(this) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                // forward ke DragEngine — semua multi-touch aware
                if (DragEngine.enabled && ShizukuBridge.hasPermission()) {
                    DragEngine.onTouchEvent(event)
                }
                // return false = event diteruskan ke game di bawah
                return false
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            // NOT_FOCUSABLE: nggak ngambil fokus keyboard
            // NOT_TOUCH_MODAL: touch di luar overlay diteruskan ke bawah
            // WATCH_OUTSIDE_TOUCH: dapet event di luar overlay
            // LAYOUT_IN_SCREEN: koordinat absolut layar
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
            // transparan penuh
            alpha = 0.01f
        }

        wm.addView(v, params)
        overlay = v
    }

    private fun detachOverlay() {
        overlay?.let { runCatching { wm.removeView(it) } }
        overlay = null
    }

    override fun onDestroy() {
        detachOverlay()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
