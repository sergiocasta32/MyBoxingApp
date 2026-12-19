package com.sergio.myboxingapp.notifications

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderSchedulerTest {

    private val ten = LocalTime.of(10, 0)
    private val madrid = ZoneId.of("Europe/Madrid")

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): ZonedDateTime =
        ZonedDateTime.of(LocalDateTime.of(year, month, day, hour, minute), madrid)

    @Test
    fun `before ten it waits until today at ten`() {
        assertEquals(Duration.ofMinutes(90), ReminderScheduler.delayUntilNext(ten, at(2026, 12, 18, 8, 30)))
    }

    @Test
    fun `after ten it waits until tomorrow`() {
        assertEquals(Duration.ofDays(1), ReminderScheduler.delayUntilNext(ten, at(2026, 12, 18, 10)))
    }

    @Test
    fun `the night the clocks go forward is one hour shorter`() {
        // 29 de marzo de 2026: en España a las 2:00 pasan a ser las 3:00.
        assertEquals(Duration.ofHours(11), ReminderScheduler.delayUntilNext(ten, at(2026, 3, 28, 22)))
    }

    @Test
    fun `the night the clocks go back is one hour longer`() {
        // 25 de octubre de 2026: en España a las 3:00 vuelven a ser las 2:00.
        assertEquals(Duration.ofHours(13), ReminderScheduler.delayUntilNext(ten, at(2026, 10, 24, 22)))
    }
}
