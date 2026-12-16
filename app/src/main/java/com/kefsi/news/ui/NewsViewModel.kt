package com.kefsi.news.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.kefsi.news.data.NewsRepository
import com.kefsi.news.data.PreferencesRepository
import com.kefsi.news.data.RefreshResult
import com.kefsi.news.data.AppPreferences
import com.kefsi.news.domain.Story
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NewsViewModel(private val news: NewsRepository, private val prefs: PreferencesRepository) : ViewModel() {
    val preferences: StateFlow<AppPreferences> = prefs.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPreferences())
    val stories: StateFlow<List<Story>> = news.stories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val saved: StateFlow<List<Story>> = news.savedStories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    private val refreshState = MutableStateFlow(RefreshUi())
    val uiState: StateFlow<NewsUiState> = combine(stories, preferences, refreshState) { list, p, r -> NewsUiState(list, r.refreshing, r.message, p) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NewsUiState())
    fun refresh() {
        if (refreshState.value.refreshing) return
        viewModelScope.launch {
            refreshState.value = RefreshUi(refreshing = true)
            try {
                val result: RefreshResult = news.refresh(preferences.value.newsLanguage, preferences.value.edition)
                refreshState.value = RefreshUi(false, result.error ?: if (result.storyCount > 0) "تم تحديث ${result.storyCount} خبراً من ${result.successfulFeeds} مصدراً" else null)
            } catch (e: Exception) { refreshState.value = RefreshUi(false, e.message ?: "حدث خطأ أثناء التحديث") }
        }
    }
    fun toggleSaved(story: Story) = viewModelScope.launch { news.setSaved(story, !story.isSaved) }
    fun setLanguage(value: String) = viewModelScope.launch { prefs.setLanguage(value) }
    fun setDark(value: Boolean) = viewModelScope.launch { prefs.setDark(value) }
    fun setCompact(value: Boolean) = viewModelScope.launch { prefs.setCompact(value) }
    fun setNewsLanguage(value: String) = viewModelScope.launch { prefs.setNewsLanguage(value) }
}

private data class RefreshUi(val refreshing: Boolean = false, val message: String? = null)

data class NewsUiState(val stories: List<Story> = emptyList(), val refreshing: Boolean = false, val message: String? = null, val preferences: AppPreferences = AppPreferences())

class NewsViewModelFactory(private val news: NewsRepository, private val prefs: PreferencesRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = NewsViewModel(news, prefs) as T
}
