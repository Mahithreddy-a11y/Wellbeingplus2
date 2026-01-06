package com.example.wellbeingplus.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
@Database(
    entities = [WellnessEntry::class],
    version = 2,
    exportSchema = false
)
abstract class WellBeingDatabase : RoomDatabase() {
    abstract fun wellnessEntryDao(): WellnessEntryDao
}
