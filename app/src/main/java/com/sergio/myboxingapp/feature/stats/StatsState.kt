package com.sergio.myboxingapp.feature.stats

import com.sergio.myboxingapp.domain.DayBar
import com.sergio.myboxingapp.domain.MonthCalendar
import com.sergio.myboxingapp.domain.Session
import com.sergio.myboxingapp.domain.TrainingSummary
import com.sergio.myboxingapp.domain.lastSevenDays
import com.sergio.myboxingapp.domain.monthCalendar
import com.sergio.myboxingapp.domain.summarize
import com.sergio.myboxingapp.domain.trainedDays
import java.time.LocalDate
import java.time.YearMonth

data class StatsState(
    val isLoading: Boolean = true,
    val summary: TrainingSummary = TrainingSummary(),
    val month: MonthCalendar? = null,
    /** No se puede avanzar más allá del mes actual. */
    val canGoToNextMonth: Boolean = false,
    val weekBars: List<DayBar> = emptyList(),
    /** Historial, de la más reciente a la más antigua. */
    val sessions: List<Session> = emptyList(),
)

fun statsStateOf(sessions: List<Session>, month: YearMonth, today: LocalDate): StatsState = StatsState(
    isLoading = false,
    summary = summarize(sessions, today),
    month = monthCalendar(month, trainedDays(sessions), today),
    canGoToNextMonth = month < YearMonth.from(today),
    weekBars = lastSevenDays(sessions, today),
    sessions = sessions,
)
