package com.sergio.myboxingapp.video

import android.content.Context
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.hilt.work.HiltWorker
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.CacheWriter
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sergio.myboxingapp.domain.Move
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Duration

/**
 * Descarga a la caché los vídeos de todos los golpes cuando hay Wi-Fi, para que en la app se
 * abran al instante y no gasten datos móviles. CacheWriter se salta lo que ya está guardado.
 */
@HiltWorker
class VideoPrefetchWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val playerFactory: VideoPlayerFactory,
) : CoroutineWorker(context, params) {

    @OptIn(UnstableApi::class)
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val failures = Move.entries.map { it.videoUrl }.distinct().count { url ->
            try {
                CacheWriter(playerFactory.createCacheDataSource(), DataSpec(url.toUri()), null, null).cache()
                false
            } catch (e: IOException) {
                true
            }
        }
        // Si alguno falló (por ejemplo, se cortó el Wi-Fi), WorkManager lo reintentará más tarde.
        if (failures == 0) Result.success() else Result.retry()
    }

    companion object {
        private const val WORK_NAME = "video_prefetch"

        /** Una vez al día, solo con Wi-Fi (red sin límite de datos) y con batería suficiente. */
        fun schedule(workManager: WorkManager) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.UNMETERED)
                .setRequiresBatteryNotLow(true)
                .build()
            val request = PeriodicWorkRequestBuilder<VideoPrefetchWorker>(Duration.ofDays(1))
                .setConstraints(constraints)
                .build()
            workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
