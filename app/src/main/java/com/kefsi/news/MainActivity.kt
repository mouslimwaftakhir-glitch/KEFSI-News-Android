package com.kefsi.news

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
            Crossfade(targetState = prefs.darkTheme, animationSpec = tween(durationMillis = 180), label = "theme-transition") { dark ->
                KefsiNewsTheme(darkTheme = dark) {
                    KefsiNewsRoot(viewModel = vm)
                }
            }
        }
    }
}
