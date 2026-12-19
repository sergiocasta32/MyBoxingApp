package com.sergio.myboxingapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class TrainingStatsTest {

    private val today = LocalDate.of(2026, 12, 18) // viernes

    private fun session(daysAgo: Long, completed: Boolean = true, punches: Int = 100) = Session(
        date = today.minusDays(daysAgo),
        completed = completed,
        comboName = "1-2",
        totalPunches = punches,
        durationMinutes = 30,
    )

    @Test
    fun `streak counts consecutive days up to today`() {
        val days = trainedDays(listOf(session(0), session(1), session(2), session(4)))
        assertEquals(3, currentStreak(days, today))
    }

    @Test
    fun `streak is still alive if today is not trained yet`() {
        val days = trainedDays(listOf(session(1), session(2)))
        assertEquals(2, currentStreak(days, today))
    }

    @Test
    fun `training today after missing yesterday starts a new streak of one`() {
        val days = trainedDays(listOf(session(0), session(2), session(3)))
        assertEquals(1, currentStreak(days, today))
    }

    @Test
    fun `streak is lost after a missed day`() {
        val days = trainedDays(listOf(session(2), session(3)))
        assertEquals(0, currentStreak(days, today))
    }

    @Test
    fun `incomplete sessions do not count for streaks`() {
        val days = trainedDays(listOf(session(0, completed = false)))
        assertEquals(0, currentStreak(days, today))
    }

    @Test
    fun `best streak is the longest run`() {
        val days = trainedDays(listOf(session(0), session(5), session(6), session(7), session(8), session(10)))
        assertEquals(4, bestStreak(days))
    }

    @Test
    fun `summary adds punches of all sessions and counts completed ones`() {
        val summary = summarize(listOf(session(0), session(1, completed = false, punches = 40)), today)
        assertEquals(1, summary.completedSessions)
        assertEquals(140, summary.totalPunches)
    }

    @Test
    fun `week dots go from monday to sunday`() {
        // Hoy es viernes: el lunes de esta semana fue hace 4 días.
        val dots = weekDots(trainedDays(listOf(session(4), session(0))), today)
        assertEquals(listOf(true, false, false, false, true, false, false), dots)
    }

    @Test
    fun `last seven days end today`() {
        val bars = lastSevenDays(listOf(session(0, punches = 70)), today)
        assertEquals(7, bars.size)
        assertEquals(today, bars.last().date)
        assertEquals(70, bars.last().punches)
    }

    @Test
    fun `december 2026 starts on tuesday so it has one blank`() {
        val calendar = monthCalendar(YearMonth.of(2026, 12), emptySet(), today)
        assertEquals(1, calendar.leadingBlanks)
        assertEquals(31, calendar.days.size)
    }
}
