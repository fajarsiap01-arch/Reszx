package com.reszx.app.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

object ShizukuBridge {

    const val REQ_CODE = 4242

    private val swipeExecutor = Executors.newSingleThreadExecutor()
    private val swipeBusy = AtomicBoolean(false)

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

    /**
     * Jalankan shell via reflection ke Shizuku.newProcess().
     * API 13.1.5: newProcess private — reflection workaround.
     * Kalau Shizuku update ke v14, method ini akan hilang → ganti ke rish.
     */
    private fun execShell(cmd: String): Pair<Boolean, String> {
        if (!hasPermission()) return false to "Shizuku belum aktif"
        return runCatching {
            val clazz = Class.forName("rikka.shizuku.Shizuku")
            val method = clazz.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val proc = method.invoke(
                null,
                arrayOf("sh", "-c", cmd),
                null,
                null
            ) as rikka.shizuku.ShizukuRemoteProcess

            val out = proc.inputStream.bufferedReader().readText().trim()
            val err = proc.errorStream.bufferedReader().readText().trim()
            proc.waitFor()
            val code = proc.exitValue()
            if (code == 0) true to out else false to (err.ifBlank { "exit $code" })
        }.getOrElse { false to (it.message ?: "reflection failed") }
    }

    fun shell(cmd: String): Pair<Boolean, String> = execShell(cmd)

    fun shellMulti(cmds: List<String>): Pair<Boolean, String> {
        val sb = StringBuilder()
        for (c in cmds) {
            val (ok, out) = shell(c)
            sb.appendLine(if (ok) "✓ $c" else "✗ $c → $out")
            if (!ok) return false to sb.toString().trim()
        }
        return true to sb.toString().trim()
    }

    fun launchApp(pkg: String): Pair<Boolean, String> =
        shell("monkey -p $pkg -c android.intent.category.LAUNCHER 1")

    fun forceStop(pkg: String): Pair<Boolean, String> =
        shell("am force-stop $pkg")

    fun inputSwipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long): Boolean {
        if (!hasPermission()) return false
        if (swipeBusy.get()) return false
        swipeBusy.set(true)
        swipeExecutor.execute {
            try {
                val cmd = "input swipe ${x1.toInt()} ${y1.toInt()} ${x2.toInt()} ${y2.toInt()} ${durationMs.toInt()}"
                execShell(cmd)
            } finally {
                swipeBusy.set(false)
            }
        }
        return true
    }

    fun inputSwipeMulti(
        segments: List<Pair<Float, Float>>,
        durationPerSegmentMs: Long
    ): Boolean {
        if (!hasPermission()) return false
        if (segments.size < 2) return false
        if (swipeBusy.get()) return false
        swipeBusy.set(true)
        swipeExecutor.execute {
            try {
                val cmds = StringBuilder()
                for (i in 0 until segments.size - 1) {
                    val (x1, y1) = segments[i]
                    val (x2, y2) = segments[i + 1]
                    if (i > 0) cmds.append(" ; ")
                    cmds.append(
                        "input swipe ${x1.toInt()} ${y1.toInt()} ${x2.toInt()} ${y2.toInt()} ${durationPerSegmentMs.toInt()}"
                    )
                }
                execShell(cmds.toString())
            } finally {
                swipeBusy.set(false)
            }
        }
        return true
    }

    fun checkInputAvailable(): Boolean {
        val (ok, out) = shell("which input")
        return ok && out.isNotBlank()
    }
}
