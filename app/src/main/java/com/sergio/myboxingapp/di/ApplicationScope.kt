package com.sergio.myboxingapp.di

import javax.inject.Qualifier

/**
 * Marca el CoroutineScope que vive tanto como la app. Sirve para trabajo que no debe cancelarse
 * al cerrar una pantalla (por ejemplo, guardar la sesión si se cierra la app desde recientes).
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
