package com.bulkpe.bharathi.data.model

data class Poem(
    val id: Int,
    val tamilTitle: String,
    val englishTitle: String,
    val category: String,
    val categoryEnglish: String,
    val tamilPoem: String,
    val tamilExplanation: String,
    val englishExplanation: String,
    val sourceTitle: String,
    val sourceUrl: String
)

data class PoemData(
    val poems: List<Poem>
)
