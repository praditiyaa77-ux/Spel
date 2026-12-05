package com.mlcd.tracker

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable

data class Spell(val name: String, val base: Int)

object Spells {
    // Cooldown dasar (detik). Ubah di sini kalau patch berubah.
    val all = listOf(
        Spell("Flicker", 120), Spell("Retribution", 35), Spell("Purify", 35),
        Spell("Sprint", 100), Spell("Petrify", 90), Spell("Aegis", 60),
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
