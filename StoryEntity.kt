package com.kefsi.news.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.kefsi.news.domain.Story

@Entity(tableName = "stories")
data class StoryEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String?,
    val sourceId: String,
    val sourceName: String,
    val category: String,
    val language: String,
    val publishedAt: Long,
    val isBreaking: Boolean,
    val isSaved: Boolean = false
) {
    fun toStory() = Story(id, title, summary, url, imageUrl, sourceId, sourceName, category, language, publishedAt, isBreaking, isSaved)
    companion object { fun from(s: Story) = StoryEntity(s.id,s.title,s.summary,s.url,s.imageUrl,s.sourceId,s.sourceName,s.category,s.language,s.publishedAt,s.isBreaking,s.isSaved) }
}
