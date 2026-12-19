package com.sergio.myboxingapp.domain

import java.time.LocalDate

/** Una sesión de entrenamiento tal y como la usa la app (la tabla de Room es SessionEntity). */
data class Session(
    val id: Long = 0,
    val date: LocalDate,
    val completed: Boolean,
    val comboName: String,
    val totalPunches: Int,
    val durationMinutes: Int,
)
