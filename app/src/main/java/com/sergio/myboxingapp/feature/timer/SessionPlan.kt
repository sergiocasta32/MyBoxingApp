package com.sergio.myboxingapp.feature.timer

import com.sergio.myboxingapp.domain.TrainingDay

/** Tipos de fase de la sesión. */
enum class PhaseType(val title: String, val activity: String?) {
    WARM_UP("Calentamiento", "Saltar cuerda"),
    ROUND("Round", null),
    REST("Descanso", null),
    COOL_DOWN("Vuelta a calma", "Estiramientos"),
    MOBILITY("Cooldown", "Movilidad"),
}

/** Una fase concreta. [round] dice a qué round pertenece (ROUND y su REST); null en el resto. */
data class Phase(val type: PhaseType, val durationSeconds: Int, val round: Int? = null)

/** En qué punto de la sesión estamos tras [elapsedSeconds] segundos. */
data class SessionProgress(
    val phaseIndex: Int,
    val secondsLeftInPhase: Int,
    val completedRounds: Int,
    val isFinished: Boolean,
)

/**
 * La sesión de 30 minutos como lista de fases. Saber "dónde estamos" es una cuenta a partir
 * de los segundos transcurridos: no hay que ir restando un contador (que se desfasaría).
 */
class SessionPlan(val phases: List<Phase>) {

    val totalSeconds: Int = phases.sumOf { it.durationSeconds }
    val totalRounds: Int = phases.count { it.type == PhaseType.ROUND }

    fun progressAt(elapsedSeconds: Int): SessionProgress {
        var phaseStart = 0
        var completedRounds = 0
        phases.forEachIndexed { index, phase ->
            val phaseEnd = phaseStart + phase.durationSeconds
            if (elapsedSeconds < phaseEnd) {
                return SessionProgress(index, phaseEnd - elapsedSeconds, completedRounds, isFinished = false)
            }
            if (phase.type == PhaseType.ROUND) completedRounds++
            phaseStart = phaseEnd
        }
        return SessionProgress(phases.lastIndex, 0, completedRounds, isFinished = true)
    }

    companion object {
        /** 2 min calentamiento + 6 x (3 min round + 1 min descanso) + 2 vuelta a calma + 2 cooldown = 30 min. */
        val Default = plan(rounds = 6, coolDownMinutes = 2, mobilityMinutes = 2)

        /**
         * Domingo (descanso activo): rounds de shadow boxing suave y más tiempo de movilidad
         * y estiramientos. 2 + 4 x (3 + 1) + 6 + 6 = 30 min.
         */
        val ActiveRest = plan(rounds = 4, coolDownMinutes = 6, mobilityMinutes = 6)

        fun forDay(day: TrainingDay): SessionPlan = if (day is TrainingDay.ActiveRest) ActiveRest else Default

        private fun plan(rounds: Int, coolDownMinutes: Int, mobilityMinutes: Int) = SessionPlan(
            buildList {
                add(Phase(PhaseType.WARM_UP, 2 * 60))
                for (round in 1..rounds) {
                    add(Phase(PhaseType.ROUND, 3 * 60, round))
                    add(Phase(PhaseType.REST, 60, round))
                }
                add(Phase(PhaseType.COOL_DOWN, coolDownMinutes * 60))
                add(Phase(PhaseType.MOBILITY, mobilityMinutes * 60))
            },
        )
    }
}
