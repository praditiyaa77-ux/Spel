package com.mlcd.tracker

import android.content.Context
import android.graphics.*
import android.view.View
import android.graphics.drawable.GradientDrawable

data class Spell(val name: String, val base: Int)

object Spells {
    // Cooldown dasar (detik). Ubah di sini kalau patch berubah.
    val all = listOf(
        Spell("Flicker", 120), Spell("Retribution", 35), Spell("Purify", 90),
        Spell("Sprint", 100), Spell("Petrify", 75), Spell("Aegis", 75),
        Spell("Vengeance", 75), Spell("Inspire", 75), Spell("Execute", 90),
        Spell("Revitalize", 75), Spell("Arrival", 75), Spell("Flameshot", 50)
    )
    // Talent = pengurangan cooldown dalam persen
    fun cd(s: Spell, cdr: Int) = Math.round(s.base * (100 - cdr) / 100f)
}

val BG = Color.parseColor("#0B0B0F")
val CARD = Color.parseColor("#1C1C21")
val BLUE = Color.parseColor("#0A84FF")
val GRN = Color.parseColor("#30D158")
val AMB = Color.parseColor("#FF9F0A")
val SUB = Color.parseColor("#8E8E93")

fun Context.dp(x: Int) = (x * resources.displayMetrics.density).toInt()
fun shape(c: Int, r: Float) = GradientDrawable().apply { setColor(c); cornerRadius = r }

// Ikon dari res/drawable-nodpi/<nama>.png; kalau tidak ada, pakai gambar bawaan.
class Icon(ctx: Context, private var idx: Int) : View(ctx) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { isFilterBitmap = true }
    private var bmp: Bitmap? = null
    private val cols = listOf("#2F80ED", "#E67E22", "#1ABC9C", "#27AE60", "#7F8C8D", "#3F51B5",
        "#C0392B", "#F1C40F", "#E74C3C", "#2ECC71", "#8E44AD", "#FF6B2C").map { Color.parseColor(it) }

    init { set(idx) }

    fun set(i: Int) {
        idx = i
        val id = resources.getIdentifier(Spells.all[i].name.lowercase(), "drawable", context.packageName)
        bmp = if (id != 0) BitmapFactory.decodeResource(resources, id) else null
        invalidate()
    }

    private fun Canvas.pl(u: Float, close: Boolean, vararg v: Float) {
        val path = Path().apply {
            moveTo(v[0] * u, v[1] * u)
            for (k in 2 until v.size step 2) lineTo(v[k] * u, v[k + 1] * u)
            if (close) close()
        }
        drawPath(path, p)
    }

    override fun onDraw(c: Canvas) {
        val s = width.toFloat(); val u = s / 24f
        bmp?.let { c.drawBitmap(it, null, RectF(0f, 0f, s, s), p); return }
        p.style = Paint.Style.FILL; p.color = cols[idx]
        c.drawCircle(s / 2, s / 2, s / 2, p)
        p.color = Color.WHITE; p.style = Paint.Style.STROKE
        p.strokeWidth = 1.8f * u; p.strokeCap = Paint.Cap.ROUND; p.strokeJoin = Paint.Join.ROUND
        when (idx) {
            0 -> { p.style = Paint.Style.FILL; c.pl(u, true, 13f, 5f, 8f, 13f, 12f, 13f, 11f, 19f, 16f, 11f, 12f, 11f) }
            1 -> { c.pl(u, false, 8f, 6f, 11f, 18f); c.pl(u, false, 12f, 6f, 15f, 18f); c.pl(u, false, 16f, 6f, 19f, 18f) }
            2 -> { c.pl(u, false, 8.4f, 11f, 12f, 5f, 15.6f, 11f); c.drawCircle(12 * u, 13.5f * u, 4.5f * u, p) }
            3 -> { c.pl(u, false, 7f, 7f, 12f, 12f, 7f, 17f); c.pl(u, false, 13f, 7f, 18f, 12f, 13f, 17f) }
            4 -> c.pl(u, true, 12f, 5f, 18f, 8.5f, 18f, 15.5f, 12f, 19f, 6f, 15.5f, 6f, 8.5f)
            5 -> c.pl(u, true, 12f, 5f, 18f, 7.5f, 17f, 14f, 12f, 19f, 7f, 14f, 6f, 7.5f)
            6 -> { c.pl(u, false, 7f, 7f, 17f, 17f); c.pl(u, false, 17f, 7f, 7f, 17f) }
            7 -> { c.pl(u, false, 7f, 12f, 12f, 7f, 17f, 12f); c.pl(u, false, 7f, 18f, 12f, 13f, 17f, 18f) }
            8 -> { c.drawCircle(12 * u, 12 * u, 5f * u, p); c.pl(u, false, 12f, 4f, 12f, 8f); c.pl(u, false, 12f, 16f, 12f, 20f)
                   c.pl(u, false, 4f, 12f, 8f, 12f); c.pl(u, false, 16f, 12f, 20f, 12f) }
            9 -> { c.pl(u, false, 12f, 6f, 12f, 18f); c.pl(u, false, 6f, 12f, 18f, 12f) }
            10 -> { c.drawCircle(12 * u, 12 * u, 6f * u, p); c.pl(u, false, 12f, 8f, 12f, 15f); c.pl(u, false, 9f, 12f, 12f, 15f, 15f, 12f) }
            11 -> { c.pl(u, false, 5f, 19f, 11f, 13f); p.style = Paint.Style.FILL; c.drawCircle(14.5f * u, 9.5f * u, 4f * u, p) }
        }
    }
}
