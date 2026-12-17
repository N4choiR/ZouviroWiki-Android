package com.zouviro.dota2wiki

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.graphics.Color
import com.zouviro.core.theme.ZouviroTheme
import com.zouviro.dota2wiki.presentation.navigation.Dota2Navigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ZouviroTheme(
                darkTheme = true,
                accentColor = Color(0xFFC23B3A)
            ) {
                Dota2Navigation()
            }
        }
    }
}
