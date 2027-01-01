package com.prueba.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import com.prueba.R
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntSize

enum class MainAction(
    val label: String,
    val icon: ImageVector? = null,
    val iconRes: Int? = null
) {
    STROKE_WIDTH("Grosor", Icons.Default.Circle),
    UNDO("Atrás", Icons.AutoMirrored.Filled.Undo),
    DRAW_TOOL("Herramienta", Icons.Default.Brush),
    REDO("Adelante", Icons.AutoMirrored.Filled.Redo),
    COLOR("Color", Icons.Default.Palette)
}

enum class MainOption(
    val label: String,
    val icon: ImageVector? = null,
    val iconRes: Int? = null
) {
    HOME("Inicio", Icons.Default.Home),
    BLANK("Lienzo en blanco", Icons.AutoMirrored.Filled.InsertDriveFile),
    SAVE("Guardar", Icons.Default.Save),
}

object PaintConfig {
    const val MIN_STROKE_WIDTH = 3f
    const val MAX_STROKE_WIDTH = 42f
    val TOGGLE_MENU_ICON = Icons.Default.ChevronLeft
    const val STROKE_WIDTH_SLIDER_STEPS = 4
    const val STROKE_WIDTH_INIT_STEP = 2
    const val MIN_ARROW_SIZE = 20f
    val SELECT_COLOR = Color(0xFF00CCFF)
    const val SELECT_WIDTH = 10f
    val DEFAULT_STROKE_WIDTH: Float =
        MIN_STROKE_WIDTH + (MAX_STROKE_WIDTH - MIN_STROKE_WIDTH) *
                ((STROKE_WIDTH_INIT_STEP.toFloat() - 1) / (STROKE_WIDTH_SLIDER_STEPS + 1))

}

enum class DrawTool(
    val label: String,
    val icon: ImageVector? = null,
    val iconRes: Int? = null
) {
    BRUSH("Pincel", icon = Icons.Default.Brush),
    ERASER("Goma", iconRes = R.drawable.ink_eraser),
    BUCKET("Balde", icon = Icons.Default.FormatColorFill),

    RECTANGLE("Cuadrado", icon = Icons.Default.CropSquare),
    CIRCLE("Círculo", icon = Icons.Default.RadioButtonUnchecked),
    ARROW("Flecha", icon = Icons.Default.ArrowUpward),
    TEXT("Texto", icon = Icons.Default.TextFields),
    IMAGE("Imagen", icon = Icons.Default.Image),
    SELECT("Seleccionar", icon = Icons.Default.CropFree)
}

enum class ColorOption(val label: String, val color: Color, val darkModeColor: Color? = null, val isDisplayable: Boolean = true) {
    BLACK("Negro", Color(0xFF0A0A0A), Color(0xFFFFFFFF)),
    DARK_GRAY("Gris oscuro", Color(0xFF595959)),
    BLUE("Azul", Color(0xFF1049B8)),
    BROWN("Marrón", Color(0xFF844210)),
    GREEN("Verde", Color(0xFF1DB946)),
    RED("Rojo", Color(0xFFFF1E1E)),
    ORANGE("Naranja", Color(0xFFFF8C1A)),
    DUSTY_ROSE("Rosa viejo", Color(0xFFC06060)),
    YELLOW("Amarillo", Color(0xFFFFD600)),
    HOT_PINK("Fucsia", Color(0xFFFF007F)),
    BACKGROUND("Bg", Color(0xFFFFFBFE), Color(0xFF1C1B1F),false);
    fun colorFor(isDark: Boolean): Color =
        if (isDark) darkModeColor ?: color else color
}

enum class DisplayableSubAction {
    DRAW_TOOL, COLOR, STROKE_WIDTH
}

data class PaintUiState(
    val displayingSubAction: DisplayableSubAction? = null,
    val selectedTool: DrawTool = DrawTool.BRUSH,
    val selectedColorOpt: ColorOption = ColorOption.BLACK,
    val strokeWidth: Float = PaintConfig.DEFAULT_STROKE_WIDTH,
    val isOptsDropdownExpanded: Boolean = false,
    val strokes: List<DrawElement> = emptyList(),
    val redoStrokes: List<DrawElement> = emptyList(),
    val displayingEntry: Boolean = false,
    val interactingElement: InteractingElement? = null
)

data class InteractingElement(
    val id: String,
    val posOffset: Offset? = null
)

data class Line(
    val start: Offset,
    val end: Offset,
    val colorOpt: ColorOption,
    val strokeWidth: Float = PaintConfig.DEFAULT_STROKE_WIDTH
)

enum class ShapeType { RECT, OVAL, ARROW }

sealed interface DrawElement {
    data class Freehand(val lines: List<Line> = emptyList()) : DrawElement
    data class Shape(val type: ShapeType, val start: Offset, val end: Offset, val colorOpt: ColorOption, val strokeWidth: Float) : DrawElement
    data object Clear : DrawElement
    data class Text(
        val id: String,
        val text: String = "",
        val position: Offset,
        val rotation: Float = 0f,
        val colorOpt: ColorOption,
        val fontSize: Float = 24f,
    ) : DrawElement
    data class Image(
        val bitmap: ImageBitmap,
        val topLeft: Offset = Offset.Zero,
        val size: IntSize? = null,
        val selected: Boolean = true
    ) : DrawElement
}