package com.bulkpe.bharathi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reading_history")
data class ReadingHistoryEntity(
    @PrimaryKey val date: String,
    val poemId: Int,
    val readAt: Long = System.currentTimeMillis()
)
