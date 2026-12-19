package com.sergio.myboxingapp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import kotlin.random.Random

class ComboCatalogTest {

    @Test
    fun `notation and names follow the spec`() {
        val combo = Combo.of("1-2-Slip-2-3")
        assertEquals("1-2-Slip-2-3", combo.notation)
        assertEquals("Jab - Cross - Slip - Cross - Hook", combo.names)
    }

    @Test
    fun `defenses do not count as punches`() {
        assertEquals(4, Combo.of("1-2-Slip-2-3").punchCount)
        assertEquals(6, Combo.of("1-2-3-4-5-6").punchCount)
    }

    @Test
    fun `every level has three combos and ids are unique`() {
        ComboCatalog.levels.forEach { assertEquals(3, it.combos.size) }
        assertEquals(15, ComboCatalog.allCombos.map { it.id }.toSet().size)
    }

    @Test
    fun `each weekday maps to its level`() {
        assertEquals(TrainingDay.Leveled(1), TrainingDay.of(DayOfWeek.MONDAY))
        assertEquals(TrainingDay.Leveled(5), TrainingDay.of(DayOfWeek.FRIDAY))
        assertEquals(15, ComboCatalog.candidatesFor(TrainingDay.of(DayOfWeek.SATURDAY)).size)
        assertTrue(ComboCatalog.candidatesFor(TrainingDay.of(DayOfWeek.SUNDAY)).isEmpty())
    }

    @Test
    fun `pickCombo never returns an excluded combo when there are others`() {
        val candidates = ComboCatalog.level(1).combos
        repeat(50) { seed ->
            val picked = pickCombo(candidates, excluded = setOf("1-2"), random = Random(seed))
            assertNotEquals("1-2", picked.id)
        }
    }

    @Test
    fun `pickCombo falls back to all candidates when everything is excluded`() {
        val candidates = listOf(Combo.of("1-2"))
        assertEquals("1-2", pickCombo(candidates, excluded = setOf("1-2")).id)
    }
}
