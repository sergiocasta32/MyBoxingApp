package com.sergio.myboxingapp.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sergio.myboxingapp.R

/** Canal y notificación del recordatorio diario. */
object ReminderNotifications {

    private const val CHANNEL_ID = "daily_reminder"
    private const val NOTIFICATION_ID = 1

    /** Desde Android 8 toda notificación necesita un canal. Crearlo dos veces no hace nada. */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    // El permiso se comprueba en canPostNotifications(); lint no ve dentro de esa función.
    @SuppressLint("MissingPermission")
    fun show(context: Context, text: String) {
        if (!context.canPostNotifications()) return
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.app_name))
            .setContentText(text)
            .setContentIntent(openAppPendingIntent(context))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
