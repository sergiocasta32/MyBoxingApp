package com.sergio.myboxingapp.notifications

import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.sergio.myboxingapp.data.SettingsRepository
import java.time.Clock
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Programa el recordatorio diario con WorkManager.
 *
 * No usa un trabajo periódico de 24 h: ese intervalo es fijo y, con el cambio de hora de marzo
 * y octubre, el aviso pasaría a llegar una hora antes o después. En su lugar, cada aviso
 * programa el siguiente calculando cuánto falta para la hora elegida en el reloj del móvil.
 */
@Singleton
class ReminderScheduler @Inject constructor(
    private val workManager: WorkManager,
    private val settingsRepository: SettingsRepository,
    private val clock: Clock,
) {

    /** Al abrir la app. KEEP: si ya hay un aviso programado, se deja como está. */
    suspend fun ensureScheduled() {
        // El recordatorio periódico de versiones anteriores de la app ya no se usa.
        workManager.cancelUniqueWork(LEGACY_PERIODIC_WORK)
        enqueue(ExistingWorkPolicy.KEEP)
    }

    /** Tras cambiar la hora o activar/desactivar el aviso en Ajustes: se reprograma desde cero. */
    suspend fun reschedule() = enqueue(ExistingWorkPolicy.REPLACE)

    /**
     * Lo llama el propio worker al terminar. APPEND_OR_REPLACE encola el aviso de mañana detrás
     * del que se está ejecutando (REPLACE cancelaría al worker que lo pide).
     */
    suspend fun scheduleNextFromWorker() = enqueue(ExistingWorkPolicy.APPEND_OR_REPLACE)

    private suspend fun enqueue(policy: ExistingWorkPolicy) {
        val settings = settingsRepository.current()
        if (!settings.reminderEnabled) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val request = OneTimeWorkRequestBuilder<DailyReminderWorker>()
            .setInitialDelay(delayUntilNext(settings.reminderTime, ZonedDateTime.now(clock)))
            .build()
        workManager.enqueueUniqueWork(WORK_NAME, policy, request)
    }

    companion object {
        private const val WORK_NAME = "daily_reminder_once"
        private const val LEGACY_PERIODIC_WORK = "daily_reminder"

        /**
         * Cuánto falta hasta la próxima vez que el reloj marque [time] (hoy o mañana).
         * Con ZonedDateTime la cuenta incluye el cambio de hora: esa noche dura 23 o 25 horas.
         */
        fun delayUntilNext(time: LocalTime, now: ZonedDateTime): Duration {
            var next = now.toLocalDate().atTime(time).atZone(now.zone)
            if (!next.isAfter(now)) next = now.toLocalDate().plusDays(1).atTime(time).atZone(now.zone)
            return Duration.between(now, next)
        }
    }
}
