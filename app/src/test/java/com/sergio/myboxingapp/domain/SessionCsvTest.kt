package com.sergio.myboxingapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SessionCsvTest {

    private val sessions = listOf(
        Session(date = LocalDate.of(2026, 12, 14), completed = true, comboName = "1-2-1", totalPunches = 18, durationMinutes = 30),
        Session(date = LocalDate.of(2026, 12, 15), completed = false, comboName = "1-2-3-2", totalPunches = 8, durationMinutes = 12),
    )

    @Test
    fun `what is exported can be imported back`() {
        assertEquals(sessions, SessionCsv.decode(SessionCsv.encode(sessions)))
    }

    @Test
    fun `names with commas and quotes survive the round trip`() {
        val tricky = listOf(sessions.first().copy(comboName = "Shadow, \"suave\""))
        assertEquals(tricky, SessionCsv.decode(SessionCsv.encode(tricky)))
    }

    @Test
    fun `broken lines are skipped instead of failing`() {
        val text = SessionCsv.encode(sessions) + "esto no es una sesión\n2026-13-45,true,1-2,6,30\n"
        assertEquals(sessions, SessionCsv.decode(text))
    }

    @Test
    fun `windows line endings are accepted`() {
        val text = SessionCsv.encode(sessions).replace("\n", "\r\n")
        assertEquals(sessions, SessionCsv.decode(text))
    }

    @Test
    fun `an empty history exports just the header`() {
        assertTrue(SessionCsv.decode(SessionCsv.encode(emptyList())).isEmpty())
    }
}
