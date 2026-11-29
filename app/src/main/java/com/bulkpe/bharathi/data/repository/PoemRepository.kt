package com.bulkpe.bharathi.data.repository

import android.content.Context
import com.bulkpe.bharathi.data.model.Category
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.data.model.PoemData
import com.google.gson.Gson
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class PoemRepository(private val context: Context) {

    private val poems: List<Poem> by lazy { loadPoems() }

    private val categories = listOf(
        Category("தேசபக்தி", "தேசபக்தி", "Patriotism", "🇮🇳"),
        Category("பெண்கள் விடுதலை", "பெண்கள் விடுதலை", "Women's Empowerment", "👩"),
        Category("இயற்கை", "இயற்கை", "Nature", "🌿"),
        Category("பக்தி", "பக்தி", "Devotion", "🙏"),
        Category("குழந்தைகள்", "குழந்தைகள்", "Children", "👶"),
        Category("சமத்துவம்", "சமத்துவம்", "Equality", "⚖️"),
        Category("காதல்", "காதல்", "Love", "❤️"),
        Category("தத்துவம்", "தத்துவம்", "Philosophy", "💡")
    )

    private fun loadPoems(): List<Poem> {
        val json = context.assets.open("poems.json").bufferedReader().use { it.readText() }
        val poemData = Gson().fromJson(json, PoemData::class.java)
        return poemData.poems
    }

    fun getAllPoems(): List<Poem> = poems

    fun getPoemById(id: Int): Poem? = poems.find { it.id == id }

    fun getPoemsByCategory(category: String): List<Poem> =
        poems.filter { it.category == category }

    fun getCategories(): List<Category> = categories

    fun getCategoriesWithCount(): List<Pair<Category, Int>> =
        categories.map { cat -> cat to poems.count { it.category == cat.id } }

    fun getDailyPoem(): Poem? {
        if (poems.isEmpty()) return null

        val startDate = LocalDate.of(2026, 12, 1)
        val today = LocalDate.now()
        val daysElapsed = ChronoUnit.DAYS.between(startDate, today)

        val index = if (daysElapsed < 0) {
            0
        } else {
            (daysElapsed % poems.size).toInt()
        }

        return poems[index]
    }

    fun getTomorrowPoem(): Poem? {
        if (poems.isEmpty()) return null

        val startDate = LocalDate.of(2026, 12, 1)
        val tomorrow = LocalDate.now().plusDays(1)
        val daysElapsed = ChronoUnit.DAYS.between(startDate, tomorrow)

        val index = if (daysElapsed < 0) {
            0
        } else {
            (daysElapsed % poems.size).toInt()
        }

        return poems[index]
    }
}
