package com.sergio.myboxingapp.feature.timer

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergio.myboxingapp.data.ComboRepository
import com.sergio.myboxingapp.data.SessionRepository
import com.sergio.myboxingapp.data.SettingsRepository
import com.sergio.myboxingapp.di.ApplicationScope
import com.sergio.myboxingapp.domain.Session
import com.sergio.myboxingapp.domain.TrainingDay
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * El cronómetro de la sesión. No cuenta "un segundo menos" en cada tick: mide el tiempo real
 * transcurrido (SystemClock) y el plan dice en qué fase estamos. Así no se desfasa aunque un
 * tick llegue tarde. TimerService mantiene viva la app mientras tanto (ver TimerServiceController).
 */
@HiltViewModel
class TimerViewModel @Inject constructor(
    comboRepository: ComboRepository,
    settingsRepository: SettingsRepository,
    private val sessionRepository: SessionRepository,
    private val feedback: TimerFeedback,
    private val serviceController: TimerServiceController,
    @param:ApplicationScope private val appScope: CoroutineScope,
    private val clock: Clock,
) : ViewModel() {

    private val today: LocalDate = LocalDate.now(clock)

    /** El domingo, el plan de descanso activo; el resto de días, el de 30 minutos con 6 rounds. */
    private val plan = SessionPlan.forDay(TrainingDay.of(today.dayOfWeek))

    // _state es privado y mutable; la pantalla solo ve la versión de lectura (state).
    private val _state = MutableStateFlow(TimerState.initial(plan))
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private var elapsedBeforePauseMs = 0L
    private var runningSinceMs: Long? = null
    private var tickJob: Job? = null
    private var finishing = false
    /** Fase en la que ya se dio el aviso de 10 segundos (para no repetirlo en cada tick). */
    private var warnedPhaseIndex = -1

    init {
        viewModelScope.launch {
            val daily = comboRepository.ensureTodayCombo(today)
            val bellEnabled = settingsRepository.current().bellEnabled
            _state.update { it.copy(combo = daily.combo, soundEnabled = bellEnabled) }
            serviceController.update(currentStatus())
        }
        start()
        serviceController.start(currentStatus())
    }

    fun togglePause() {
        if (_state.value.isRunning) pause() else start()
        serviceController.update(currentStatus())
    }

    fun toggleSound() {
        _state.update { it.copy(soundEnabled = !it.soundEnabled) }
    }

    /** Botón "Terminar sesión" (o atrás): guarda lo hecho como sesión no completada. */
    fun endSession() = finish(completed = false)

    /** Salta al final de la fase actual (calentamiento, descanso o vuelta a calma). */
    fun skipPhase() {
        if (finishing || !_state.value.canSkipPhase) return
        val progress = plan.progressAt(elapsedSeconds())
        // Sumar lo que falta de la fase equivale a "haber entrenado" hasta su final.
        elapsedBeforePauseMs += progress.secondsLeftInPhase * 1000L
        tick()
    }

    /**
     * Se llama cuando el ViewModel desaparece. Si la sesión no terminó por los botones (por ejemplo,
     * se cerró la app desde recientes), se guarda lo hecho. viewModelScope ya está cancelado aquí,
     * por eso se usa el scope de la aplicación.
     */
    override fun onCleared() {
        serviceController.stop()
        if (!finishing) {
            finishing = true
            sessionToSave(completed = false)?.let { session -> appScope.launch { sessionRepository.save(session) } }
        }
    }

    private fun start() {
        if (finishing || runningSinceMs != null) return
        runningSinceMs = SystemClock.elapsedRealtime()
        _state.update { it.copy(isRunning = true) }
        tickJob = viewModelScope.launch {
            while (isActive) {
                tick()
                delay(TICK_MS)
            }
        }
    }

    private fun pause() {
        val since = runningSinceMs ?: return
        elapsedBeforePauseMs += SystemClock.elapsedRealtime() - since
        runningSinceMs = null
        tickJob?.cancel()
        _state.update { it.copy(isRunning = false) }
    }

    private fun elapsedSeconds(): Int {
        val runningMs = runningSinceMs?.let { SystemClock.elapsedRealtime() - it } ?: 0L
        return ((elapsedBeforePauseMs + runningMs) / 1000).toInt()
    }

    private fun tick() {
        if (finishing) return
        val elapsed = elapsedSeconds()
        val progress = plan.progressAt(elapsed)
        val previousPhase = _state.value.phase
        val phase = plan.phases[progress.phaseIndex]
        _state.update {
            it.copy(
                phase = phase,
                phaseIndex = progress.phaseIndex,
                secondsLeftInPhase = progress.secondsLeftInPhase,
                secondsLeftTotal = (plan.totalSeconds - elapsed).coerceAtLeast(0),
            )
        }
        when {
            progress.isFinished -> {
                feedback.vibrate()
                finish(completed = true)
            }
            phase != previousPhase -> onPhaseChanged(from = previousPhase, to = phase)
            phase.type == PhaseType.ROUND &&
                progress.secondsLeftInPhase <= WARNING_SECONDS &&
                warnedPhaseIndex != progress.phaseIndex -> warnRoundEnding(progress.phaseIndex)
        }
    }

    /** Vibra en cada cambio; la campana, solo al empezar o terminar un round. */
    private fun onPhaseChanged(from: Phase, to: Phase) {
        feedback.vibrate()
        val roundStartsOrEnds = from.type == PhaseType.ROUND || to.type == PhaseType.ROUND
        if (_state.value.soundEnabled && roundStartsOrEnds) {
            viewModelScope.launch { feedback.ringBell() }
        }
        serviceController.update(currentStatus())
    }

    /** "Quedan 10 segundos": como en el gimnasio, para apretar al final del round. */
    private fun warnRoundEnding(phaseIndex: Int) {
        warnedPhaseIndex = phaseIndex
        feedback.vibrateWarning()
        if (_state.value.soundEnabled) {
            viewModelScope.launch { feedback.beepWarning() }
        }
    }

    private fun finish(completed: Boolean) {
        if (finishing) return
        finishing = true
        pause()
        serviceController.stop()
        val session = sessionToSave(completed)
        viewModelScope.launch {
            session?.let { sessionRepository.save(it) }
            // Solo después de guardar se cierra la pantalla (al cerrarla se cancela viewModelScope).
            _state.update { it.copy(isFinished = true) }
        }
    }

    /** La sesión a guardar, o null si se abandonó antes del primer minuto (sería ruido en el historial). */
    private fun sessionToSave(completed: Boolean): Session? {
        val elapsed = elapsedSeconds()
        val minutes = if (completed) plan.totalSeconds / 60 else elapsed / 60
        if (!completed && minutes < 1) return null
        val combo = _state.value.combo
        return Session(
            date = today,
            completed = completed,
            comboName = combo?.notation ?: TrainingDay.ActiveRest.activities.first(),
            totalPunches = (combo?.punchCount ?: 0) * plan.progressAt(elapsed).completedRounds,
            durationMinutes = minutes,
        )
    }

    /** Lo que enseña la notificación fija: la fase y, si el timer corre, cuándo acaba. */
    private fun currentStatus(): TimerStatus {
        val state = _state.value
        return TimerStatus(
            phaseTitle = state.phase.type.title,
            round = state.phase.round,
            totalRounds = state.totalRounds,
            comboNotation = state.combo?.notation,
            phaseEndsAtMillis = if (state.isRunning) clock.millis() + state.secondsLeftInPhase * 1000L else null,
        )
    }

    private companion object {
        const val TICK_MS = 250L
        const val WARNING_SECONDS = 10
    }
}
