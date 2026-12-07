package com.example.netgate

import android.content.Context
import java.security.MessageDigest

object Prefs {
    private fun p(c: Context) = c.getSharedPreferences("gate", Context.MODE_PRIVATE)
    fun allowed(c: Context): Set<String> = p(c).getStringSet("allowed", emptySet()) ?: emptySet()
    fun setAllowed(c: Context, s: Set<String>) = p(c).edit().putStringSet("allowed", s).apply()
    fun setRunning(c: Context, r: Boolean) = p(c).edit().putBoolean("running", r).apply()
    fun running(c: Context) = p(c).getBoolean("running", false)
    private fun hash(s: String) = MessageDigest.getInstance("SHA-256")
        .digest(("netgate$s").toByteArray()).joinToString("") { "%02x".format(it) }
    fun hasPin(c: Context) = p(c).contains("pin")
    fun setPin(c: Context, pin: String) = p(c).edit().putString("pin", hash(pin)).apply()
    fun checkPin(c: Context, pin: String) = p(c).getString("pin", null) == hash(pin)
}
