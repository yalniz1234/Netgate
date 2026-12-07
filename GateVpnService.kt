package com.example.netgate

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream

class GateVpnService : VpnService() {
    private var tun: ParcelFileDescriptor? = null
    private var reader: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopGate(); stopSelf(); return START_NOT_STICKY
        }
        startGate()
        return START_STICKY // يعيد النظام تشغيله إذا أُغلق
    }

    private fun startGate() {
        stopGate()
        val allowed = Prefs.allowed(this)
        val b = Builder()
            .setSession("NetGate")
            .addAddress("10.255.255.2", 32)
            .addAddress("fd00::2", 128)
            .addRoute("0.0.0.0", 0)   // كل الشبكة تدخل النفق...
            .addRoute("::", 0)
            .setBlocking(true)
        // ...ما عدا التطبيقات المسموحة: تتجاوز النفق وتتصل طبيعيًا
        allowed.forEach { runCatching { b.addDisallowedApplication(it) } }
        tun = b.establish()
        // نقرأ الحزم ونرميها = حظر كامل لباقي التطبيقات
        tun?.let { fd ->
            reader = Thread {
                val input = FileInputStream(fd.fileDescriptor)
                val buf = ByteArray(32767)
                try { while (!Thread.interrupted() && input.read(buf) >= 0) { /* drop */ } }
                catch (_: Exception) {}
            }.also { it.start() }
        }
        Prefs.setRunning(this, true)
    }

    private fun stopGate() {
        reader?.interrupt(); reader = null
        tun?.close(); tun = null
        Prefs.setRunning(this, false)
    }

    override fun onRevoke() { stopGate(); super.onRevoke() }
    override fun onDestroy() { stopGate(); super.onDestroy() }

    companion object { const val ACTION_STOP = "stop" }
}
