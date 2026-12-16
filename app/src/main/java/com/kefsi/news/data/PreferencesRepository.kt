package com.kefsi.news.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "kefsi_preferences")

data class AppPreferences(val language: String = "ar", val darkTheme: Boolean = false, val edition: String = "dz", val compactCards: Boolean = false, val newsLanguage: String = "ar")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val language = stringPreferencesKey("language")
        val edition = stringPreferencesKey("edition")
        val dark = booleanPreferencesKey("dark_theme")
        val compact = booleanPreferencesKey("compact_cards")
        val newsLanguage = stringPreferencesKey("news_language")
    }
    val preferences: Flow<AppPreferences> = context.dataStore.data.map { p ->
        AppPreferences(p[Keys.language] ?: "ar", p[Keys.dark] ?: false, p[Keys.edition] ?: "dz", p[Keys.compact] ?: false, p[Keys.newsLanguage] ?: "ar")
    }
    suspend fun setLanguage(value: String) { context.dataStore.edit { it[Keys.language] = value } }
    suspend fun setDark(value: Boolean) { context.dataStore.edit { it[Keys.dark] = value } }
    suspend fun setCompact(value: Boolean) { context.dataStore.edit { it[Keys.compact] = value } }
    suspend fun setNewsLanguage(value: String) { context.dataStore.edit { it[Keys.newsLanguage] = value } }
}
