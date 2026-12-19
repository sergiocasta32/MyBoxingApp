package com.sergio.myboxingapp.domain

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Mensaje de la pantalla principal según la hora:
 * mañana (6-14h), tarde (14-20h) y noche (20-6h).
 */
fun greetingFor(now: LocalDateTime, trainedDays: Set<LocalDate>): String = when (now.hour) {
    in 6..13 -> "Hoy toca entrenar 🥊"
    in 14..19 -> "¿Ya entrenaste hoy?"
    else -> {
        // De 0 a 6h la "noche" es la del día anterior: se mira si entrenó ayer.
        val day = if (now.hour < 6) now.toLocalDate().minusDays(1) else now.toLocalDate()
        if (day in trainedDays) "Bien hecho 💪" else "Te lo has saltado 😤"
    }
}
