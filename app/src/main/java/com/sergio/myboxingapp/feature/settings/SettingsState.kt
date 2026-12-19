package com.sergio.myboxingapp.feature.settings

import com.sergio.myboxingapp.data.TransferResult
import com.sergio.myboxingapp.domain.UserSettings

data class SettingsState(
    val isLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    /** Resultado de la última exportación o importación; null si no se ha hecho ninguna. */
    val transferResult: TransferResult? = null,
)
