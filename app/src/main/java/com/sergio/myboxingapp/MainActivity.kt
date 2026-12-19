package com.sergio.myboxingapp

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.lifecycleScope
import androidx.work.WorkManager
import com.sergio.myboxingapp.navigation.MyBoxingNavHost
import com.sergio.myboxingapp.notifications.NotificationPermissionRequest
import com.sergio.myboxingapp.notifications.ReminderScheduler
import com.sergio.myboxingapp.ui.theme.MyBoxingTheme
import com.sergio.myboxingapp.video.LocalVideoPlayerFactory
import com.sergio.myboxingapp.video.VideoPlayerFactory
import com.sergio.myboxingapp.video.VideoPrefetchWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/** @AndroidEntryPoint: Hilt rellena los @Inject de esta Activity y de sus ViewModels. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var videoPlayerFactory: VideoPlayerFactory

    @Inject
    lateinit var reminderScheduler: ReminderScheduler

    @Inject
    lateinit var workManager: WorkManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Fondo siempre oscuro: iconos claros en las barras del sistema, aunque el móvil esté en modo claro.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        // Si el recordatorio ya está programado no hace nada; si no, lo programa.
        lifecycleScope.launch { reminderScheduler.ensureScheduled() }
        // Los vídeos se descargan solos con Wi-Fi (KEEP: si ya está programado, no lo duplica).
        VideoPrefetchWorker.schedule(workManager)

        setContent {
            MyBoxingTheme {
                CompositionLocalProvider(LocalVideoPlayerFactory provides videoPlayerFactory) {
                    NotificationPermissionRequest()
                    MyBoxingNavHost()
                }
            }
        }
    }
}
