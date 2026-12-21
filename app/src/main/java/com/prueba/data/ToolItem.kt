package com.prueba.data

import androidx.compose.ui.graphics.vector.ImageVector

data class ToolItem(
    val name: String,
    val icon: ImageVector,
    val onClick: () -> Unit = {}
)
