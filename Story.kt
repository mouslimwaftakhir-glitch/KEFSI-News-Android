package com.kefsi.news.domain

data class Story(
    val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String?,
    val sourceId: String,
    val sourceName: String,
    val category: String,
    val language: String,
    val publishedAt: Long,
    val isBreaking: Boolean = false,
    val isSaved: Boolean = false
)

object NewsCategories {
    val ids = listOf("dz", "world", "arab", "business", "sport", "tech", "science", "health", "culture")
    fun label(id: String, language: String = "ar"): String = when (language) {
        "fr" -> mapOf("dz" to "Algérie", "world" to "Monde", "arab" to "Monde arabe", "business" to "Économie", "sport" to "Sport", "tech" to "Technologie", "science" to "Sciences", "health" to "Santé", "culture" to "Culture")[id] ?: id
        "en" -> mapOf("dz" to "Algeria", "world" to "World", "arab" to "Arab world", "business" to "Business", "sport" to "Sport", "tech" to "Technology", "science" to "Science", "health" to "Health", "culture" to "Culture")[id] ?: id
        else -> mapOf("dz" to "الجزائر", "world" to "العالم", "arab" to "العالم العربي", "business" to "الاقتصاد", "sport" to "الرياضة", "tech" to "التقنية", "science" to "العلوم", "health" to "الصحة", "culture" to "الثقافة")[id] ?: id
    }
}
