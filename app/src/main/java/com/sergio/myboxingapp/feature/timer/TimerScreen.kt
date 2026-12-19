package com.sergio.myboxingapp.feature.timer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.domain.TrainingDay
import com.sergio.myboxingapp.ui.components.SectionCard
import com.sergio.myboxingapp.ui.formatSeconds
import com.sergio.myboxingapp.video.ComboVideoPlayer

@Composable
fun TimerScreen(onExit: () -> Unit, viewModel: TimerViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    KeepScreenOn()
    // Atrás = terminar sesión, para que lo hecho no se pierda.
    BackHandler { viewModel.endSession() }
    LaunchedEffect(state.isFinished) {
        if (state.isFinished) onExit()
    }

    TimerContent(
        state = state,
        onTogglePause = viewModel::togglePause,
        onEndSession = viewModel::endSession,
        onToggleSound = viewModel::toggleSound,
        onSkipPhase = viewModel::skipPhase,
    )
}

/** Mientras esta pantalla existe, la pantalla del móvil no se apaga. */
@Composable
private fun KeepScreenOn() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun TimerContent(
    state: TimerState,
    onTogglePause: () -> Unit,
    onEndSession: () -> Unit,
    onToggleSound: () -> Unit,
    onSkipPhase: () -> Unit,
) {
    val phase = state.phase
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            val header = phase.round?.let { stringResource(R.string.timer_round, it, state.totalRounds) } ?: phase.type.title
            Text(header, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = onToggleSound) {
                Icon(
                    painter = painterResource(if (state.soundEnabled) R.drawable.ic_volume_on else R.drawable.ic_volume_off),
                    contentDescription = stringResource(if (state.soundEnabled) R.string.timer_sound_off else R.string.timer_sound_on),
                )
            }
        }

        // La parte central hace scroll en móviles pequeños; los botones quedan siempre abajo.
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PhaseCountdown(state)
            Text(
                text = stringResource(R.string.timer_total, formatSeconds(state.secondsLeftTotal)),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PhaseDetailCard(state)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onTogglePause, modifier = Modifier.weight(1f)) {
                Icon(painterResource(if (state.isRunning) R.drawable.ic_pause else R.drawable.ic_play), contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(if (state.isRunning) R.string.timer_pause else R.string.timer_resume))
            }
            OutlinedButton(onClick = onEndSession, modifier = Modifier.weight(1f)) {
                Icon(painterResource(R.drawable.ic_stop), contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.timer_end_session))
            }
        }
        if (state.canSkipPhase) {
            TextButton(onClick = onSkipPhase) { Text(stringResource(R.string.timer_skip_phase)) }
        }
    }
}

@Composable
private fun PhaseCountdown(state: TimerState) {
    val type = state.phase.type
    Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { state.phaseProgress },
            modifier = Modifier.fillMaxSize(),
            color = phaseColor(type),
            strokeWidth = 12.dp,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(formatSeconds(state.secondsLeftInPhase), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
            Text(type.title, style = MaterialTheme.typography.titleMedium, color = phaseColor(type))
        }
    }
}

/** En calentamiento y estiramientos, la actividad; en rounds y descansos, la combo a trabajar con sus vídeos. */
@Composable
private fun PhaseDetailCard(state: TimerState) {
    val activity = state.phase.type.activity
    val combo = state.combo
    SectionCard {
        when {
            activity != null -> Text(activity, style = MaterialTheme.typography.headlineSmall)
            combo != null -> {
                // En el round se mira el móvil desde el saco: la notación, enorme, y el vídeo pequeño.
                // En el descanso, al revés: vídeo grande y controles para repasar la técnica.
                val isRound = state.phase.type == PhaseType.ROUND
                Text(
                    text = combo.notation,
                    style = if (isRound) MaterialTheme.typography.displayLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                ComboVideoPlayer(combo.moves, videoHeight = if (isRound) 160.dp else 300.dp, showControls = !isRound)
            }
            else -> Text(TrainingDay.ActiveRest.activities.first(), style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun phaseColor(type: PhaseType): Color = when (type) {
    PhaseType.ROUND -> MaterialTheme.colorScheme.primary
    PhaseType.REST -> MaterialTheme.colorScheme.onSurfaceVariant
    else -> MaterialTheme.colorScheme.onSurface
}
