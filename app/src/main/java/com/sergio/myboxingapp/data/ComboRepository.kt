package com.sergio.myboxingapp.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sergio.myboxingapp.domain.Combo
import com.sergio.myboxingapp.domain.ComboCatalog
import com.sergio.myboxingapp.domain.DailyCombo
import com.sergio.myboxingapp.domain.TrainingDay
import com.sergio.myboxingapp.domain.pickCombo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Decide la combo del día y la recuerda en DataStore, para que sea la misma toda la jornada
 * (en la pantalla principal, en el timer y en la notificación) y no se repita al día siguiente.
 */
@Singleton
class ComboRepository @Inject constructor(private val dataStore: DataStore<Preferences>) {

    /** La combo de [today]: la guardada si ya se eligió hoy, o una nueva si no. */
    suspend fun ensureTodayCombo(today: LocalDate): DailyCombo {
        val day = TrainingDay.of(today.dayOfWeek)
        val candidates = ComboCatalog.candidatesFor(day)
        if (candidates.isEmpty()) return DailyCombo(day, combo = null)

        var combo: Combo? = null
        // edit {} es una transacción: leer y escribir sin que otra llamada se cuele en medio.
        dataStore.edit { prefs ->
            val stored = prefs[COMBO_ID]?.let(ComboCatalog::byId)
            if (prefs[COMBO_DATE] == today.toString() && stored != null && stored in candidates) {
                combo = stored
            } else {
                // La combo guardada es la del último día entrenable: no se repite hoy.
                val picked = pickCombo(candidates, excluded = setOfNotNull(prefs[COMBO_ID]))
                prefs[PREVIOUS_COMBO_ID] = prefs[COMBO_ID].orEmpty()
                prefs[COMBO_DATE] = today.toString()
                prefs[COMBO_ID] = picked.id
                combo = picked
            }
        }
        return DailyCombo(day, combo)
    }

    /** La combo de [today] y sus cambios (al pulsar "Saltar combo" se emite la nueva). */
    fun observeDailyCombo(today: LocalDate): Flow<DailyCombo> = flow {
        val initial = ensureTodayCombo(today)
        emitAll(
            dataStore.data.map { prefs ->
                val combo = prefs[COMBO_ID]
                    ?.takeIf { prefs[COMBO_DATE] == today.toString() }
                    ?.let(ComboCatalog::byId)
                initial.copy(combo = combo ?: initial.combo)
            },
        )
    }

    /** "Saltar combo": otra del mismo nivel, distinta de la actual y de la del día anterior. */
    suspend fun skipCombo(today: LocalDate) {
        val candidates = ComboCatalog.candidatesFor(TrainingDay.of(today.dayOfWeek))
        if (candidates.isEmpty()) return
        dataStore.edit { prefs ->
            val excluded = setOfNotNull(prefs[COMBO_ID], prefs[PREVIOUS_COMBO_ID])
            prefs[COMBO_DATE] = today.toString()
            prefs[COMBO_ID] = pickCombo(candidates, excluded).id
        }
    }

    private companion object {
        val COMBO_DATE = stringPreferencesKey("daily_combo_date")
        val COMBO_ID = stringPreferencesKey("daily_combo_id")
        val PREVIOUS_COMBO_ID = stringPreferencesKey("previous_combo_id")
    }
}
