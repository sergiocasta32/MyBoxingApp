package com.sergio.myboxingapp.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.sergio.myboxingapp.domain.Combo
import com.sergio.myboxingapp.domain.ComboCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.time.LocalDate

/**
 * Prueba la regla "no repetir combo dos días seguidos" con un DataStore de verdad,
 * guardado en una carpeta temporal que JUnit borra al acabar cada test.
 */
class ComboRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var dataStoreScope: CoroutineScope
    private lateinit var repository: ComboRepository

    /** 14 de diciembre de 2026, lunes (nivel 1). */
    private val monday = LocalDate.of(2026, 12, 14)

    @Before
    fun setUp() {
        dataStoreScope = CoroutineScope(Dispatchers.IO + Job())
        val dataStore = PreferenceDataStoreFactory.create(scope = dataStoreScope) {
            File(tempFolder.root, "test.preferences_pb")
        }
        repository = ComboRepository(dataStore)
    }

    @After
    fun tearDown() {
        dataStoreScope.cancel()
    }

    @Test
    fun `the same day always returns the same combo`() = runTest {
        val first = repository.ensureTodayCombo(monday)
        repeat(5) { assertEquals(first, repository.ensureTodayCombo(monday)) }
    }

    @Test
    fun `the combo belongs to the level of the day`() = runTest {
        val combo = repository.ensureTodayCombo(monday).combo
        assertTrue(combo in ComboCatalog.level(1).combos)
    }

    @Test
    fun `a combo is never repeated two days in a row`() = runTest {
        var yesterday: Combo? = null
        // 8 semanas seguidas, sábados (15 combos) y domingos (sin combo) incluidos.
        repeat(56) { offset ->
            val combo = repository.ensureTodayCombo(monday.plusDays(offset.toLong())).combo
            if (combo != null && yesterday != null) assertNotEquals(yesterday, combo)
            yesterday = combo
        }
    }

    @Test
    fun `skipping gives a different combo of the same level`() = runTest {
        val before = repository.ensureTodayCombo(monday).combo
        repository.skipCombo(monday)
        val after = repository.ensureTodayCombo(monday).combo
        assertNotEquals(before, after)
        assertTrue(after in ComboCatalog.level(1).combos)
    }

    @Test
    fun `sunday has no combo`() = runTest {
        assertNull(repository.ensureTodayCombo(monday.plusDays(6)).combo)
    }
}
