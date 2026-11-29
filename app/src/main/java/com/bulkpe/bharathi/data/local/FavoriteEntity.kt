package com.bulkpe.bharathi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val poemId: Int,
    val addedAt: Long = System.currentTimeMillis()
)
