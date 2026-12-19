package com.sergio.myboxingapp.video

import android.view.TextureView
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.exoplayer.ExoPlayer
import com.sergio.myboxingapp.R

/**
 * El vídeo entero a la vista ("fit"): ocupa todo el alto o todo el ancho disponible, lo que se
 * acabe antes, sin deformarlo ni recortarlo. [overlay] se dibuja encima (indicadores, botones).
 */
@Composable
internal fun FittedVideo(
    player: ExoPlayer,
    aspectRatio: Float,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    overlay: @Composable BoxScope.() -> Unit = {},
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val limitedByHeight = maxWidth / maxHeight > aspectRatio
        val width = if (limitedByHeight) maxHeight * aspectRatio else maxWidth
        val height = if (limitedByHeight) maxHeight else maxWidth / aspectRatio
        Box(
            modifier = Modifier
                .size(width, height)
                .clip(RoundedCornerShape(cornerRadius))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            AndroidView(
                factory = { TextureView(it) },
                update = { textureView -> player.setVideoTextureView(textureView) },
                onRelease = { textureView -> player.clearVideoTextureView(textureView) },
                modifier = Modifier.fillMaxSize(),
            )
            overlay()
        }
    }
}

/** Icono de "play" sobre el vídeo cuando está en pausa. */
@Composable
internal fun BoxScope.PausedBadge() {
    Icon(
        painter = painterResource(R.drawable.ic_play),
        contentDescription = stringResource(R.string.video_play),
        tint = Color.White,
        modifier = Modifier
            .align(Alignment.Center)
            .size(56.dp)
            .background(Color.Black.copy(alpha = SCRIM_ALPHA), CircleShape)
            .padding(12.dp),
    )
}

/**
 * El mismo reproductor en pantalla completa, en un diálogo que tapa toda la pantalla.
 * Un toque pausa o reanuda; doble toque, el botón o "atrás" lo cierran.
 */
@Composable
internal fun FullscreenVideo(
    player: ExoPlayer,
    aspectRatio: Float,
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    onClose: () -> Unit,
) {
    // pointerInput no se reinicia en cada recomposición: con rememberUpdatedState siempre llama a la última versión.
    val togglePause by rememberUpdatedState(onTogglePause)
    val close by rememberUpdatedState(onClose)
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .pointerInput(player) { detectTapGestures(onTap = { togglePause() }, onDoubleTap = { close() }) },
        ) {
            FittedVideo(player = player, aspectRatio = aspectRatio, modifier = Modifier.fillMaxSize(), cornerRadius = 0.dp) {
                if (isPaused) PausedBadge()
            }
            // Con fondo oscuro: sin él, el icono blanco se pierde sobre la pared clara del vídeo.
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = SCRIM_ALPHA), CircleShape),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fullscreen_exit),
                    contentDescription = stringResource(R.string.video_exit_fullscreen),
                    tint = Color.White,
                )
            }
        }
    }
}

internal const val SCRIM_ALPHA = 0.45f
