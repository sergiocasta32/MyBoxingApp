package com.sergio.myboxingapp.domain

import com.sergio.myboxingapp.BuildConfig

/** Viene de local.properties (ver app/build.gradle.kts): no está escrita en el código. */
private val VIDEO_BASE_URL: String = BuildConfig.VIDEO_BASE_URL

/**
 * Cada movimiento de una combo: los 6 golpes numerados y las 3 defensas.
 * [notation] es como se escribe en la combo ("1", "Slip"); [displayName], como se lee.
 */
enum class Move(
    val notation: String,
    val displayName: String,
    val isPunch: Boolean,
    videoFile: String,
) {
    JAB("1", "Jab", isPunch = true, videoFile = "jab"),
    CROSS("2", "Cross", isPunch = true, videoFile = "cross"),
    LEAD_HOOK("3", "Hook", isPunch = true, videoFile = "lead-hook"),
    REAR_HOOK("4", "Rear Hook", isPunch = true, videoFile = "rear-hook"),
    LEAD_UPPERCUT("5", "Uppercut", isPunch = true, videoFile = "lead-uppercut"),
    REAR_UPPERCUT("6", "Rear Uppercut", isPunch = true, videoFile = "rear-uppercut"),
    // En la CDN no hay vídeo suelto de slip ni block: se usan los clips más cercanos.
    // El roll es el mismo movimiento que el "bob and weave" (pasar por debajo del golpe).
    SLIP("Slip", "Slip", isPunch = false, videoFile = "slip-outside"),
    ROLL("Roll", "Roll", isPunch = false, videoFile = "bob-and-weave"),
    BLOCK("Block", "Block", isPunch = false, videoFile = "high-guard");

    val videoUrl: String = "$VIDEO_BASE_URL/$videoFile.mp4"

    companion object {
        /** "1" -> JAB, "Slip" -> SLIP. Falla si la notación no existe: es un error del catálogo. */
        fun fromNotation(notation: String): Move =
            entries.firstOrNull { it.notation == notation }
                ?: error("Movimiento desconocido: $notation")
    }
}
