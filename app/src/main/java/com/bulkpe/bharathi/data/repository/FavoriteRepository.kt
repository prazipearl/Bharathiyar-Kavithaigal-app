package com.bulkpe.bharathi.data.repository

import com.bulkpe.bharathi.data.local.FavoriteDao
import com.bulkpe.bharathi.data.local.FavoriteEntity
import kotlinx.coroutines.flow.Flow

class FavoriteRepository(private val favoriteDao: FavoriteDao) {

    fun getAllFavorites(): Flow<List<FavoriteEntity>> =
        favoriteDao.getAllFavorites()

    fun getFavoriteIds(): Flow<List<Int>> =
        favoriteDao.getFavoriteIds()

    fun isFavorite(poemId: Int): Flow<Boolean> =
        favoriteDao.isFavorite(poemId)

    suspend fun toggleFavorite(poemId: Int) {
        favoriteDao.toggleFavorite(poemId)
    }
}
