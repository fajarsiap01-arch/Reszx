package com.reszx.app.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuBridge {

    const val REQ_CODE = 4242

    fun isBinderAvailable(): Boolean = Shizuku.pingBinder()

    fun hasPermission(): Boolean =
        isBinderAvailable() &&
        (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED)

    fun requestPermission(onResult: (Boolean) -> Unit) {
        if (!isBinderAvailable()) { onResult(false); return }
        if (hasPermission()) { onResult(true); return }
        Shizuku.addRequestPermissionResultListener(object : Shizuku.OnRequestPermissionResultListener {
            override fun onRequestPermissionResult(requestCode: Int, grantResult: Int) {
                if (requestCode == REQ_CODE) {
                    Shizuku.removeRequestPermissionResultListener(this)
                    onResult(grantResult == PackageManager.PERMISSION_GRANTED)
                }
            }
        })
        Shizuku.requestPermission(REQ_CODE)
    }

    private fun newProcess(args: Array<String>, env: Array<String>?, dir: String?): Any? {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
        )
        method.isAccessible = true
        return method.invoke(null, args, env, dir)
    }

    fun launchApp(pkg: String) {
        if (!hasPermission()) return
        runCatching {
            newProcess(
                arrayOf("sh", "-c", "monkey -p $pkg -c android.intent.category.LAUNCHER 1"),
                null, null
            )
        }
    }

    fun shell(cmd: String) {
        if (!hasPermission()) return
        runCatching { newProcess(arrayOf("sh", "-c", cmd), null, null) }
    }

    /**
     * Fallback gesture injection: pakai `input swipe` via Shizuku
     * kalau AccessibilityService tidak aktif.
     */
    fun inputSwipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long) {
        if (!hasPermission()) return
        val cmd = "input swipe ${x1.toInt()} ${y1.toInt()} ${x2.toInt()} ${y2.toInt()} ${durationMs.toInt()}"
        shell(cmd)
    }
}
