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
        if (!com.reszx.app.shizuku.ShizukuBridge.hasPermission()) { stopSelf(); return }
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
        val size = (100 * resources.displayMetrics.density).toInt()
        val density = resources.displayMetrics.density
        val cv = object : View(this) {
            private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            override fun onDraw(canvas: Canvas) {
                super.onDraw(canvas)
                val ctx = this@CrosshairService
                val cx = width / 2f; val cy = height / 2f
                val scale = density * Prefs.getCrosshairSize(ctx) / 50f
                paint.color = Prefs.getCrosshairColor(ctx)
                paint.alpha = (Prefs.getCrosshairOpacity(ctx) * 255 / 100).coerceIn(0, 255)
                paint.strokeWidth = 2.5f * scale
                paint.style = Paint.Style.STROKE
                fun cross() {
                    canvas.drawLine(cx-20*scale,cy,cx-5*scale,cy,paint)
                    canvas.drawLine(cx+5*scale,cy,cx+20*scale,cy,paint)
                    canvas.drawLine(cx,cy-20*scale,cx,cy-5*scale,paint)
                    canvas.drawLine(cx,cy+5*scale,cx,cy+20*scale,paint)
                }
                when (Prefs.getCrosshairStyle(ctx)) {
                    0 -> cross()
                    1 -> { canvas.drawCircle(cx,cy,12*scale,paint); cross() }
                    2 -> { paint.style = Paint.Style.FILL; canvas.drawCircle(cx,cy,3*scale,paint) }
                    3 -> {
                        for (sx in listOf(-1f,1f)) for (sy in listOf(-1f,1f)) {
                            canvas.drawLine(cx+sx*17*scale,cy+sy*17*scale,cx+sx*8*scale,cy+sy*17*scale,paint)
                            canvas.drawLine(cx+sx*17*scale,cy+sy*17*scale,cx+sx*17*scale,cy+sy*8*scale,paint)
                        }
                    }
                    else -> { canvas.drawCircle(cx,cy,15*scale,paint); paint.style=Paint.Style.FILL; canvas.drawCircle(cx,cy,2*scale,paint) }
                }
                if (!com.reszx.app.shizuku.ShizukuBridge.hasPermission()) { stopSelf(); return }
                postInvalidateDelayed(200)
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

        if (!android.provider.Settings.canDrawOverlays(this)) { stopSelf(); return }
        try { wm.addView(cv, params); view = cv } catch (_: Exception) { stopSelf() }
    }

    override fun onDestroy() {
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}