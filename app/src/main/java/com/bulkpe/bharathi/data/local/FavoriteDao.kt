package com.bulkpe.bharathi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    abstract fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT poemId FROM favorites")
    abstract fun getFavoriteIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE poemId = :poemId)")
    abstract fun isFavorite(poemId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE poemId = :poemId")
    abstract suspend fun removeFavorite(poemId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE poemId = :poemId)")
    abstract suspend fun isFavoriteSync(poemId: Int): Boolean

    @Transaction
    open suspend fun toggleFavorite(poemId: Int) {
        if (isFavoriteSync(poemId)) {
            removeFavorite(poemId)
        } else {
            addFavorite(FavoriteEntity(poemId = poemId))
        }
    }
}
