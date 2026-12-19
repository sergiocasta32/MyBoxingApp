package com.sergio.myboxingapp.domain

import java.time.LocalTime

/** Lo que el usuario puede cambiar en Ajustes, con sus valores por defecto. */
data class UserSettings(
    val reminderEnabled: Boolean = true,
    val reminderTime: LocalTime = DEFAULT_REMINDER_TIME,
    /** Si la campana suena al empezar el timer (luego se puede cambiar durante la sesión). */
    val bellEnabled: Boolean = true,
    /** Días por semana que el usuario quiere entrenar. */
    val weeklyGoal: Int = DEFAULT_WEEKLY_GOAL,
) {
    companion object {
        val DEFAULT_REMINDER_TIME: LocalTime = LocalTime.of(10, 0)
        const val DEFAULT_WEEKLY_GOAL = 5
        val WEEKLY_GOAL_RANGE = 1..7
    }
}
