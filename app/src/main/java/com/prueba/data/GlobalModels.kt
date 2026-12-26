package com.prueba.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.ui.graphics.vector.ImageVector

enum class GlobalThemeMode(val label: String, val icon: ImageVector) {
    SYSTEM("Tema automático", Icons.Default.Contrast),
    LIGHT("Tema claro", Icons.Default.LightMode),
    DARK("Tema oscuro", Icons.Default.DarkMode)
}