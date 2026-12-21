package com.prueba.data

import android.util.Log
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

val defaultMainActions = listOf(
    ToolItem("Grosor", Icons.Default.Circle) { Log.d("app", "tocó grosor") },
    ToolItem("Atrás", Icons.AutoMirrored.Filled.Undo) { Log.d("app", "tocó atrás") },
    ToolItem("Herramienta", Icons.Default.Brush) { Log.d("app", "tocó herramienta") },
    ToolItem("Adelante", Icons.AutoMirrored.Filled.Redo) { Log.d("app", "tocó adelante") },
    ToolItem("Color", Icons.Default.Palette) { Log.d("app", "tocó color") }
)

val defaultDrawTools = listOf(
    ToolItem("Goma", Icons.Default.AutoFixNormal) { Log.d("app", "tocó goma") },
    ToolItem("Balde", Icons.Default.FormatColorFill) { Log.d("app", "tocó balde") },
    ToolItem("Texto", Icons.Default.TextFields) { Log.d("app", "tocó texto") },
    ToolItem("Cuadrado", Icons.Default.CropSquare) { Log.d("app", "tocó cuadrado") },
    ToolItem("Círculo", Icons.Default.RadioButtonUnchecked) { Log.d("app", "tocó círculo") }
)
