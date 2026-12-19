package com.sergio.myboxingapp.di

import android.content.Context
import androidx.annotation.OptIn
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.room.Room
import androidx.work.WorkManager
import com.sergio.myboxingapp.data.local.AppDatabase
import com.sergio.myboxingapp.data.local.SessionDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.time.Clock
import javax.inject.Singleton

/**
 * Recetas para las clases que Hilt no sabe construir solo (no son nuestras o necesitan
 * configuración). @Singleton: una sola instancia para toda la app.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "myboxingapp.db").build()

    @Provides
    fun provideSessionDao(database: AppDatabase): SessionDao = database.sessionDao()

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("user_preferences") }

    /** La hora "de verdad". Se inyecta para poder usar una hora fija en los tests. */
    @Provides
    fun provideClock(): Clock = Clock.systemDefaultZone()

    /** SupervisorJob: si una tarea falla, las demás siguen. */
    @Provides
    @Singleton
    @ApplicationScope
    fun provideApplicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager = WorkManager.getInstance(context)

    /**
     * Caché en disco de los vídeos de técnica (máx. 100 MB, borra los menos usados).
     * Caben todos los vídeos (unos 4-5 MB cada uno), también al precargarlos con Wi-Fi.
     * Tiene que ser única: dos SimpleCache sobre la misma carpeta lanzan una excepción.
     */
    @OptIn(UnstableApi::class)
    @Provides
    @Singleton
    fun provideVideoCache(@ApplicationContext context: Context): SimpleCache = SimpleCache(
        File(context.cacheDir, "technique_videos"),
        LeastRecentlyUsedCacheEvictor(VIDEO_CACHE_BYTES),
        StandaloneDatabaseProvider(context),
    )

    private const val VIDEO_CACHE_BYTES = 100L * 1024 * 1024
}
