package com.sergio.myboxingapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert
    suspend fun insert(session: SessionEntity): Long

    /** Varias filas en una sola transacción: o entran todas o ninguna. */
    @Insert
    suspend fun insertAll(sessions: List<SessionEntity>)

    /** Un Flow de Room vuelve a emitir solo cada vez que cambia la tabla. */
    @Query("SELECT * FROM sessions ORDER BY date DESC, id DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    /** Lectura única (sin Flow), para exportar o comparar al importar. */
    @Query("SELECT * FROM sessions ORDER BY date ASC, id ASC")
    suspend fun getAll(): List<SessionEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM sessions WHERE date = :date AND completed = 1)")
    suspend fun hasCompletedOn(date: String): Boolean

    /** Borra la última sesión completada de [date]. Devuelve cuántas filas borró (0 o 1). */
    @Query(
        """
        DELETE FROM sessions WHERE id = (
            SELECT id FROM sessions WHERE date = :date AND completed = 1 ORDER BY id DESC LIMIT 1
        )
        """,
    )
    suspend fun deleteLatestCompletedOn(date: String): Int

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}
