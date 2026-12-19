package com.sergio.myboxingapp.video

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.sergio.myboxingapp.domain.Move
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Crea reproductores que leen primero de la caché en disco y solo descargan lo que falta.
 * La segunda vez que se ve un vídeo ya no gasta datos.
 */
@OptIn(UnstableApi::class)
@Singleton
class VideoPlayerFactory @Inject constructor(cache: SimpleCache) {

    private val dataSourceFactory = CacheDataSource.Factory()
        .setCache(cache)
        .setUpstreamDataSourceFactory(DefaultHttpDataSource.Factory())
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)

    /**
     * Un único reproductor para toda la combo: reproduce los vídeos uno detrás de otro, en bucle,
     * sin sonido. Con uno por golpe, una combo de 7 tendría 7 decodificadores de vídeo a la vez,
     * y los móviles modestos no siempre pueden. Quien lo crea debe llamar a release().
     */
    fun createPlaylist(context: Context, moves: List<Move>): ExoPlayer =
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                // Sin pista de audio: ni se decodifica ni compite con la música del usuario.
                trackSelectionParameters = trackSelectionParameters.buildUpon()
                    .setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true)
                    .build()
                volume = 0f
                repeatMode = Player.REPEAT_MODE_ALL
                setMediaItems(moves.map(VideoClips::mediaItemFor))
                playWhenReady = true
                prepare()
            }

    /** Lectura que pasa por la caché en disco: la usa VideoPrefetchWorker para descargar por adelantado. */
    fun createCacheDataSource(): CacheDataSource = dataSourceFactory.createDataSource()
}

/**
 * Da acceso a la fábrica desde cualquier composable sin pasarla parámetro a parámetro.
 * MainActivity la proporciona con CompositionLocalProvider.
 */
val LocalVideoPlayerFactory = staticCompositionLocalOf<VideoPlayerFactory> {
    error("Falta CompositionLocalProvider(LocalVideoPlayerFactory provides ...)")
}
