package com.muka.hub.util

import com.muka.hub.model.Country
import kotlin.time.Clock

private const val MILLIS_PER_MINUTE = 60_000L
private const val MILLIS_PER_HOUR = 3_600_000L
private const val MILLIS_PER_DAY = 86_400_000L
private val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")

/** Data de calendário em Kotlin puro (sem java.time). */
data class SimpleDate(val year: Int, val month: Int, val day: Int) {
    /** "22 Dec 2026": sem ambiguidade entre os formatos do Brasil e da China. */
    fun display(): String = "$day ${MONTHS[month - 1]} $year"

    /** "22/12/2026", usado no formulário. */
    fun toInputText(): String = "${day.twoDigits()}/${month.twoDigits()}/$year"

    companion object {
        fun parse(input: String): SimpleDate? {
            val parts = input.trim().split("/").map { it.toIntOrNull() ?: return null }
            if (parts.size != 3) return null
            val (day, month, year) = parts
            if (year !in 2000..2100 || month !in 1..12 || day !in 1..daysInMonth(year, month)) return null
            return SimpleDate(year, month, day)
        }
    }
}

fun daysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

private fun Long.localTo(country: Country): Long = this + country.utcOffsetHours * MILLIS_PER_HOUR

fun Long.toDate(country: Country): SimpleDate = dateFromEpochDay(localTo(country).floorDiv(MILLIS_PER_DAY))

/** "09:42" no fuso do país. */
fun Long.toTime(country: Country): String {
    val minutes = localTo(country).mod(MILLIS_PER_DAY) / MILLIS_PER_MINUTE
    return "${(minutes / 60).toInt().twoDigits()}:${(minutes % 60).toInt().twoDigits()}"
}

/** Conversão de dias desde 1970-01-01 para data civil (algoritmo de Howard Hinnant). */
internal fun dateFromEpochDay(epochDay: Long): SimpleDate {
    val z = epochDay + 719_468
    val era = z.floorDiv(146_097L)
    val dayOfEra = z.mod(146_097L)
    val yearOfEra = (dayOfEra - dayOfEra / 1_460 + dayOfEra / 36_524 - dayOfEra / 146_096) / 365
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val shiftedMonth = (5 * dayOfYear + 2) / 153
    val day = (dayOfYear - (153 * shiftedMonth + 2) / 5 + 1).toInt()
    val month = (if (shiftedMonth < 10) shiftedMonth + 3 else shiftedMonth - 9).toInt()
    val year = (yearOfEra + era * 400 + if (month <= 2) 1 else 0).toInt()
    return SimpleDate(year, month, day)
}

private fun Int.twoDigits(): String = toString().padStart(2, '0')
