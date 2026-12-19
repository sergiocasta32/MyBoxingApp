package com.sergio.myboxingapp.feature.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.sergio.myboxingapp.R
import com.sergio.myboxingapp.notifications.openAppPendingIntent

/** Lo que muestra la notificación fija del timer. [phaseEndsAtMillis] es null en pausa. */
data class TimerStatus(
    val phaseTitle: String,
    val round: Int?,
    val totalRounds: Int,
    val comboNotation: String?,
    val phaseEndsAtMillis: Long?,
) {
    fun writeTo(intent: Intent): Intent = intent
        .putExtra(EXTRA_PHASE, phaseTitle)
        .putExtra(EXTRA_ROUND, round ?: NONE)
        .putExtra(EXTRA_TOTAL_ROUNDS, totalRounds)
        .putExtra(EXTRA_COMBO, comboNotation)
        .putExtra(EXTRA_ENDS_AT, phaseEndsAtMillis ?: NONE.toLong())

    companion object {
        private const val EXTRA_PHASE = "phase"
        private const val EXTRA_ROUND = "round"
        private const val EXTRA_TOTAL_ROUNDS = "total_rounds"
        private const val EXTRA_COMBO = "combo"
        private const val EXTRA_ENDS_AT = "ends_at"
        private const val NONE = -1

        fun readFrom(intent: Intent): TimerStatus? {
            val phase = intent.getStringExtra(EXTRA_PHASE) ?: return null
            return TimerStatus(
                phaseTitle = phase,
                round = intent.getIntExtra(EXTRA_ROUND, NONE).takeIf { it != NONE },
                totalRounds = intent.getIntExtra(EXTRA_TOTAL_ROUNDS, 0),
                comboNotation = intent.getStringExtra(EXTRA_COMBO),
                phaseEndsAtMillis = intent.getLongExtra(EXTRA_ENDS_AT, NONE.toLong()).takeIf { it != NONE.toLong() },
            )
        }
    }
}

/** Canal y notificación fija ("Sesión en curso") mientras el timer está abierto. */
object TimerNotifications {

    const val NOTIFICATION_ID = 2
    private const val CHANNEL_ID = "training_session"

    /** Importancia baja: se ve en la barra, pero no suena ni vibra (de eso ya se encarga el timer). */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.timer_channel_name),
            NotificationManager.IMPORTANCE_LOW,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun build(context: Context, status: TimerStatus): Notification {
        val title = status.round
            ?.let { context.getString(R.string.timer_notification_round, it, status.totalRounds, status.phaseTitle) }
            ?: status.phaseTitle
        val text = when {
            status.phaseEndsAtMillis == null -> context.getString(R.string.timer_notification_paused)
            status.comboNotation != null -> status.comboNotation
            else -> context.getString(R.string.timer_notification_running)
        }
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppPendingIntent(context))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        // Cuenta atrás que el propio sistema actualiza cada segundo: no hay que renotificar.
        status.phaseEndsAtMillis?.let { endsAt ->
            builder.setWhen(endsAt).setShowWhen(true).setUsesChronometer(true).setChronometerCountDown(true)
        } ?: builder.setShowWhen(false)
        return builder.build()
    }
}
