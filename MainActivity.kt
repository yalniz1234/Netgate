package com.example.netgate

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Bundle
import android.text.InputType
import android.view.WindowManager
import android.widget.*

class MainActivity : Activity() {
    private lateinit var checked: MutableSet<String>

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        askPin { build() }
    }

    private fun askPin(ok: () -> Unit) {
        val et = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        val first = !Prefs.hasPin(this)
        AlertDialog.Builder(this)
            .setTitle(if (first) "اختر رمز PIN" else "أدخل الرمز")
            .setView(et).setCancelable(false)
            .setPositiveButton("موافق") { _, _ ->
                val v = et.text.toString()
                if (first && v.length >= 4) { Prefs.setPin(this, v); ok() }
                else if (!first && Prefs.checkPin(this, v)) ok()
                else finish()
            }.show()
    }

    private fun build() {
        checked = Prefs.allowed(this).toMutableSet()
        val pm = packageManager
        val apps = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(pm).toString() }
            .filter { it.first != packageName }.sortedBy { it.second.lowercase() }

        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 48, 24, 24) }
        val toggle = Button(this)
        fun refresh() { toggle.text = if (Prefs.running(this)) "إيقاف الحظر" else "تشغيل الحظر" }
        refresh()
        toggle.setOnClickListener {
            if (Prefs.running(this)) {
                startService(Intent(this, GateVpnService::class.java).setAction(GateVpnService.ACTION_STOP))
                toggle.postDelayed({ refresh() }, 300)
            } else {
                val i = VpnService.prepare(this)
                if (i != null) startActivityForResult(i, 1) else launch()
                toggle.postDelayed({ refresh() }, 500)
            }
        }
        val hint = TextView(this).apply { text = "✔ = يُسمح له بالإنترنت. الباقي محظور." }
        val list = ListView(this).apply {
            choiceMode = ListView.CHOICE_MODE_MULTIPLE
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_multiple_choice, apps.map { it.second })
            apps.forEachIndexed { i, a -> setItemChecked(i, a.first in checked) }
            setOnItemClickListener { _, _, pos, _ ->
                val pkg = apps[pos].first
                if (isItemChecked(pos)) checked.add(pkg) else checked.remove(pkg)
                Prefs.setAllowed(this@MainActivity, checked)
                if (Prefs.running(this@MainActivity)) launch() // تطبيق التغيير فورًا
            }
        }
        root.addView(toggle); root.addView(hint); root.addView(list)
        setContentView(root)
    }

    private fun launch() = startService(Intent(this, GateVpnService::class.java))

    override fun onActivityResult(r: Int, c: Int, d: Intent?) { if (r == 1 && c == RESULT_OK) launch() }
}
