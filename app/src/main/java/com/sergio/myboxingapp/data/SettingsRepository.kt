package com.sergio.myboxingapp.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.sergio.myboxingapp.domain.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

/** Los ajustes del usuario, guardados en DataStore. Comparte archivo con la combo del día. */
@Singleton
class SettingsRepository @Inject constructor(private val dataStore: DataStore<Preferences>) {

    val settings: Flow<UserSettings> = dataStore.data
        .map { prefs ->
            val defaultTime = UserSettings.DEFAULT_REMINDER_TIME
            UserSettings(
                reminderEnabled = prefs[REMINDER_ENABLED] ?: true,
                reminderTime = LocalTime.of(prefs[REMINDER_HOUR] ?: defaultTime.hour, prefs[REMINDER_MINUTE] ?: defaultTime.minute),
                bellEnabled = prefs[BELL_ENABLED] ?: true,
                weeklyGoal = prefs[WEEKLY_GOAL] ?: UserSettings.DEFAULT_WEEKLY_GOAL,
            )
        }
        // DataStore emite con cualquier cambio del archivo (también la combo): solo nos interesan los ajustes.
        .distinctUntilChanged()

    suspend fun current(): UserSettings = settings.first()

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTime(time: LocalTime) {
        dataStore.edit {
            it[REMINDER_HOUR] = time.hour
            it[REMINDER_MINUTE] = time.minute
        }
    }

    suspend fun setBellEnabled(enabled: Boolean) {
        dataStore.edit { it[BELL_ENABLED] = enabled }
    }

    suspend fun setWeeklyGoal(goal: Int) {
        dataStore.edit { it[WEEKLY_GOAL] = goal.coerceIn(UserSettings.WEEKLY_GOAL_RANGE) }
    }

    private companion object {
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        // Las mismas claves que ya usaba el recordatorio: la hora guardada no se pierde.
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val BELL_ENABLED = booleanPreferencesKey("bell_enabled")
        val WEEKLY_GOAL = intPreferencesKey("weekly_goal")
    }
}
