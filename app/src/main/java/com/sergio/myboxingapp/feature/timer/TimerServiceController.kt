package com.sergio.myboxingapp.feature.timer

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sergio.myboxingapp.notifications.canPostNotifications
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Arranca, actualiza y para el TimerService. El ViewModel habla con esta clase y no con el
 * servicio directamente: así no necesita un Context y se puede sustituir en un test.
 */
@Singleton
class TimerServiceController @Inject constructor(@ApplicationContext private val context: Context) {

    private var isRunning = false

    fun start(status: TimerStatus) {
        // Desde Android 12 no se puede arrancar un servicio en primer plano con la app en segundo plano.
        // Aquí siempre se arranca desde la pantalla del timer, pero si fallara el timer sigue sin él.
        isRunning = runCatching {
            ContextCompat.startForegroundService(context, status.writeTo(Intent(context, TimerService::class.java)))
        }.isSuccess
    }

    /** Cambia el texto de la notificación fija publicándola otra vez con el mismo id. */
    // El permiso se comprueba en canPostNotifications(); lint no ve dentro de esa función.
    @SuppressLint("MissingPermission")
    fun update(status: TimerStatus) {
        if (!isRunning || !context.canPostNotifications()) return
        NotificationManagerCompat.from(context)
            .notify(TimerNotifications.NOTIFICATION_ID, TimerNotifications.build(context, status))
    }

    fun stop() {
        if (!isRunning) return
        isRunning = false
        context.stopService(Intent(context, TimerService::class.java))
    }
}
