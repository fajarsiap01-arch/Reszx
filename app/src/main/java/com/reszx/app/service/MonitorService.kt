package com.reszx.app.service

import android.app.*
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.reszx.app.R
import com.reszx.app.core.DragEngine
import com.reszx.app.core.Foreground
import com.reszx.app.shizuku.ShizukuBridge

class MonitorService : Service() {

    private lateinit var wm: WindowManager
    private var tv: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var previousTotal = 0L
    private var previousIdle = 0L

    private fun cpuUsage(): String {
        return try {
            val fields = java.io.File("/proc/stat").bufferedReader().use { it.readLine() }
                .trim().split(Regex("\\s+")).drop(1).take(8).map { it.toLong() }
            if (fields.size < 4) return "N/A"
            val total = fields.sum()
            val idle = fields[3] + (fields.getOrNull(4) ?: 0L)
            val dt = total - previousTotal
            val di = idle - previousIdle
            val ready = previousTotal != 0L && dt > 0 && di in 0..dt
            previousTotal = total
            previousIdle = idle
            if (ready) "${((dt - di) * 100 / dt)}%" else "N/A"
        } catch (_: Exception) { "N/A" }
    }

    private val tick = object : Runnable {
        override fun run() {
            if (!com.reszx.app.shizuku.ShizukuBridge.hasPermission()) { stopSelf(); return }
            val battery = getSystemService(BATTERY_SERVICE) as android.os.BatteryManager
            val level = battery.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
            val intent = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val temp = intent?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            val tempText = if (temp >= 0) "${temp / 10}°C" else "N/A"
            val batteryText = if (level in 0..100) "$level%" else "N/A"
            tv?.text = "CPU ${cpuUsage()}  ·  GPU N/A  ·  BAT $batteryText  ·  $tempText  ·  FPS N/A"
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate() {
        super.onCreate()
        if (!com.reszx.app.shizuku.ShizukuBridge.hasPermission()) { stopSelf(); return }
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(3, buildNotif())
        attach()
        handler.post(tick)
    }

    private fun buildNotif(): Notification {
        val ch = NotificationChannel("reszx_mon", getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        return NotificationCompat.Builder(this, "reszx_mon")
            .setContentTitle("Reszx Monitor")
            .setContentText("Monitor aktif")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true)
            .build()
    }

    private fun attach() {
        if (tv != null) return
        val v = TextView(this).apply {
            setTextColor(0xFFF1EAFE.toInt())
            textSize = 11f
            background = android.graphics.drawable.GradientDrawable().apply {
                setColor(0xED171323.toInt())
                cornerRadius = 12f * resources.displayMetrics.density
                setStroke((resources.displayMetrics.density).toInt().coerceAtLeast(1), 0xFF7056A3.toInt())
            }
            val d = resources.displayMetrics.density
            setPadding((10*d).toInt(), (5*d).toInt(), (10*d).toInt(), (5*d).toInt())
            text = "CPU —  ·  GPU —  ·  BAT —  ·  FPS —"
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24; y = 60
        }
        if (!android.provider.Settings.canDrawOverlays(this)) { stopSelf(); return }
        try { wm.addView(v, params); tv = v } catch (_: Exception) { stopSelf() }
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        tv?.let { runCatching { wm.removeView(it) } }
        tv = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}