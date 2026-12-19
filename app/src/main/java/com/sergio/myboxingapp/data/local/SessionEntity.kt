package com.sergio.myboxingapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla "sessions". La fecha va como texto "yyyy-MM-dd". */
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val completed: Boolean,
    val comboName: String,
    val totalPunches: Int,
    val durationMinutes: Int,
)
