package com.prueba.ui.screens

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prueba.data.ColorOption
import com.prueba.data.DisplayableSubAction
import com.prueba.data.DrawElement
import com.prueba.data.DrawTool
import com.prueba.data.Line
import com.prueba.data.MainAction
import com.prueba.data.MainOption
import com.prueba.data.PaintConfig
import com.prueba.data.PaintUiState
import com.prueba.data.ShapeType
import com.prueba.utils.floodFill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import java.util.UUID

class PaintViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PaintUiState())
    val uiState: StateFlow<PaintUiState> = _uiState.asStateFlow()

    fun onOptClick(opt: MainOption) {
        when (opt) {
            MainOption.HOME -> {}
            MainOption.BLANK -> { clearCanvas() }
            MainOption.SAVE -> {}
        }
    }

    private fun clearCanvas() {
        _uiState.update {
            it.copy(
                strokes = it.strokes + DrawElement.Clear,
                redoStrokes = emptyList()
            )
        }
    }

    fun toggleOptsDropdown() {
        _uiState.update { it.copy(isOptsDropdownExpanded = !it.isOptsDropdownExpanded) }
    }

    fun closeSubActionPanel() {
        _uiState.update { it.copy(displayingSubAction = null) }
    }

    fun onActionClick(action: MainAction) {
        when (action) {
            MainAction.UNDO -> undo()
            MainAction.REDO -> redo()
            MainAction.STROKE_WIDTH -> changeDisplayingSubAction(DisplayableSubAction.STROKE_WIDTH)
            MainAction.COLOR -> changeDisplayingSubAction(DisplayableSubAction.COLOR)
            MainAction.DRAW_TOOL -> changeDisplayingSubAction(DisplayableSubAction.DRAW_TOOL)
        }
    }

    fun onToolClick(tool: DrawTool) {
        var next = tool
        if (tool == DrawTool.IMAGE) {
            next = _uiState.value.selectedTool
            askForImage()
        }
        _uiState.update {
            it.copy(selectedTool = next, displayingSubAction = null)
        }
    }

    private fun askForImage() {

    }

    fun onColorClick(colorOpt: ColorOption) {
        _uiState.update { it.copy(selectedColorOpt = colorOpt, displayingSubAction = null) }
    }

    fun onChangeStrokeWidth(width: Float) {
        _uiState.update { it.copy(strokeWidth = width) }
    }

    fun onReadyStrokeWidth(_width: Float) {
        _uiState.update { it.copy(displayingSubAction = null) }
    }

    private fun changeDisplayingSubAction(target: DisplayableSubAction) {
        _uiState.update {
            val next = if (it.displayingSubAction == target) null else target
            it.copy(displayingSubAction = next)
        }
    }

    private fun undo() {
        _uiState.update { current ->
            val lastStroke = current.strokes.lastOrNull() ?: return@update current
            current.copy(
                strokes = current.strokes.dropLast(1),
                redoStrokes = current.redoStrokes + lastStroke
            )
        }
    }

    private fun redo() {
        _uiState.update { current ->
            val lastRedoStroke = current.redoStrokes.lastOrNull() ?: return@update current
            current.copy(
                strokes = current.strokes + lastRedoStroke,
                redoStrokes = current.redoStrokes.dropLast(1)
            )
        }
    }

    private fun startDrawElement(element: DrawElement = DrawElement.Freehand()) {
        _uiState.update {
            it.copy(
                strokes = it.strokes + element,
                redoStrokes = emptyList()
            )
        }
    }

    private fun addLine(start: Offset, end: Offset, colorOpt: ColorOption = _uiState.value.selectedColorOpt, strokeWidth: Float = _uiState.value.strokeWidth) {
        val line = Line(
            start = start,
            end = end,
            colorOpt = colorOpt,
            strokeWidth = strokeWidth
        )
        _uiState.update {
            val lastStroke = it.strokes.lastOrNull() as? DrawElement.Freehand ?: return@update it
            it.copy(strokes = it.strokes.dropLast(1) + lastStroke.copy(lines = lastStroke.lines + line))
        }
    }

    private fun editLastShape(changePosition: Offset) {
        _uiState.update {
            val lastStroke = it.strokes.lastOrNull() ?: return@update it
            if (lastStroke is DrawElement.Shape) {
                it.copy(strokes = it.strokes.dropLast(1) + lastStroke.copy(end = changePosition))
            } else {
                return@update it
            }
        }
    }

    fun editText(id: String? = null, text: String? = null, position: Offset? = null, rotation: Float? = null) {
        _uiState.update { current ->
            val targetStroke = if (id != null) current.strokes.find { it is DrawElement.Text && it.id == id }
                else current.strokes.lastOrNull()
            if (targetStroke == null || targetStroke !is DrawElement.Text) return@update current
            val next = current.strokes.dropLast(1) +
                    targetStroke.copy(text = text ?: targetStroke.text, position = position ?: targetStroke.position, rotation = rotation ?: targetStroke.rotation)
            current.copy(strokes = next)
        }
    }

    fun finishTextEntry(id: String? = null) {
        _uiState.update { current ->
            val targetStroke =
                if (id != null) current.strokes.find { it is DrawElement.Text && it.id == id }
                else current.strokes.lastOrNull()
            if (targetStroke == null || targetStroke !is DrawElement.Text) return@update current
            if (targetStroke.text.isNotEmpty()) return@update current
            val nextStrokes = current.strokes.dropLast(1)
            current.copy(strokes = nextStrokes)
        }
    }

    fun onCanvasDragEnd() {
        when (_uiState.value.selectedTool) {
            DrawTool.ARROW -> {
                val lastArrow = _uiState.value.strokes.lastOrNull() as? DrawElement.Shape ?: return
                val width = abs(lastArrow.end.x - lastArrow.start.x)
                val height = abs(lastArrow.end.y - lastArrow.start.y)
                if (height < PaintConfig.MIN_ARROW_SIZE && width < PaintConfig.MIN_ARROW_SIZE) {
                    _uiState.update {
                        it.copy(strokes = it.strokes.dropLast(1))
                    }
                }
            }
            else -> {}
        }
    }

    fun onCanvasDragStart(offset: Offset) {
        when (_uiState.value.selectedTool) {
            DrawTool.BRUSH, DrawTool.ERASER -> startDrawElement()
            DrawTool.RECTANGLE -> startDrawElement(DrawElement.Shape(
                ShapeType.RECT, offset, offset, _uiState.value.selectedColorOpt, _uiState.value.strokeWidth
            ))
            DrawTool.CIRCLE -> startDrawElement(DrawElement.Shape(
                ShapeType.OVAL, offset, offset, _uiState.value.selectedColorOpt, _uiState.value.strokeWidth
            ))
            DrawTool.ARROW -> startDrawElement(DrawElement.Shape(
                ShapeType.ARROW, offset, offset, _uiState.value.selectedColorOpt, _uiState.value.strokeWidth
            ))
            else -> {}
        }
    }

    fun onCanvasDrag(changePosition: Offset, dragAmount: Offset) {
        when (_uiState.value.selectedTool) {
            DrawTool.BRUSH -> { addLine(changePosition - dragAmount, changePosition) }
            DrawTool.ERASER -> { addLine(changePosition - dragAmount, changePosition, ColorOption.BACKGROUND) }
            DrawTool.RECTANGLE, DrawTool.CIRCLE, DrawTool.ARROW -> { editLastShape(changePosition) }
            else -> {}
        }
    }

    fun onCanvasTap(offset: Offset, isDark: Boolean, canvasBitmap: Bitmap? = null) {
        val currentState = _uiState.value
        when (currentState.selectedTool) {
            DrawTool.BRUSH -> {
                startDrawElement()
                addLine(offset, offset)
            }
            DrawTool.ERASER -> {
                startDrawElement()
                addLine(offset, offset, ColorOption.BACKGROUND)
            }
            DrawTool.BUCKET -> {
                if (canvasBitmap == null) return
                val intColor = currentState.selectedColorOpt.colorFor(isDark).toArgb()
                val startX = offset.x.toInt()
                val startY = offset.y.toInt()
                viewModelScope.launch(Dispatchers.Default) {
                    val newBitmap = floodFill(canvasBitmap, startX, startY, intColor) ?: return@launch
                    startDrawElement(DrawElement.Image(newBitmap.asImageBitmap()))
                }
            }
            DrawTool.TEXT -> {
                startDrawElement(DrawElement.Text(id = UUID.randomUUID().toString(), position = offset, colorOpt = currentState.selectedColorOpt, fontSize = currentState.strokeWidth))
                _uiState.update {
                    it.copy(displayingEntry = true)
                }
            }
            DrawTool.RECTANGLE, DrawTool.CIRCLE -> {}
            DrawTool.IMAGE -> {}
            DrawTool.SELECT -> {}
            DrawTool.ARROW -> {}
        }
    }
}
