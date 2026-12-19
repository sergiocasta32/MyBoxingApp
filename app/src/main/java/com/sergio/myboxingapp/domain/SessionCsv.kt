package com.sergio.myboxingapp.domain

import java.time.LocalDate

/**
 * Convierte el historial a CSV y al revés, para exportarlo e importarlo.
 * Es una función pura (texto entra, texto sale): no sabe nada de archivos ni de Android.
 */
object SessionCsv {

    private const val HEADER = "date,completed,comboName,totalPunches,durationMinutes"
    private const val COLUMNS = 5

    fun encode(sessions: List<Session>): String = buildString {
        appendLine(HEADER)
        sessions.forEach { session ->
            val fields = listOf(
                session.date.toString(),
                session.completed.toString(),
                escape(session.comboName),
                session.totalPunches.toString(),
                session.durationMinutes.toString(),
            )
            appendLine(fields.joinToString(","))
        }
    }

    /** Las líneas que no se entienden se ignoran: un archivo a medio editar no debe romper la importación. */
    fun decode(text: String): List<Session> =
        text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && it != HEADER }
            .mapNotNull(::parseLine)
            .toList()

    private fun parseLine(line: String): Session? {
        val fields = split(line)
        if (fields.size != COLUMNS) return null
        return try {
            Session(
                date = LocalDate.parse(fields[0]),
                completed = fields[1].toBooleanStrict(),
                comboName = fields[2],
                totalPunches = fields[3].toInt(),
                durationMinutes = fields[4].toInt(),
            )
        } catch (e: RuntimeException) {
            // Fecha o número mal escritos: DateTimeParseException o NumberFormatException.
            null
        }
    }

    /** Si el texto lleva comas o comillas, va entre comillas (y las comillas se duplican). */
    private fun escape(value: String): String =
        if (value.contains(',') || value.contains('"')) "\"" + value.replace("\"", "\"\"") + "\"" else value

    private fun split(line: String): List<String> {
        val fields = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val char = line[i]
            when {
                char == '"' && inQuotes && line.getOrNull(i + 1) == '"' -> {
                    current.append('"')
                    i++
                }
                char == '"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    fields += current.toString()
                    current.clear()
                }
                else -> current.append(char)
            }
            i++
        }
        fields += current.toString()
        return fields
    }
}
