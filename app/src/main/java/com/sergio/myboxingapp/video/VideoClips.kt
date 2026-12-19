package com.sergio.myboxingapp.video

import androidx.media3.common.MediaItem
import com.sergio.myboxingapp.domain.Move

/**
 * Tramo de cada clip que se reproduce, en milisegundos. Los vídeos originales duran entre 10 y 20
 * segundos y repiten el movimiento varias veces; aquí se elige una ventana de 3 segundos con una
 * repetición clara, para que la combo completa se vea seguida (un 1-2-3-4 dura unos 12 s).
 * Las ventanas se eligieron midiendo el movimiento de cada vídeo y revisando sus fotogramas.
 * Un golpe sin entrada aquí se reproduce entero.
 */
object VideoClips {

    private val usefulRange: Map<Move, LongRange> = mapOf(
        Move.JAB to 6_100L..9_100L,
        Move.CROSS to 7_500L..10_500L,
        Move.LEAD_HOOK to 10_100L..13_100L,
        Move.REAR_HOOK to 9_500L..12_500L,
        Move.LEAD_UPPERCUT to 5_400L..8_400L,
        Move.REAR_UPPERCUT to 9_900L..12_900L,
        Move.SLIP to 3_800L..6_800L,
        Move.ROLL to 13_900L..16_900L,
        Move.BLOCK to 3_000L..6_000L,
    )

    /** El MediaItem del golpe, recortado si se conoce su tramo útil. */
    fun mediaItemFor(move: Move): MediaItem {
        val builder = MediaItem.Builder().setUri(move.videoUrl)
        usefulRange[move]?.let { range ->
            builder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(range.first)
                    .setEndPositionMs(range.last)
                    .build(),
            )
        }
        return builder.build()
    }
}
