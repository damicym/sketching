package com.prueba.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixNormal
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color

enum class MainAction(val label: String, val icon: ImageVector) {
    STROKE_WIDTH("Grosor", Icons.Default.Circle),
    UNDO("Atrás", Icons.AutoMirrored.Filled.Undo),
    DRAW_TOOL("Herramienta", Icons.Default.Brush),
    REDO("Adelante", Icons.AutoMirrored.Filled.Redo),
    COLOR("Color", Icons.Default.Palette)
}

enum class DrawTool(val label: String, val icon: ImageVector) {
    BRUSH("Pincel", Icons.Default.Brush),
    ERASER("Goma", Icons.Default.AutoFixNormal),
    BUCKET("Balde", Icons.Default.FormatColorFill),
    TEXT("Texto", Icons.Default.TextFields),
    RECTANGLE("Cuadrado", Icons.Default.CropSquare),
    CIRCLE("Círculo", Icons.Default.RadioButtonUnchecked)
}

enum class ActiveDropdown {
    STROKE_WIDTH, DRAW_TOOL, COLOR
}

data class PaintUiState(
    val activeDropdown: ActiveDropdown? = null,
    val selectedTool: DrawTool = DrawTool.BRUSH,
    val selectedColor: Color = Color.Black,
    val strokeWidth: Float = 8f
)