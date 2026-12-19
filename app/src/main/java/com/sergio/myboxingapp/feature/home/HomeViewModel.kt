package com.sergio.myboxingapp.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergio.myboxingapp.data.ComboRepository
import com.sergio.myboxingapp.data.SessionRepository
import com.sergio.myboxingapp.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDateTime
import javax.inject.Inject

/** @HiltViewModel + @Inject constructor: Hilt crea el ViewModel con sus repositorios. */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val comboRepository: ComboRepository,
    settingsRepository: SettingsRepository,
    private val clock: Clock,
) : ViewModel() {

    /** La hora "actual" de la pantalla. Se refresca al volver a ella (refresh). */
    private val now = MutableStateFlow(LocalDateTime.now(clock))

    /** Si cambia el día (app abierta a medianoche), flatMapLatest pasa a la combo del día nuevo. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val dailyCombo = now
        .map { it.toLocalDate() }
        .distinctUntilChanged()
        .flatMapLatest { today -> comboRepository.observeDailyCombo(today) }

    val state: StateFlow<HomeState> =
        combine(now, sessionRepository.sessions, dailyCombo, settingsRepository.settings) { time, sessions, combo, settings ->
            homeStateOf(time, sessions, combo, settings.weeklyGoal)
        }
            .stateIn(
                scope = viewModelScope,
                // Sigue vivo 5 s sin pantalla: al girar el móvil no se rehace todo.
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HomeState(),
            )

    fun refresh() {
        now.value = LocalDateTime.now(clock)
    }

    fun skipCombo() {
        viewModelScope.launch { comboRepository.skipCombo(now.value.toLocalDate()) }
    }

    fun undoToday() {
        viewModelScope.launch { sessionRepository.undoLastCompleted(now.value.toLocalDate()) }
    }
}
