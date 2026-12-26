package com.prueba

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.prueba.data.GlobalThemeMode
import com.prueba.ui.screens.PaintScreen
import com.prueba.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            var themeMode by remember { mutableStateOf(GlobalThemeMode.SYSTEM) }
            val isDark = when (themeMode) {
                GlobalThemeMode.SYSTEM -> isSystemInDarkTheme()
                GlobalThemeMode.LIGHT -> false
                GlobalThemeMode.DARK -> true
            }

            MyApplicationTheme(darkTheme = isDark, dynamicColor = false) {
                val isSystemInDarkTheme = isSystemInDarkTheme()
                PaintScreen(
                    themeMode = themeMode,
                    onToggleTheme = {
                        themeMode = if (isSystemInDarkTheme) {
                            when (themeMode) {
                                GlobalThemeMode.SYSTEM -> GlobalThemeMode.LIGHT
                                GlobalThemeMode.LIGHT -> GlobalThemeMode.DARK
                                GlobalThemeMode.DARK -> GlobalThemeMode.SYSTEM
                            }
                        } else {
                            when (themeMode) {
                                GlobalThemeMode.SYSTEM -> GlobalThemeMode.DARK
                                GlobalThemeMode.LIGHT -> GlobalThemeMode.LIGHT
                                GlobalThemeMode.DARK -> GlobalThemeMode.SYSTEM
                            }
                        }
                    }
                )
            }
        }
    }
}
