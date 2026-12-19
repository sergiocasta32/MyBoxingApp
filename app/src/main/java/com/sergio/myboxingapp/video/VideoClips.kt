package com.sergio.myboxingapp.video

import androidx.media3.common.MediaItem
import com.sergio.myboxingapp.domain.Move

/**
 * Tramo útil de cada clip, en milisegundos: los vídeos empiezan y acaban con el boxeador en
 * guardia, y lo que interesa es el golpe. Un golpe sin entrada aquí se reproduce entero.
 */
object VideoClips {

    private val usefulRange: Map<Move, LongRange> = emptyMap()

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
