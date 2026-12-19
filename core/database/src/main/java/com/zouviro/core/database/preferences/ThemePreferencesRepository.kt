package com.zouviro.core.database.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.themeDataStore by preferencesDataStore(
    name = "theme_preferences"
)

data class ThemePreferences(
    val themeMode: String = "dark",
    val accentColor: Int = 0xFFE5AD45.toInt(),
    val language: String = "en"
)

class ThemePreferencesRepository(
    private val context: Context,
    private val defaultAccentColor: Int = 0xFFE5AD45.toInt()
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_COLOR = intPreferencesKey("accent_color")
        val LANGUAGE = stringPreferencesKey("language")
    }

    val preferences: Flow<ThemePreferences> =
        context.themeDataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(androidx.datastore.preferences.core.emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences ->
                ThemePreferences(
                    themeMode = preferences[Keys.THEME_MODE] ?: "dark",
                    accentColor = preferences[Keys.ACCENT_COLOR] ?: defaultAccentColor,
                    language = preferences[Keys.LANGUAGE] ?: "en"
                )
            }

    suspend fun setThemeMode(mode: String) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.THEME_MODE] = mode
        }
    }

    suspend fun setLanguage(language: String) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.LANGUAGE] = language
        }
    }

    suspend fun setAccentColor(color: Int) {
        context.themeDataStore.edit { preferences ->
            preferences[Keys.ACCENT_COLOR] = color
        }
    }
}