package com.bulkpe.bharathi.ui.language

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage { TAMIL, ENGLISH }

val LocalAppLanguage = compositionLocalOf { AppLanguage.TAMIL }

val isTamil: Boolean
    @Composable get() = LocalAppLanguage.current == AppLanguage.TAMIL

@Composable
fun s(tamil: String, english: String): String =
    if (LocalAppLanguage.current == AppLanguage.TAMIL) tamil else english
