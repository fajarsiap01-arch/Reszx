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

    /** Jalankan shell command, return Pair(success, output/error) */
    fun shell(cmd: String): Pair<Boolean, String> {
        if (!hasPermission()) return false to "Shizuku belum aktif"
        return runCatching {
            val p = Shizuku::class.java.getDeclaredMethod(
                "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
            ).apply { isAccessible = true }.invoke(null, arrayOf("sh", "-c", cmd), null, null) as rikka.shizuku.ShizukuRemoteProcess
            val out = p.inputStream.bufferedReader().readText().trim()
            val err = p.errorStream.bufferedReader().readText().trim()
            p.waitFor()
            val code = p.exitValue()
            if (code == 0) true to out else false to (err.ifBlank { "exit $code" })
        }.getOrElse { false to (it.message ?: "unknown") }
    }

    /** Jalankan multi-command, stop kalau ada yang gagal */
    fun shellMulti(cmds: List<String>): Pair<Boolean, String> {
        val sb = StringBuilder()
        for (c in cmds) {
            val (ok, out) = shell(c)
            sb.appendLine(if (ok) "✓ $c" else "✗ $c → $out")
            if (!ok) return false to sb.toString().trim()
        }
        return true to sb.toString().trim()
    }

    /** Launch app via monkey, return sukses/gagal */
    fun launchApp(pkg: String): Pair<Boolean, String> =
        shell("monkey -p $pkg -c android.intent.category.LAUNCHER 1")

    /** Force-stop app */
    fun forceStop(pkg: String): Pair<Boolean, String> =
        shell("am force-stop $pkg")

    /** Swipe fallback via input swipe */
    fun inputSwipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long): Boolean =
        shell("input swipe ${x1.toInt()} ${y1.toInt()} ${x2.toInt()} ${y2.toInt()} ${durationMs.toInt()}").first
}