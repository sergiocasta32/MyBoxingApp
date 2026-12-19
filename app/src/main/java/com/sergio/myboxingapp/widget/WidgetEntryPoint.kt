package com.sergio.myboxingapp.widget

import com.sergio.myboxingapp.data.ComboRepository
import com.sergio.myboxingapp.data.SessionRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

/**
 * El widget no lo crea Hilt (lo crea el sistema), así que no puede recibir nada por constructor.
 * Un @EntryPoint es la "puerta trasera" para pedirle a Hilt las dependencias a mano.
 */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun comboRepository(): ComboRepository
    fun sessionRepository(): SessionRepository
    fun clock(): Clock
}
