package com.sergio.myboxingapp.domain

import kotlin.random.Random

/** Un nivel de dificultad con sus combos. */
data class ComboLevel(val number: Int, val name: String, val combos: List<Combo>)

object ComboCatalog {

    val levels: List<ComboLevel> = listOf(
        level(1, "Básico", "1-2", "1-1-2", "1-2-1"),
        level(2, "Intermedio bajo", "1-2-3", "1-2-3-2", "1-2-1-2"),
        level(3, "Intermedio", "1-2-3-4", "1-2-5-2", "1-2-3-2-1"),
        level(4, "Intermedio alto", "1-2-Slip-2-3", "1-2-3-Roll-2-3", "1-2-Block-3-2"),
        level(5, "Avanzado", "1-2-3-4-5-6", "1-2-Slip-3-2-Roll-3", "1-1-2-3-5-2-3"),
    )

    val allCombos: List<Combo> = levels.flatMap { it.combos }

    fun level(number: Int): ComboLevel = levels.first { it.number == number }

    fun byId(id: String): Combo? = allCombos.firstOrNull { it.id == id }

    /** Las combos entre las que se elige según el día. El domingo no hay combo. */
    fun candidatesFor(day: TrainingDay): List<Combo> = when (day) {
        is TrainingDay.Leveled -> level(day.level).combos
        TrainingDay.FreeSession -> allCombos
        TrainingDay.ActiveRest -> emptyList()
    }

    private fun level(number: Int, name: String, vararg notations: String) =
        ComboLevel(number, name, notations.map(Combo::of))
}

/**
 * Elige una combo al azar sin repetir ninguna de [excluded].
 * Si al quitar las excluidas no queda ninguna, elige entre todas (mejor repetir que no entrenar).
 * [random] es un parámetro para poder fijar el resultado en los tests.
 */
fun pickCombo(
    candidates: List<Combo>,
    excluded: Set<String> = emptySet(),
    random: Random = Random.Default,
): Combo {
    require(candidates.isNotEmpty()) { "No hay combos entre las que elegir" }
    val pool = candidates.filterNot { it.id in excluded }.ifEmpty { candidates }
    return pool.random(random)
}
