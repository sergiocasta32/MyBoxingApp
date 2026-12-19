package com.sergio.myboxingapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class GreetingTest {

    private val day = LocalDate.of(2026, 12, 18)

    @Test
    fun `morning and afternoon messages`() {
        assertEquals("Hoy toca entrenar 🥊", greetingFor(day.atTime(6, 0), emptySet()))
        assertEquals("¿Ya entrenaste hoy?", greetingFor(day.atTime(14, 0), emptySet()))
    }

    @Test
    fun `night message depends on training`() {
        assertEquals("Bien hecho 💪", greetingFor(day.atTime(21, 0), setOf(day)))
        assertEquals("Te lo has saltado 😤", greetingFor(day.atTime(21, 0), emptySet()))
    }

    @Test
    fun `after midnight it looks at the previous day`() {
        val earlyMorning = LocalDateTime.of(day.plusDays(1), java.time.LocalTime.of(2, 0))
        assertEquals("Bien hecho 💪", greetingFor(earlyMorning, setOf(day)))
    }
}
