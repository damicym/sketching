package com.prueba.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.prueba.data.GlobalThemeMode

@Composable
fun GlobalThemeMode.isDark(): Boolean = when (this) {
    GlobalThemeMode.SYSTEM -> isSystemInDarkTheme()
    GlobalThemeMode.LIGHT -> false
    GlobalThemeMode.DARK -> true
}
