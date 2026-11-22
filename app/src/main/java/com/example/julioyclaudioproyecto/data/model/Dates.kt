package com.example.julioyclaudioproyecto.data.model

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Dates {
    private const val DAY = 86_400_000L
    private val locale: Locale = Locale.forLanguageTag("es-CL")

    fun format(ms: Long): String = SimpleDateFormat("dd/MM/yyyy", locale).format(Date(ms))

    fun formatDateTime(ms: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm", locale).format(Date(ms))

    fun parse(text: String): Long? {
        if (text.isBlank()) return null
        return try {
            val f = SimpleDateFormat("dd/MM/yyyy", locale)
            f.isLenient = false
            f.parse(text.trim())?.time
        } catch (e: ParseException) {
            null
        }
    }

    fun relative(ms: Long, now: Long = System.currentTimeMillis()): String {
        val d = Math.floorDiv(ms - now, DAY)
        return when {
            d < -1 -> "hace ${-d} días"
            d == -1L -> "ayer"
            d == 0L -> "hoy"
            d == 1L -> "mañana"
            else -> "en $d días"
        }
    }
}
