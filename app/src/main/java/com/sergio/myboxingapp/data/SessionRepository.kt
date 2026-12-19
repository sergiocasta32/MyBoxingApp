package com.sergio.myboxingapp.data

import com.sergio.myboxingapp.data.local.SessionDao
import com.sergio.myboxingapp.data.local.SessionEntity
import com.sergio.myboxingapp.domain.Session
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Única puerta a las sesiones guardadas. Los ViewModels no saben que existe Room:
 * reciben objetos [Session] con LocalDate en vez de filas con fechas en texto.
 */
@Singleton
class SessionRepository @Inject constructor(private val dao: SessionDao) {

    val sessions: Flow<List<Session>> = dao.observeAll().map { rows -> rows.map { it.toSession() } }

    suspend fun save(session: Session) {
        dao.insert(session.toEntity())
    }

    /** Botón deshacer: quita la última sesión completada de ese día. */
    suspend fun undoLastCompleted(date: LocalDate): Boolean = dao.deleteLatestCompletedOn(date.toString()) > 0

    /** Borrar una sesión del historial (se puede deshacer con [restore]). */
    suspend fun delete(session: Session) {
        dao.deleteById(session.id)
    }

    /**
     * Deshace un borrado: vuelve a guardar la sesión. Con id nuevo (0 = que Room lo genere): así la
     * lista la trata como una fila nueva y no reutiliza el estado "deslizada" de la que se borró.
     */
    suspend fun restore(session: Session) {
        dao.insert(session.copy(id = 0).toEntity())
    }

    /** ¿Hay alguna sesión completada ese día? (el recordatorio no avisa si ya entrenaste). */
    suspend fun hasCompletedOn(date: LocalDate): Boolean = dao.hasCompletedOn(date.toString())

    suspend fun getAll(): List<Session> = dao.getAll().map { it.toSession() }

    /**
     * Añade las sesiones importadas que no estén ya guardadas, para que importar dos veces
     * el mismo archivo no duplique el historial. Devuelve cuántas ha añadido.
     */
    suspend fun importSessions(sessions: List<Session>): Int {
        // El id no cuenta al comparar: el del archivo y el de la base de datos no tienen relación.
        val existing = dao.getAll().map { it.toSession().copy(id = 0) }.toSet()
        val newOnes = sessions.map { it.copy(id = 0) }.filterNot { it in existing }
        dao.insertAll(newOnes.map { it.toEntity() })
        return newOnes.size
    }
}

private fun SessionEntity.toSession() = Session(
    id = id,
    date = LocalDate.parse(date),
    completed = completed,
    comboName = comboName,
    totalPunches = totalPunches,
    durationMinutes = durationMinutes,
)

private fun Session.toEntity() = SessionEntity(
    id = id,
    // LocalDate.toString() ya da el formato "yyyy-MM-dd".
    date = date.toString(),
    completed = completed,
    comboName = comboName,
    totalPunches = totalPunches,
    durationMinutes = durationMinutes,
)
