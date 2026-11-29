package com.bulkpe.bharathi.presentation.navigation

import java.net.URLDecoder
import java.net.URLEncoder

object NavRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val BROWSE = "browse"
    const val FAVORITES = "favorites"
    const val CATEGORY_POEMS = "category/{categoryId}"
    const val POEM_DETAIL = "poem/{poemId}"
    const val SEARCH = "search"
    const val SETTINGS = "settings"
    const val READING_STREAK = "reading_streak"
    const val NOTIFICATIONS = "notifications"

    fun categoryPoems(categoryId: String): String {
        val encoded = URLEncoder.encode(categoryId, "UTF-8")
        return "category/$encoded"
    }

    fun poemDetail(poemId: Int) = "poem/$poemId"

    fun decodeCategoryId(encoded: String): String {
        return URLDecoder.decode(encoded, "UTF-8")
    }
}
