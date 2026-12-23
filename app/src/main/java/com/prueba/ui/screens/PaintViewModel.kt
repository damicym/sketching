package com.prueba.ui.screens

import androidx.lifecycle.ViewModel
import com.prueba.data.ActiveDropdown
import com.prueba.data.DrawTool
import com.prueba.data.MainAction
import com.prueba.data.PaintUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class PaintViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PaintUiState())
    val uiState: StateFlow<PaintUiState> = _uiState.asStateFlow()

    fun onMainAction(action: MainAction) {
        when (action) {
            MainAction.UNDO -> undo()
            MainAction.REDO -> redo()
            MainAction.STROKE_WIDTH -> toggleDropdown(ActiveDropdown.STROKE_WIDTH)
            MainAction.COLOR -> toggleDropdown(ActiveDropdown.COLOR)
            MainAction.DRAW_TOOL -> toggleDropdown(ActiveDropdown.DRAW_TOOL)
        }
    }

    fun onToolSelected(tool: DrawTool) {
        _uiState.update { current ->
            current.copy(activeDropdown = null)
        }
    }

    private fun toggleDropdown(target: ActiveDropdown) {
        _uiState.update { current ->
            val next = if (current.activeDropdown == target) null else target
            current.copy(activeDropdown = next)
        }
    }

    private fun undo() {

    }

    private fun redo() {

    }

}
