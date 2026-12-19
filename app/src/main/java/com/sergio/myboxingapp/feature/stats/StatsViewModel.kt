package com.sergio.myboxingapp.feature.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergio.myboxingapp.data.SessionRepository
import com.sergio.myboxingapp.domain.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val clock: Clock,
) : ViewModel() {

    /** El mes que se ve en el calendario. Empieza en el actual. */
    private val selectedMonth = MutableStateFlow(YearMonth.now(clock))

    val state: StateFlow<StatsState> =
        combine(sessionRepository.sessions, selectedMonth) { sessions, month ->
            statsStateOf(sessions, month, LocalDate.now(clock))
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsState(),
        )

    fun previousMonth() = selectedMonth.update { it.minusMonths(1) }

    fun nextMonth() = selectedMonth.update { month ->
        if (month < YearMonth.now(clock)) month.plusMonths(1) else month
    }

    fun deleteSession(session: Session) {
        viewModelScope.launch { sessionRepository.delete(session) }
    }

    fun restoreSession(session: Session) {
        viewModelScope.launch { sessionRepository.restore(session) }
    }
}
