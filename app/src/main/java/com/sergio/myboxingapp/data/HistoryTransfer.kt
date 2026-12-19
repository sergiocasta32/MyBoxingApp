package com.sergio.myboxingapp.data

import android.content.Context
import android.net.Uri
import com.sergio.myboxingapp.domain.SessionCsv
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Resultado de exportar o importar el historial, para enseñarlo en Ajustes. */
sealed interface TransferResult {
    data class Exported(val count: Int) : TransferResult
    data class Imported(val count: Int) : TransferResult
    data object Failed : TransferResult
}

/**
 * Lee y escribe el historial en un archivo que elige el usuario (Storage Access Framework):
 * la app no necesita permisos de almacenamiento, solo recibe una Uri con acceso a ese archivo.
 */
@Singleton
class HistoryTransfer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionRepository: SessionRepository,
) {

    suspend fun export(uri: Uri): TransferResult = safely {
        val sessions = sessionRepository.getAll()
        val output = context.contentResolver.openOutputStream(uri) ?: return@safely TransferResult.Failed
        output.bufferedWriter().use { it.write(SessionCsv.encode(sessions)) }
        TransferResult.Exported(sessions.size)
    }

    suspend fun import(uri: Uri): TransferResult = safely {
        val input = context.contentResolver.openInputStream(uri) ?: return@safely TransferResult.Failed
        val text = input.bufferedReader().use { it.readText() }
        TransferResult.Imported(sessionRepository.importSessions(SessionCsv.decode(text)))
    }

    /** Archivos: siempre fuera del hilo principal (Dispatchers.IO) y sin dejar que un error cierre la app. */
    private suspend fun safely(block: suspend () -> TransferResult): TransferResult = withContext(Dispatchers.IO) {
        try {
            block()
        } catch (e: CancellationException) {
            // Una cancelación no es un error: hay que dejarla pasar para que la corrutina pare de verdad.
            throw e
        } catch (e: Exception) {
            TransferResult.Failed
        }
    }
}
