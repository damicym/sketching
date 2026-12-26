package com.prueba.ui.screens

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import com.prueba.data.ColorOption
import com.prueba.data.DisplayableSubAction
import com.prueba.data.DrawTool
import com.prueba.data.Line
import com.prueba.data.MainAction
import com.prueba.data.MainOption
import com.prueba.data.PaintUiState
import com.prueba.data.Stroke
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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
                strokes = it.strokes + Stroke(isClear = true),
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
        _uiState.update { it.copy(selectedTool = tool, displayingSubAction = null) }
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

    private fun startStroke(initialPos: Offset? = null) {
        _uiState.update {
            it.copy(
                strokes = it.strokes + Stroke(initialPos = initialPos),
                redoStrokes = emptyList()
            )
        }
    }

    private fun clearLastStrokeLines() {
        _uiState.update {
            val lastStroke = it.strokes.lastOrNull() ?: return@update it
            it.copy(
                strokes = it.strokes.dropLast(1) + lastStroke.copy(lines = emptyList()),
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
            val lastStroke = it.strokes.lastOrNull() ?: return@update it
            it.copy(strokes = it.strokes.dropLast(1) + lastStroke.copy(lines = lastStroke.lines + line))
        }
    }

    private fun startShape(offset: Offset) {
        startStroke(initialPos = offset)
    }

    private fun replaceCurrentRectangle(changePosition: Offset) {
        val initialPosition = _uiState.value.strokes.lastOrNull()?.initialPos ?: return
        clearLastStrokeLines()
        drawRectangle(changePosition, initialPosition)
    }

    private fun drawRectangle(changePosition: Offset, initialPoint: Offset) {
        addLine(initialPoint, Offset(initialPoint.x, changePosition.y))
        addLine(initialPoint, Offset(changePosition.x, initialPoint.y))
        addLine(changePosition, Offset(initialPoint.x, changePosition.y))
        addLine(changePosition, Offset(changePosition.x, initialPoint.y))
    }

    fun onCanvasDragEnd() {
        /* cerrar la figura, etc */
    }

    fun onCanvasDragStart(offset: Offset) {
        when (_uiState.value.selectedTool) {
            DrawTool.BRUSH, DrawTool.ERASER -> startStroke()
            DrawTool.RECTANGLE, DrawTool.CIRCLE -> startShape(offset)
            else -> {}
        }
    }

    fun onCanvasDrag(changePosition: Offset, dragAmount: Offset) {
        when (_uiState.value.selectedTool) {
            DrawTool.BRUSH -> { addLine(changePosition - dragAmount, changePosition) }
            DrawTool.ERASER -> { addLine(changePosition - dragAmount, changePosition, ColorOption.BACKGROUND) }
            DrawTool.RECTANGLE -> { replaceCurrentRectangle(changePosition) }
            else -> {}
        }
    }

    fun onCanvasTap(offset: Offset) {
        when (_uiState.value.selectedTool) {
            DrawTool.BRUSH -> {
                startStroke()
                addLine(offset, offset)
            }
            DrawTool.ERASER -> {
                startStroke()
                addLine(offset, offset, ColorOption.BACKGROUND)
            }
            DrawTool.BUCKET -> { /* fill(offset) */ }
            DrawTool.TEXT -> { /* startText(offset) */ }
            DrawTool.RECTANGLE, DrawTool.CIRCLE -> {}
        }
    }
}
