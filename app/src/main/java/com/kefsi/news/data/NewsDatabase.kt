package com.kefsi.news.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [StoryEntity::class], version = 1, exportSchema = false)
abstract class NewsDatabase : RoomDatabase() { abstract fun newsDao(): NewsDao }
