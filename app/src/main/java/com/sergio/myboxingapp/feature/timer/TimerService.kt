package com.sergio.myboxingapp.feature.timer

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.ServiceCompat
import com.sergio.myboxingapp.R

/**
 * Servicio en primer plano mientras dura la sesión. No lleva la cuenta del tiempo (eso sigue en
 * TimerViewModel): su trabajo es que Android no cierre la app con la pantalla apagada.
 * - startForeground: notificación fija; con ella el sistema trata a la app como "en uso".
 * - WakeLock parcial: la CPU no se duerme, así la vibración del cambio de round llega a su hora.
 */
class TimerService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val status = intent?.let(TimerStatus::readFrom)
            ?: TimerStatus(getString(R.string.timer_notification_running), null, 0, null, null)
        // Hay que llamarlo en menos de 5 segundos desde startForegroundService o Android cierra la app.
        ServiceCompat.startForeground(
            this,
            TimerNotifications.NOTIFICATION_ID,
            TimerNotifications.build(this, status),
            foregroundServiceType(),
        )
        acquireWakeLock()
        // Si Android matara el proceso, no tiene sentido recrear el servicio: la sesión vivía en memoria.
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        wakeLock?.takeIf { it.isHeld }?.release()
        wakeLock = null
        super.onDestroy()
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)
            // Con límite: si algo fallara y nadie lo soltara, no se queda la batería gastándose para siempre.
            .apply { acquire(MAX_SESSION_MS) }
    }

    /** Android 14+ exige declarar el tipo de servicio; en versiones anteriores no existe. */
    private fun foregroundServiceType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0

    private companion object {
        const val WAKE_LOCK_TAG = "MyBoxingApp:timer"
        const val MAX_SESSION_MS = 60 * 60 * 1000L
    }
}
