package com.kefsi.news.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NewsDao {
    @Query("SELECT * FROM stories ORDER BY publishedAt DESC") fun observeAll(): Flow<List<StoryEntity>>
    @Query("SELECT * FROM stories WHERE isSaved = 1 ORDER BY publishedAt DESC") fun observeSaved(): Flow<List<StoryEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertAll(items: List<StoryEntity>)
    @Query("UPDATE stories SET isSaved = :saved WHERE id = :id") suspend fun setSaved(id: String, saved: Boolean)
    @Query("DELETE FROM stories WHERE isSaved = 0 AND publishedAt < :olderThan") suspend fun prune(olderThan: Long)
    @Query("SELECT COUNT(*) FROM stories") suspend fun count(): Int
}
