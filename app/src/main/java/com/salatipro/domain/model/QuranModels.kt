package com.salatipro.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val revelationType: String, // "مكية" or "مدنية"
    val ayahCount: Int,
    val juzStart: Int,
    val hasLocalVerifiedText: Boolean = false
)

@Serializable
data class Ayah(
    val surahNumber: Int,
    val ayahNumber: Int,
    val text: String
)

@Serializable
data class VerifiedSurahText(
    val surahNumber: Int,
    val ayahs: List<Ayah>
)

@Serializable
data class QuranBookmark(
    val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class ReadingProgress(
    val lastSurahNumber: Int = 1,
    val lastAyahNumber: Int = 1,
    val lastSurahName: String = "الفاتحة",
    val updatedAtMillis: Long = 0L
)
