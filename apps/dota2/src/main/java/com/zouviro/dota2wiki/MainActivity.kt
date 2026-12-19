package com.zouviro.dota2wiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.zouviro.core.theme.ZouviroTheme
import com.zouviro.dota2wiki.presentation.navigation.Dota2Navigation
import com.zouviro.core.database.preferences.ThemePreferences
import com.zouviro.core.database.preferences.ThemePreferencesRepository
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val repository = remember {
                ThemePreferencesRepository(applicationContext, defaultAccentColor = 0xFFC23B3A.toInt())
            }

            val preferences by repository.preferences.collectAsState(
                initial = ThemePreferences(accentColor = 0xFFC23B3A.toInt())
            )

            val coroutineScope = rememberCoroutineScope()

            CompositionLocalProvider(
                LocalLayoutDirection provides
                    if (preferences.language == "fa") LayoutDirection.Rtl
                    else LayoutDirection.Ltr
            ) {
                ZouviroTheme(
                    darkTheme = preferences.themeMode != "light",
                    accentColor = Color(preferences.accentColor)
                ) {
                    Dota2Navigation(
                        themeMode = preferences.themeMode,
                        accentColor = preferences.accentColor,
                        onThemeModeChange = { mode ->
                            coroutineScope.launch {
                                repository.setThemeMode(mode)
                            }
                        },
                        onAccentColorChange = { color ->
                            coroutineScope.launch {
                                repository.setAccentColor(color)
                            }
                        },
                        language = preferences.language,
                        onLanguageChange = { language ->
                            coroutineScope.launch {
                                repository.setLanguage(language)
                            }
                        }
                    )
                }
            }
        }
    }
}
