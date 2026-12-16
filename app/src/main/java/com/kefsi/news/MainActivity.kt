package com.kefsi.news

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kefsi.news.ui.NewsViewModel
import com.kefsi.news.ui.NewsViewModelFactory
import com.kefsi.news.ui.KefsiNewsRoot
import com.kefsi.news.ui.theme.KefsiNewsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as KefsiNewsApp
        setContent {
            val vm: NewsViewModel = viewModel(factory = NewsViewModelFactory(app.newsRepository, app.preferencesRepository))
            val prefs by vm.preferences.collectAsState()
            KefsiNewsTheme(darkTheme = prefs.darkTheme) {
                KefsiNewsRoot(viewModel = vm)
            }
        }
    }
}
