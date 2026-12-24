package com.prueba.ui.screens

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

    fun onStartStroke() {
        _uiState.update {
            val new = Stroke()
            it.copy(
                strokes = it.strokes + new,
                redoStrokes = emptyList()
            )
        }
    }

    fun onAddLine(line: Line) {
        _uiState.update {
            val lastStroke = it.strokes.lastOrNull() ?: return@update it
            it.copy(strokes = it.strokes.dropLast(1) + lastStroke.copy(lines = lastStroke.lines + line))
        }
    }


}
