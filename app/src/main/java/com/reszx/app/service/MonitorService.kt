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
    private var frames = 0L
    private var lastTick = 0L

    private val tick = object : Runnable {
        override fun run() {
            val now = System.currentTimeMillis()
            if (lastTick == 0L) lastTick = now
            val fps = if (now > lastTick) (frames * 1000 / (now - lastTick)) else 0
            frames++
            val pkg = Foreground.currentPackage(this@MonitorService) ?: "?"
            val m = DragEngine.mode.label
            val shiz = if (ShizukuBridge.hasPermission()) "ON" else "OFF"
            val battery = getSystemService(BATTERY_SERVICE) as android.os.BatteryManager
            val level = battery.getIntProperty(android.os.BatteryManager.BATTERY_PROPERTY_CAPACITY)
            val batteryIntent = registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val temp = batteryIntent?.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
            val tempText = if (temp >= 0) "${temp / 10}°C" else "N/A"
            tv?.text = "CPU —  ·  GPU —  ·  BAT $level%  ·  $tempText  ·  FPS —"
            handler.postDelayed(this, 250)
        }
    }

    override fun onCreate() {
        super.onCreate()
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
            setBackgroundColor(0xDD171323.toInt())
            setPadding(12, 8, 12, 8)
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
        wm.addView(v, params); tv = v
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        tv?.let { runCatching { wm.removeView(it) } }
        tv = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}