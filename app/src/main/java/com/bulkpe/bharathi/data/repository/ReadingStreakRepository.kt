package com.bulkpe.bharathi.data.repository

import com.bulkpe.bharathi.data.local.ReadingHistoryDao
import com.bulkpe.bharathi.data.local.ReadingHistoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class ReadingStreakRepository(private val dao: ReadingHistoryDao) {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE

    suspend fun recordReading(poemId: Int) {
        val today = LocalDate.now().format(formatter)
        dao.recordReading(ReadingHistoryEntity(date = today, poemId = poemId))
    }

    fun getCurrentStreak(): Flow<Int> {
        return dao.getReadingDates().map { dates ->
            calculateCurrentStreak(dates)
        }
    }

    fun getLongestStreak(): Flow<Int> {
        return dao.getReadingDates().map { dates ->
            calculateLongestStreak(dates)
        }
    }

    fun getTotalDays(): Flow<Int> = dao.getTotalDays()

    fun getReadingDates(): Flow<List<String>> = dao.getReadingDates()

    private fun calculateCurrentStreak(dateStrings: List<String>): Int {
        if (dateStrings.isEmpty()) return 0

        val dates = dateStrings.map { LocalDate.parse(it, formatter) }.sorted().reversed()
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        if (dates.first() != today && dates.first() != yesterday) return 0

        var streak = 1
        for (i in 0 until dates.size - 1) {
            if (dates[i].minusDays(1) == dates[i + 1]) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    private fun calculateLongestStreak(dateStrings: List<String>): Int {
        if (dateStrings.isEmpty()) return 0

        val dates = dateStrings.map { LocalDate.parse(it, formatter) }.sorted()

        var longest = 1
        var current = 1
        for (i in 1 until dates.size) {
            if (dates[i].minusDays(1) == dates[i - 1]) {
                current++
                if (current > longest) longest = current
            } else if (dates[i] != dates[i - 1]) {
                current = 1
            }
        }
        return longest
    }
}
