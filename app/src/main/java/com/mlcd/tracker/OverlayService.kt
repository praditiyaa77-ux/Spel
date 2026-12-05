package com.mlcd.tracker

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.*
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout
    private val h = Handler(Looper.getMainLooper())
    private val sel = IntArray(5)
    private val end = LongArray(5)
    private val timers = arrayOfNulls<TextView>(5)

    private val tick = object : Runnable {
        override fun run() {
            val now = SystemClock.elapsedRealtime()
            for (i in 0..4) {
                val r = ((end[i] - now + 999) / 1000).toInt()
                val t = timers[i] ?: continue
                if (r > 0) { t.text = "%d:%02d".format(r / 60, r % 60); t.setTextColor(AMB) }
                else { t.text = "SIAP"; t.setTextColor(GRN) }
            }
            h.postDelayed(this, 250)
        }
    }

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        if (!::root.isInitialized) { startFg(); build(); h.post(tick) }
        return START_STICKY
    }

    private fun startFg() {
        val ch = NotificationChannel("ov", "Overlay", NotificationManager.IMPORTANCE_MIN)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        val n = Notification.Builder(this, "ov").setContentTitle("Spell CD aktif")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
    }

    private fun cdr() = getSharedPreferences("s", 0).getInt("cdr", 0)

    private fun label(t: String, sz: Float, c: Int) = TextView(this).apply {
        text = t; textSize = sz; setTextColor(c); gravity = Gravity.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    private fun build() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val lp = WindowManager.LayoutParams(
            -2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START; x = dp(8); y = dp(160) }

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = shape(Color.parseColor("#E61C1C21"), dp(18).toFloat())
            setPadding(dp(10), dp(10), dp(10), dp(6))
            visibility = View.GONE
        }
        for (i in 0..4) {
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, 0, 0, dp(6)) }
            val icon = Icon(this, 0)
            val name = label(Spells.all[0].name, 13f, Color.WHITE).apply { gravity = Gravity.START or Gravity.CENTER_VERTICAL }
            val pick = View.OnClickListener { v ->
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                sel[i] = (sel[i] + 1) % Spells.all.size
                end[i] = 0; icon.set(sel[i]); name.text = Spells.all[sel[i]].name
            }
            icon.setOnClickListener(pick); name.setOnClickListener(pick)
            val tm = label("SIAP", 16f, GRN).apply {
                setOnClickListener {
                    performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    end[i] = SystemClock.elapsedRealtime() + Spells.cd(Spells.all[sel[i]], cdr()) * 1000L
                }
                setOnLongClickListener { end[i] = 0; true }
            }
            timers[i] = tm
            row.addView(icon, LinearLayout.LayoutParams(dp(38), dp(38)))
            row.addView(name, LinearLayout.LayoutParams(dp(78), -2).apply { leftMargin = dp(8) })
            row.addView(tm, LinearLayout.LayoutParams(dp(60), -2))
            panel.addView(row)
        }
        panel.addView(label("Tutup", 13f, SUB).apply {
            setPadding(0, dp(6), 0, dp(6)); setOnClickListener { stopSelf() }
        })

        val bubble = label("CD", 15f, Color.WHITE).apply {
            background = shape(BLUE, dp(26).toFloat())
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52)).apply { bottomMargin = dp(8) }
        }
        var sx = 0; var sy = 0; var tx = 0f; var ty = 0f; var moved = false
        bubble.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = lp.x; sy = lp.y; tx = e.rawX; ty = e.rawY; moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - tx).toInt(); val dy = (e.rawY - ty).toInt()
                    if (abs(dx) + abs(dy) > dp(6)) moved = true
                    if (moved) { lp.x = sx + dx; lp.y = sy + dy; wm.updateViewLayout(root, lp) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        if (panel.visibility == View.VISIBLE) panel.animate().alpha(0f).setDuration(150).withEndAction {
                            panel.visibility = View.GONE; lp.width = -2; wm.updateViewLayout(root, lp)
                        }.start()
                        else {
                            lp.width = dp(206); wm.updateViewLayout(root, lp)
                            panel.alpha = 0f; panel.visibility = View.VISIBLE; panel.animate().alpha(1f).setDuration(180).start()
                        }
                    }
                    true
                }
                else -> false
            }
        }
        root.addView(bubble); root.addView(panel)
        wm.addView(root, lp)
    }

    private fun dp(x: Int) = (x * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        h.removeCallbacks(tick)
        if (::root.isInitialized) wm.removeView(root)
        super.onDestroy()
    }
}
