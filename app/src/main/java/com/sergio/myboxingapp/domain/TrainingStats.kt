package com.sergio.myboxingapp.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

// Funciones puras de estadísticas: reciben sesiones y una fecha, devuelven datos para pintar.

data class TrainingSummary(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val completedSessions: Int = 0,
    val totalPunches: Int = 0,
) {
    /** El fuego 🔥 aparece a partir de 3 días seguidos. */
    val isOnFire: Boolean get() = currentStreak >= 3
}

/** Un día de la gráfica de barras. */
data class DayBar(val date: LocalDate, val punches: Int, val trained: Boolean)

/** Un día del calendario mensual. */
data class MonthDay(val date: LocalDate, val trained: Boolean, val isToday: Boolean)

/** El mes listo para pintar en rejilla: [leadingBlanks] huecos antes del día 1 (la semana empieza en lunes). */
data class MonthCalendar(val month: YearMonth, val leadingBlanks: Int, val days: List<MonthDay>)

/** Días con al menos una sesión completada. Solo esos cuentan para la racha. */
fun trainedDays(sessions: List<Session>): Set<LocalDate> =
    sessions.filter { it.completed }.mapTo(mutableSetOf()) { it.date }

/**
 * Días seguidos entrenando hasta hoy. Si hoy aún no ha entrenado, la racha sigue viva
 * contando desde ayer: no se pierde hasta que acaba el día.
 */
fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int {
    var day = if (today in days) today else today.minusDays(1)
    var streak = 0
    while (day in days) {
        streak++
        day = day.minusDays(1)
    }
    return streak
}

/** La racha más larga de toda la historia. */
fun bestStreak(days: Set<LocalDate>): Int {
    var best = 0
    var current = 0
    var previous: LocalDate? = null
    for (day in days.sorted()) {
        current = if (previous != null && day == previous.plusDays(1)) current + 1 else 1
        best = maxOf(best, current)
        previous = day
    }
    return best
}

fun summarize(sessions: List<Session>, today: LocalDate): TrainingSummary {
    val days = trainedDays(sessions)
    return TrainingSummary(
        currentStreak = currentStreak(days, today),
        bestStreak = bestStreak(days),
        completedSessions = sessions.count { it.completed },
        totalPunches = sessions.sumOf { it.totalPunches },
    )
}

/** Los últimos 7 días, del más antiguo a hoy, con los golpes de cada uno. */
fun lastSevenDays(sessions: List<Session>, today: LocalDate): List<DayBar> {
    val days = trainedDays(sessions)
    val punchesByDay = sessions.groupBy { it.date }.mapValues { (_, list) -> list.sumOf { it.totalPunches } }
    return (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        DayBar(date, punches = punchesByDay[date] ?: 0, trained = date in days)
    }
}

/** De lunes a domingo de la semana de [today]: true si ese día entrenó. */
fun weekDots(days: Set<LocalDate>, today: LocalDate): List<Boolean> {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    return (0L..6L).map { monday.plusDays(it) in days }
}

fun monthCalendar(month: YearMonth, days: Set<LocalDate>, today: LocalDate): MonthCalendar {
    val firstDay = month.atDay(1)
    return MonthCalendar(
        month = month,
        leadingBlanks = firstDay.dayOfWeek.value - 1,
        days = (1..month.lengthOfMonth()).map { dayOfMonth ->
            val date = month.atDay(dayOfMonth)
            MonthDay(date, trained = date in days, isToday = date == today)
        },
    )
}
