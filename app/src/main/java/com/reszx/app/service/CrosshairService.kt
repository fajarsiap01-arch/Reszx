package com.reszx.app.service

import android.app.*
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.reszx.app.R
import com.reszx.app.core.Prefs

class CrosshairService : Service() {
    private lateinit var wm: WindowManager
    private var view: View? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(2, buildNotif())
        attachCrosshair()
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel("reszx_cross", getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "reszx_cross")
            .setContentTitle("Reszx Crosshair")
            .setContentText("Crosshair aktif")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
    }

    private fun attachCrosshair() {
        if (view != null) return
        val size = (80 * resources.displayMetrics.density).toInt()
        val color = Prefs.getCrosshairColor(this)
        val density = resources.displayMetrics.density

        val cv = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                strokeWidth = 3f * density
                style = Paint.Style.STROKE
            }
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                paint.style = Paint.Style.STROKE
                val cx = width / 2f; val cy = height / 2f
                val r = 10f * density
                canvas.drawCircle(cx, cy, r, paint)
                // 4 garis cross
                canvas.drawLine(cx - 22f * density, cy, cx - 4f * density, cy, paint)
                canvas.drawLine(cx + 4f * density, cy, cx + 22f * density, cy, paint)
                canvas.drawLine(cx, cy - 22f * density, cx, cy - 4f * density, paint)
                canvas.drawLine(cx, cy + 4f * density, cx, cy + 22f * density, paint)
                // center dot
                paint.style = Paint.Style.FILL
                canvas.drawCircle(cx, cy, 2f * density, paint)
            }
        }

        val params = WindowManager.LayoutParams(
            size, size,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        wm.addView(cv, params); view = cv
    }

    override fun onDestroy() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}