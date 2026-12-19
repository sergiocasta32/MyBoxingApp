package com.sergio.myboxingapp.feature.timer

import com.sergio.myboxingapp.domain.TrainingDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionPlanTest {

    private val plan = SessionPlan.Default

    @Test
    fun `session lasts 30 minutes with 6 rounds`() {
        assertEquals(30 * 60, plan.totalSeconds)
        assertEquals(6, plan.totalRounds)
    }

    @Test
    fun `starts in warm up`() {
        val progress = plan.progressAt(0)
        assertEquals(PhaseType.WARM_UP, plan.phases[progress.phaseIndex].type)
        assertEquals(120, progress.secondsLeftInPhase)
    }

    @Test
    fun `after warm up comes round 1`() {
        val progress = plan.progressAt(120)
        val phase = plan.phases[progress.phaseIndex]
        assertEquals(PhaseType.ROUND, phase.type)
        assertEquals(1, phase.round)
        assertEquals(0, progress.completedRounds)
    }

    @Test
    fun `rest after round 1 counts one completed round`() {
        val progress = plan.progressAt(120 + 180)
        assertEquals(PhaseType.REST, plan.phases[progress.phaseIndex].type)
        assertEquals(1, progress.completedRounds)
    }

    @Test
    fun `sunday plan also lasts 30 minutes, with 4 softer rounds`() {
        val sunday = SessionPlan.forDay(TrainingDay.ActiveRest)
        assertEquals(30 * 60, sunday.totalSeconds)
        assertEquals(4, sunday.totalRounds)
    }

    @Test
    fun `weekdays use the default plan`() {
        assertEquals(SessionPlan.Default, SessionPlan.forDay(TrainingDay.Leveled(3)))
    }

    @Test
    fun `session finishes at 30 minutes with all rounds`() {
        val progress = plan.progressAt(30 * 60)
        assertTrue(progress.isFinished)
        assertEquals(6, progress.completedRounds)
    }
}
