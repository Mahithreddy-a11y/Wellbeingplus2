package com.example.wellbeingplus.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "entries")
data class WellnessEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,
    val mood: Int,
    val sleepHours: Float,
    val notes: String,
    val challengeDone: Boolean = false
)
