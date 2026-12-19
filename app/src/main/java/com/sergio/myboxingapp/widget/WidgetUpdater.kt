package com.sergio.myboxingapp.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.glance.appwidget.updateAll
import com.sergio.myboxingapp.data.SessionRepository
import com.sergio.myboxingapp.di.ApplicationScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repinta el widget cuando cambia algo que enseña: las sesiones (racha, "hecho hoy") o la combo
 * del día (DataStore). Además, el sistema lo refresca cada hora (training_widget_info.xml) para
 * que a medianoche cambie de día aunque no se abra la app.
 */
@Singleton
class WidgetUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionRepository: SessionRepository,
    private val dataStore: DataStore<Preferences>,
    @param:ApplicationScope private val scope: CoroutineScope,
) {

    fun start() {
        scope.launch {
            // DataStore solo emite si su contenido cambia de verdad, así que esto no entra en bucle
            // aunque el widget, al pintarse, guarde la combo del día.
            combine(sessionRepository.sessions, dataStore.data) { _, _ -> }
                .collectLatest { TrainingWidget().updateAll(context) }
        }
    }
}
