package com.kefsi.news

import android.app.Application
import com.kefsi.news.data.NewsRepository
import com.kefsi.news.data.PreferencesRepository
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.kefsi.news.worker.NewsRefreshWorker
import java.util.concurrent.TimeUnit

class KefsiNewsApp : Application() {
    lateinit var newsRepository: NewsRepository
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set
    override fun onCreate() {
        super.onCreate()
        newsRepository = NewsRepository(this)
        preferencesRepository = PreferencesRepository(this)
        val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        val refresh = PeriodicWorkRequestBuilder<NewsRefreshWorker>(6, TimeUnit.HOURS).setConstraints(constraints).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork("kefsi-news-background-refresh", ExistingPeriodicWorkPolicy.KEEP, refresh)
    }
}
