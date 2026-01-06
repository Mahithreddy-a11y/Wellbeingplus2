package com.example.wellbeingplus.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WellnessEntryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: WellnessEntry)

    @Query("SELECT * FROM entries ORDER BY date DESC")
    fun getAllEntries(): Flow<List<WellnessEntry>>

    @Query("DELETE FROM entries")
    suspend fun deleteAllEntries()

    @Query("UPDATE entries SET challengeDone = :done WHERE id = :entryId")
    suspend fun setChallengeDone(entryId: Long, done: Boolean)
}
