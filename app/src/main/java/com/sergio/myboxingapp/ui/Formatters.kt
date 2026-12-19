package com.sergio.myboxingapp.ui

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/** La UI está en español aunque el móvil esté en otro idioma. */
private val SPANISH: Locale = Locale.forLanguageTag("es-ES")
private val MONTH_FORMAT = DateTimeFormatter.ofPattern("LLLL yyyy", SPANISH)
private val DAY_FORMAT = DateTimeFormatter.ofPattern("EEE d MMM yyyy", SPANISH)
private val TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm", SPANISH)

/** "Diciembre 2026" */
fun monthTitle(month: YearMonth): String = month.format(MONTH_FORMAT).replaceFirstChar { it.titlecase(SPANISH) }

/** "Vie 18 dic 2026" */
fun dayLabel(date: LocalDate): String = date.format(DAY_FORMAT).replaceFirstChar { it.titlecase(SPANISH) }

/** 10:00, siempre en formato de 24 horas. */
fun formatTime(time: LocalTime): String = time.format(TIME_FORMAT)

/** 125 -> "02:05" */
fun formatSeconds(totalSeconds: Int): String =
    "${(totalSeconds / 60).toString().padStart(2, '0')}:${(totalSeconds % 60).toString().padStart(2, '0')}"
