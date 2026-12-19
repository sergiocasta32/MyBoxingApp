package com.sergio.myboxingapp.feature.home

import com.sergio.myboxingapp.domain.DailyCombo
import com.sergio.myboxingapp.domain.DayBar
import com.sergio.myboxingapp.domain.MonthCalendar
import com.sergio.myboxingapp.domain.MotivationalQuotes
import com.sergio.myboxingapp.domain.Session
import com.sergio.myboxingapp.domain.TrainingSummary
import com.sergio.myboxingapp.domain.UserSettings
import com.sergio.myboxingapp.domain.greetingFor
import com.sergio.myboxingapp.domain.lastSevenDays
import com.sergio.myboxingapp.domain.monthCalendar
import com.sergio.myboxingapp.domain.summarize
import com.sergio.myboxingapp.domain.trainedDays
import com.sergio.myboxingapp.domain.weekDots
import java.time.LocalDateTime
import java.time.YearMonth

/** Todo lo que la pantalla principal necesita para dibujarse. */
data class HomeState(
    val isLoading: Boolean = true,
    val greeting: String = "",
    val quote: String = "",
    val dailyCombo: DailyCombo? = null,
    val summary: TrainingSummary = TrainingSummary(),
    val weekDots: List<Boolean> = List(7) { false },
    val weekBars: List<DayBar> = emptyList(),
    val month: MonthCalendar? = null,
    /** Solo si hoy hay una sesión completada tiene sentido el botón deshacer. */
    val trainedToday: Boolean = false,
    /** Días entrenados esta semana (de lunes a hoy) frente al objetivo de Ajustes. */
    val trainedThisWeek: Int = 0,
    val weeklyGoal: Int = UserSettings.DEFAULT_WEEKLY_GOAL,
) {
    val weeklyGoalReached: Boolean get() = trainedThisWeek >= weeklyGoal
}

/** Función pura: mismos datos de entrada, mismo estado. Por eso es fácil de probar. */
fun homeStateOf(now: LocalDateTime, sessions: List<Session>, dailyCombo: DailyCombo, weeklyGoal: Int): HomeState {
    val today = now.toLocalDate()
    val days = trainedDays(sessions)
    val week = weekDots(days, today)
    return HomeState(
        isLoading = false,
        greeting = greetingFor(now, days),
        quote = MotivationalQuotes.forDate(today),
        dailyCombo = dailyCombo,
        summary = summarize(sessions, today),
        weekDots = week,
        weekBars = lastSevenDays(sessions, today),
        month = monthCalendar(YearMonth.from(today), days, today),
        trainedToday = today in days,
        trainedThisWeek = week.count { it },
        weeklyGoal = weeklyGoal,
    )
}
