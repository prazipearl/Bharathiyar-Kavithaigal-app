package com.bulkpe.bharathi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingHistoryDao {

    @Query("SELECT * FROM reading_history ORDER BY date DESC")
    fun getAll(): Flow<List<ReadingHistoryEntity>>

    @Query("SELECT date FROM reading_history ORDER BY date DESC")
    fun getReadingDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordReading(entity: ReadingHistoryEntity)

    @Query("SELECT COUNT(DISTINCT date) FROM reading_history")
    fun getTotalDays(): Flow<Int>
}
