package com.sergio.myboxingapp.feature.timer

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.VibrationEffect
import android.os.Vibrator
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject

/** Vibración y sonido del timer. Usa el Context de la aplicación: nunca el de una Activity. */
class TimerFeedback @Inject constructor(@ApplicationContext private val context: Context) {

    private val vibrator: Vibrator? = context.getSystemService(Vibrator::class.java)

    /** Cambio de fase: una vibración larga. */
    fun vibrate() {
        vibrator?.vibrate(VibrationEffect.createOneShot(VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    /** Quedan 10 segundos de round: dos vibraciones cortas, para distinguirlo del cambio de fase. */
    fun vibrateWarning() {
        // Patrón: espera 0 ms, vibra 120, para 100, vibra 120. -1 = no repetir.
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 120, 100, 120), -1))
    }

    /**
     * Pitido de "campana" con el generador de tonos del sistema (no necesita archivo de audio).
     * suspend: espera a que acabe el tono para liberar el generador.
     */
    suspend fun ringBell() = playTone(ToneGenerator.TONE_PROP_BEEP2, BELL_MS)

    /** Pitido corto del aviso de 10 segundos. */
    suspend fun beepWarning() = playTone(ToneGenerator.TONE_PROP_BEEP, WARNING_BEEP_MS)

    private suspend fun playTone(toneType: Int, durationMs: Int) {
        // ToneGenerator puede fallar si el audio del sistema no está disponible: entonces no suena y ya.
        val tone = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, TONE_VOLUME) }.getOrNull() ?: return
        try {
            tone.startTone(toneType, durationMs)
            delay(durationMs.toLong())
        } finally {
            tone.release()
        }
    }

    private companion object {
        const val VIBRATION_MS = 500L
        const val BELL_MS = 600
        const val WARNING_BEEP_MS = 200
        const val TONE_VOLUME = 100
    }
}
