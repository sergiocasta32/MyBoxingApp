package com.sergio.myboxingapp.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.data.ComboRepository
import com.sergio.myboxingapp.data.SessionRepository
import com.sergio.myboxingapp.data.SettingsRepository
import com.sergio.myboxingapp.domain.TrainingDay
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Clock
import java.time.LocalDate

/**
 * Trabajo que WorkManager ejecuta una vez al día: avisa de la combo de hoy y programa el de mañana.
 * @AssistedInject: Context y WorkerParameters los pone WorkManager; el resto, Hilt.
 */
@HiltWorker
class DailyReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val comboRepository: ComboRepository,
    private val sessionRepository: SessionRepository,
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    private val clock: Clock,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now(clock)
        // Si ya entrenaste hoy (por ejemplo a primera hora), el aviso sobra.
        val shouldNotify = settingsRepository.current().reminderEnabled && !sessionRepository.hasCompletedOn(today)
        if (shouldNotify) {
            val daily = comboRepository.ensureTodayCombo(today)
            val todayPlan = daily.combo?.let { "${it.notation} (${it.names})" }
                ?: TrainingDay.ActiveRest.activities.first()
            ReminderNotifications.show(applicationContext, applicationContext.getString(R.string.reminder_text, todayPlan))
        }
        reminderScheduler.scheduleNextFromWorker()
        return Result.success()
    }
}
