package com.sergio.myboxingapp.domain

import java.time.LocalDate

object MotivationalQuotes {

    private val quotes = listOf(
        "El saco no pega de vuelta",
        "Hoy más fuerte que ayer",
        "La disciplina supera a la motivación",
        "Un round más",
        "El dolor es temporal, la gloria es para siempre",
        "Entrena como si tu rival no descansara",
        "No cuentes los días, haz que los días cuenten",
        "El campeón se hace cuando nadie mira",
        "Sudor hoy, victoria mañana",
        "Tu único rival eres tú",
        "Cada golpe cuenta",
        "Sin excusas, sin límites",
        "La constancia es el verdadero talento",
        "Hoy no es día de descanso",
        "Golpea con intención",
    )

    /** Una frase por día: el mismo día siempre da la misma, y al día siguiente toca la siguiente. */
    fun forDate(date: LocalDate): String = quotes[Math.floorMod(date.toEpochDay(), quotes.size.toLong()).toInt()]
}
