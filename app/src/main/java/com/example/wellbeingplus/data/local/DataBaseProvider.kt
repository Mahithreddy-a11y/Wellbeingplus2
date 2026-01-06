package com.example.wellbeingplus.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var dbInstance: WellBeingDatabase? = null

    fun provideDatabase(context: Context): WellBeingDatabase {
        return dbInstance ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                WellBeingDatabase::class.java,
                "wellbeing_db"
            )
                .fallbackToDestructiveMigration()
                .build()

            dbInstance = instance
            instance
        }
    }
}
