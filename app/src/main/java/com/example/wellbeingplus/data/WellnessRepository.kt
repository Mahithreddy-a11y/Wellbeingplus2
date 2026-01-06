package com.example.wellbeingplus.data

import com.example.wellbeingplus.data.local.WellnessEntry
import com.example.wellbeingplus.data.local.WellnessEntryDao
import kotlinx.coroutines.flow.Flow

class WellnessRepository(
    private val dao: WellnessEntryDao
) {

    fun getEntriesStream(): Flow<List<WellnessEntry>> = dao.getAllEntries()

    suspend fun addEntry(entry: WellnessEntry) {
        dao.insertEntry(entry)
    }

    suspend fun deleteAll() {
        dao.deleteAllEntries()
    }

    suspend fun setChallengeDone(entryId: Long, done: Boolean) {
        dao.setChallengeDone(entryId, done)
    }
}
