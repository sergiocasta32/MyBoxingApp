package com.sergio.myboxingapp.feature.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergio.myboxingapp.data.HistoryTransfer
import com.sergio.myboxingapp.data.SettingsRepository
import com.sergio.myboxingapp.data.TransferResult
import com.sergio.myboxingapp.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    private val historyTransfer: HistoryTransfer,
) : ViewModel() {

    private val transferResult = MutableStateFlow<TransferResult?>(null)

    val state: StateFlow<SettingsState> =
        combine(settingsRepository.settings, transferResult) { settings, result ->
            SettingsState(isLoading = false, settings = settings, transferResult = result)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsState(),
        )

    /** Al activar, desactivar o cambiar la hora, el recordatorio se vuelve a programar. */
    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setReminderEnabled(enabled)
            reminderScheduler.reschedule()
        }
    }

    fun setReminderTime(time: LocalTime) {
        viewModelScope.launch {
            settingsRepository.setReminderTime(time)
            reminderScheduler.reschedule()
        }
    }

    fun setBellEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setBellEnabled(enabled) }
    }

    fun changeWeeklyGoal(delta: Int) {
        viewModelScope.launch {
            settingsRepository.setWeeklyGoal(state.value.settings.weeklyGoal + delta)
        }
    }

    fun exportHistory(uri: Uri) {
        viewModelScope.launch { transferResult.value = historyTransfer.export(uri) }
    }

    fun importHistory(uri: Uri) {
        viewModelScope.launch { transferResult.value = historyTransfer.import(uri) }
    }
}
