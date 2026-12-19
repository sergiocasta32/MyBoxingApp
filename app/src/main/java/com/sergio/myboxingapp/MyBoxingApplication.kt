package com.sergio.myboxingapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.sergio.myboxingapp.feature.timer.TimerNotifications
import com.sergio.myboxingapp.notifications.ReminderNotifications
import com.sergio.myboxingapp.widget.WidgetUpdater
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * @HiltAndroidApp arranca Hilt: genera el contenedor de dependencias de toda la app.
 * Configuration.Provider le dice a WorkManager que cree los workers con Hilt (así pueden
 * recibir repositorios por constructor).
 */
@HiltAndroidApp
class MyBoxingApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var widgetUpdater: WidgetUpdater

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        // Hilt rellena los @Inject dentro de super.onCreate(): antes de esta línea aún no existen.
        super.onCreate()
        ReminderNotifications.createChannel(this)
        TimerNotifications.createChannel(this)
        widgetUpdater.start()
    }
}
