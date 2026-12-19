package com.sergio.myboxingapp.video

import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer

/** Escucha al reproductor y traduce sus eventos a estado de Compose. */
internal class PlaylistListener(
    private val player: ExoPlayer,
    private val onActiveChanged: (Int) -> Unit,
    // Ojo con el nombre: Player.Listener ya tiene un método onLoadingChanged (antiguo y vacío).
    // Si esta propiedad se llamara igual, Kotlin llamaría a ese método y no a esta función.
    private val onBufferingChanged: (Boolean) -> Unit,
    private val failed: () -> Set<Int>,
    private val onFailed: (Int) -> Unit,
    private val onAspectRatio: (Float) -> Unit,
    private val reportPlayWhenReady: (Boolean) -> Unit,
) : Player.Listener {

    /** playWhenReady = false: el usuario lo ha pausado (cargando no cuenta como pausa). */
    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
        reportPlayWhenReady(playWhenReady)
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val index = player.currentMediaItemIndex
        onActiveChanged(index)
        // Un vídeo que ya falló se salta, sin volver a pedirlo en cada vuelta.
        if (index in failed() && failed().size < player.mediaItemCount) player.seekToNextMediaItem()
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        onBufferingChanged(isLoadingState(playbackState))
    }

    /** Si hay un fotograma en pantalla, ya no está cargando (aunque el aviso de "listo" se hubiera perdido). */
    override fun onRenderedFirstFrame() {
        onBufferingChanged(false)
    }

    /**
     * Un 404 o la falta de red llegan aquí, y ExoPlayer se para. Se marca ese golpe (enseñará su
     * notación) y se sigue con el siguiente: un vídeo roto no debe dejar la combo entera sin vídeos.
     */
    override fun onPlayerError(error: PlaybackException) {
        onFailed(player.currentMediaItemIndex)
        if (failed().size < player.mediaItemCount) {
            player.seekToNextMediaItem()
            player.prepare()
        }
    }

    override fun onVideoSizeChanged(videoSize: VideoSize) {
        if (videoSize.width > 0 && videoSize.height > 0) {
            onAspectRatio(videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height)
        }
    }
}

/** IDLE: aún sin preparar o tras un error; BUFFERING: descargando. En ambos no hay vídeo que enseñar. */
internal fun isLoadingState(playbackState: Int): Boolean =
    playbackState == Player.STATE_BUFFERING || playbackState == Player.STATE_IDLE
