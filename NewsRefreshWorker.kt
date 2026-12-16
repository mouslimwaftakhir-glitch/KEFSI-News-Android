package com.kefsi.news.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kefsi.news.KefsiNewsApp
import kotlinx.coroutines.flow.first

class NewsRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        val app = applicationContext as KefsiNewsApp
        val prefs = app.preferencesRepository.preferences
        val current = prefs.first()
        val result = app.newsRepository.refresh(current.newsLanguage, current.edition)
        if (result.successfulFeeds > 0) Result.success() else Result.retry()
    } catch (_: Exception) { Result.retry() }
}
