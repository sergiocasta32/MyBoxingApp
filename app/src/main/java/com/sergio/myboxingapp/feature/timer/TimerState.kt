package com.sergio.myboxingapp.feature.timer

import com.sergio.myboxingapp.domain.Combo

data class TimerState(
    val phase: Phase,
    val phaseIndex: Int = 0,
    val secondsLeftInPhase: Int,
    val secondsLeftTotal: Int,
    val totalRounds: Int,
    val combo: Combo? = null,
    val isRunning: Boolean = false,
    val soundEnabled: Boolean = true,
    /** La sesión ya se guardó (o se descartó): la pantalla debe cerrarse. */
    val isFinished: Boolean = false,
) {
    /** De 1 a 0 a medida que pasa la fase, para la barra circular. */
    val phaseProgress: Float
        get() = secondsLeftInPhase.toFloat() / phase.durationSeconds

    /**
     * Se puede saltar el calentamiento, los descansos y el final; los rounds no, porque cuentan
     * para los golpes totales (si no quieres seguir, "Terminar sesión").
     */
    val canSkipPhase: Boolean
        get() = phase.type != PhaseType.ROUND && !isFinished

    companion object {
        /** El estado antes de empezar: primera fase del plan con todo su tiempo. */
        fun initial(plan: SessionPlan) = TimerState(
            phase = plan.phases.first(),
            secondsLeftInPhase = plan.phases.first().durationSeconds,
            secondsLeftTotal = plan.totalSeconds,
            totalRounds = plan.totalRounds,
        )
    }
}
