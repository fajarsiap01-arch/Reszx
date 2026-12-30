package com.reszx.app.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuBridge {

    const val REQ_CODE = 4242

    fun isBinderAvailable(): Boolean = Shizuku.pingBinder()

    fun hasPermission(): Boolean =
        isBinderAvailable() && (Shizuku.isPreV11() || Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED)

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

    // Shizuku 13.1.5 hides newProcess from the public Kotlin API.
    // Preserve the existing shell execution path through the same method.
    private fun startProcess(args: Array<String>) {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
        )
        method.isAccessible = true
        method.invoke(null, args, null, null)
    }

    // Shizuku 13.1.5 marks newProcess private in its Kotlin API.
    // Keep the existing remote shell behavior via the library method.
    private fun newRemoteProcess(
        args: Array<String>, env: Array<String>?, dir: String?
    ): Any? {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java
        )
        method.isAccessible = true
        return method.invoke(null, args, env, dir)
    }

    fun launchApp(pkg: String) {
        if (!hasPermission()) return
        runCatching {
            startProcess(arrayOf("sh", "-c", "monkey -p $pkg -c android.intent.category.LAUNCHER 1"))
        }
    }

    fun shell(cmd: String) {
        if (!hasPermission()) return
        runCatching { startProcess(arrayOf("sh", "-c", cmd)) }
    }
}