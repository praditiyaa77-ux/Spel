package com.mlcd.tracker

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = BG
        window.navigationBarColor = BG
    }

    override fun onResume() { super.onResume(); render() }

    private fun tv(t: String, sz: Float, c: Int, bold: Boolean = false) = TextView(this).apply {
        text = t; textSize = sz; setTextColor(c)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun render() {
        val prefs = getSharedPreferences("s", 0)
        val cdr = prefs.getInt("cdr", 0)
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(56), dp(20), dp(32))
        }
        col.addView(tv("Spell CD", 34f, Color.WHITE, true))
        col.addView(tv("Cooldown battle spell musuh", 15f, SUB).apply { setPadding(0, dp(4), 0, dp(24)) })

        val ok = Settings.canDrawOverlays(this)
        col.addView(tv(if (ok) "Mulai Overlay" else "Izinkan Overlay", 17f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            background = shape(BLUE, dp(14).toFloat())
            setPadding(0, dp(16), 0, dp(16))
            setOnClickListener {
                if (!ok) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else {
                    if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
                    startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                    moveTaskToBack(true)
                }
            }
        })

        col.addView(tv("Talent (pengurangan CD spell)", 13f, SUB).apply { setPadding(dp(4), dp(28), 0, dp(8)) })
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (v in listOf(0, 5, 10, 15, 20)) {
            val sel = v == cdr
            chips.addView(tv(if (v == 0) "Off" else "$v%", 15f, if (sel) Color.WHITE else SUB, true).apply {
                gravity = Gravity.CENTER
                background = shape(if (sel) BLUE else CARD, dp(12).toFloat())
                setPadding(0, dp(12), 0, dp(12))
                setOnClickListener { prefs.edit().putInt("cdr", v).apply(); render() }
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    .apply { setMargins(dp(3), 0, dp(3), 0) }
            })
        }
        col.addView(chips)

        col.addView(tv("Daftar spell", 13f, SUB).apply { setPadding(dp(4), dp(28), 0, dp(8)) })
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(CARD, dp(16).toFloat())
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        fun row(a: String, b: String, c: String, color: Int, bold: Boolean, idx: Int = -1) {
            val r = LinearLayout(this).apply { setPadding(0, dp(8), 0, dp(8)); gravity = Gravity.CENTER_VERTICAL }
            val lp0 = LinearLayout.LayoutParams(dp(30), dp(30)).apply { rightMargin = dp(12) }
            r.addView(if (idx >= 0) Icon(this@MainActivity, idx) else android.view.View(this@MainActivity), lp0)
            r.addView(tv(a, 16f, color, bold).apply { layoutParams = LinearLayout.LayoutParams(0, -2, 1f) })
            r.addView(tv(b, 16f, SUB, bold).apply { layoutParams = LinearLayout.LayoutParams(dp(70), -2); gravity = Gravity.END })
            r.addView(tv(c, 16f, if (bold) SUB else GRN, bold).apply { layoutParams = LinearLayout.LayoutParams(dp(70), -2); gravity = Gravity.END })
            card.addView(r)
        }
        row("Spell", "Standar", "Talent", SUB, false)
        for ((n, s) in Spells.all.withIndex()) row(s.name, "${s.base}s", "${Spells.cd(s, cdr)}s", Color.WHITE, false, n)
        col.addView(card)
        col.addView(tv("Angka CD ada di Spells.kt, gampang diubah kalau patch berubah.", 12f, SUB).apply { setPadding(dp(4), dp(16), 0, 0) })

        setContentView(ScrollView(this).apply { setBackgroundColor(BG); addView(col) })
    }
}
