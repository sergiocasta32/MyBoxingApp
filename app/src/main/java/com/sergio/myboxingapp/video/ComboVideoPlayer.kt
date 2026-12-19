package com.sergio.myboxingapp.video

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.media3.common.Player
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.Move

/**
 * La combo en vídeo: un reproductor grande que recorre los golpes en orden y, debajo, una
 * "píldora" por golpe (la del golpe que se ve va resaltada; tocar otra salta a ese golpe).
 * Un toque en el vídeo lo pausa; doble toque, pantalla completa. [showControls] añade
 * "Cámara lenta" y "Repetir golpe".
 */
@Composable
fun ComboVideoPlayer(
    moves: List<Move>,
    modifier: Modifier = Modifier,
    videoHeight: Dp = 360.dp,
    showControls: Boolean = true,
) {
    val context = LocalContext.current
    val factory = LocalVideoPlayerFactory.current
    // remember(moves): un reproductor por combo, que sobrevive a las recomposiciones.
    val player = remember(moves) { factory.createPlaylist(context, moves) }
    var activeIndex by remember(player) { mutableIntStateOf(0) }
    var isLoading by remember(player) { mutableStateOf(true) }
    var isPaused by remember(player) { mutableStateOf(false) }
    var failed by remember(player) { mutableStateOf(emptySet<Int>()) }
    // Los clips son verticales (720x1280): empezar con esa proporción evita un salto al cargar.
    var aspectRatio by remember(player) { mutableFloatStateOf(PORTRAIT_RATIO) }
    var slowMotion by remember(player) { mutableStateOf(false) }
    var repeatMove by remember(player) { mutableStateOf(false) }
    var fullscreen by remember(player) { mutableStateOf(false) }

    // Al salir de la pantalla se libera: un ExoPlayer olvidado sigue gastando memoria y decodificador.
    DisposableEffect(player) {
        val listener = PlaylistListener(
            player = player,
            onActiveChanged = { activeIndex = it },
            onBufferingChanged = { isLoading = it },
            failed = { failed },
            onFailed = { failed = failed + it },
            onAspectRatio = { aspectRatio = it },
            reportPlayWhenReady = { isPaused = !it },
        )
        player.addListener(listener)
        // El reproductor se crea y se prepara antes de que este efecto se ejecute: los avisos de
        // ese intervalo se pierden, así que al empezar a escuchar se lee cómo está ahora mismo.
        activeIndex = player.currentMediaItemIndex
        isLoading = isLoadingState(player.playbackState)
        isPaused = !player.playWhenReady
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // Con la app en segundo plano el vídeo se pausa; al volver, sigue.
    LifecycleResumeEffect(player) {
        player.play()
        onPauseOrDispose { player.pause() }
    }

    val togglePause = { if (player.playWhenReady) player.pause() else player.play() }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val areaModifier = Modifier.fillMaxWidth().height(videoHeight)
        val failedMove = moves.getOrNull(activeIndex)?.takeIf { activeIndex in failed }
        when {
            // En pantalla completa el vídeo se ve en el diálogo: aquí solo queda el hueco.
            fullscreen -> Box(areaModifier)
            failedMove != null -> FailedVideo(failedMove, areaModifier)
            else -> FittedVideo(
                player = player,
                aspectRatio = aspectRatio,
                modifier = areaModifier.pointerInput(player) {
                    detectTapGestures(onTap = { togglePause() }, onDoubleTap = { fullscreen = true })
                },
            ) {
                when {
                    isLoading -> CircularProgressIndicator(modifier = Modifier.size(32.dp), strokeWidth = 3.dp)
                    isPaused -> PausedBadge()
                }
                IconButton(
                    onClick = { fullscreen = true },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = SCRIM_ALPHA), CircleShape),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fullscreen),
                        contentDescription = stringResource(R.string.video_fullscreen),
                        tint = Color.White,
                    )
                }
            }
        }
        if (showControls) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = slowMotion,
                    onClick = {
                        slowMotion = !slowMotion
                        player.setPlaybackSpeed(if (slowMotion) SLOW_SPEED else 1f)
                    },
                    label = { Text(stringResource(R.string.video_slow_motion)) },
                )
                FilterChip(
                    selected = repeatMove,
                    onClick = {
                        repeatMove = !repeatMove
                        // REPEAT_MODE_ONE: el golpe actual en bucle; REPEAT_MODE_ALL: toda la combo.
                        player.repeatMode = if (repeatMove) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_ALL
                    },
                    label = { Text(stringResource(R.string.video_repeat_move)) },
                )
            }
        }
        MovePills(moves = moves, activeIndex = activeIndex, onSelect = { index -> player.seekTo(index, 0L) })
    }

    if (fullscreen) {
        FullscreenVideo(
            player = player,
            aspectRatio = aspectRatio,
            isPaused = isPaused,
            onTogglePause = togglePause,
            onClose = { fullscreen = false },
        )
    }
}

private const val PORTRAIT_RATIO = 9f / 16f
private const val SLOW_SPEED = 0.5f
