package com.sergio.myboxingapp.domain

/** Una combinación de movimientos. Su notación ("1-2-3-2") la identifica en todo el catálogo. */
data class Combo(val moves: List<Move>) {

    /** "1-2-Slip-2-3" */
    val notation: String = moves.joinToString("-") { it.notation }

    /** "Jab - Cross - Slip - Cross - Hook" */
    val names: String = moves.joinToString(" - ") { it.displayName }

    /** Solo cuentan los golpes: una esquiva o un bloqueo no golpean el saco. */
    val punchCount: Int = moves.count { it.isPunch }

    val id: String get() = notation

    companion object {
        /** combo("1-2-Slip-2-3") construye la combo a partir de su notación. */
        fun of(notation: String): Combo = Combo(notation.split("-").map(Move::fromNotation))
    }
}
