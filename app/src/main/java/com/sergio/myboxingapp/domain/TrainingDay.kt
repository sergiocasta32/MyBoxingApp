package com.sergio.myboxingapp.domain

import java.time.DayOfWeek

/**
 * Qué toca cada día de la semana. Es una "sealed interface": el compilador conoce todos los
 * casos posibles, así que un `when` sobre ella no necesita rama `else`.
 */
sealed interface TrainingDay {
    val title: String
    val message: String?

    /** Lunes a viernes: un nivel de dificultad. */
    data class Leveled(val level: Int) : TrainingDay {
        override val title: String get() = "Nivel $level · ${ComboCatalog.level(level).name}"
        override val message: String? = null
    }

    data object FreeSession : TrainingDay {
        override val title = "Sesión libre"
        override val message = "Hoy elige tu ritmo"
    }

    data object ActiveRest : TrainingDay {
        override val title = "Descanso activo"
        override val message = "Día de recuperación"
        val activities = listOf("Shadow boxing suave", "Movilidad y estiramientos")
    }

    companion object {
        fun of(dayOfWeek: DayOfWeek): TrainingDay = when (dayOfWeek) {
            DayOfWeek.MONDAY -> Leveled(1)
            DayOfWeek.TUESDAY -> Leveled(2)
            DayOfWeek.WEDNESDAY -> Leveled(3)
            DayOfWeek.THURSDAY -> Leveled(4)
            DayOfWeek.FRIDAY -> Leveled(5)
            DayOfWeek.SATURDAY -> FreeSession
            DayOfWeek.SUNDAY -> ActiveRest
        }
    }
}

/** El plan de hoy: qué día es y su combo (null el domingo). */
data class DailyCombo(val day: TrainingDay, val combo: Combo?)
