package com.prueba.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prueba.ui.components.ActionsBar
import com.prueba.ui.components.OptionsBar
import com.prueba.ui.components.PaintCanvas
import android.view.OrientationEventListener
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import com.prueba.data.DrawElement
import com.prueba.data.GlobalThemeMode
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity


@Composable
fun PaintScreen(
    viewModel: PaintViewModel = viewModel(),
    themeMode: GlobalThemeMode,
    onToggleTheme: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    var wasKeyboardOpen by remember { mutableStateOf(false) }
    LaunchedEffect(isKeyboardOpen) {
        if (wasKeyboardOpen && !isKeyboardOpen) {
            focusManager.clearFocus()
            viewModel.finishTextEntry()
        }
        wasKeyboardOpen = isKeyboardOpen
    }

    val hasOpenOverlay = state.displayingSubAction != null
    BackHandler(enabled = hasOpenOverlay) {
        when {
            state.displayingSubAction != null -> viewModel.closeSubActionPanel()
        }
    }

    val context = LocalContext.current
    var targetRotation by remember { mutableFloatStateOf(0f) }
    DisposableEffect(Unit) {
        val activity = context as? Activity
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }
    DisposableEffect(context) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                targetRotation = when (orientation) {
                    in 45..134 -> -90f
                    in 135..224 -> 180f
                    in 225..314 -> 90f
                    else -> 0f
                }
            }
        }
        listener.enable()
        onDispose { listener.disable() }
    }

    val iconRotation by animateFloatAsState(targetValue = targetRotation)

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PaintCanvas(
                state = state,
                themeMode = themeMode,
                onDragStart = { offset, textMeasurer -> viewModel.onCanvasDragStart(offset, textMeasurer) },
                onDrag = { changePosition, dragAmount -> viewModel.onCanvasDrag(changePosition, dragAmount) },
                onDragEnd = { viewModel.onCanvasDragEnd() },
                onTap = { offset, isDark, canvasBitmap, textMeasurer -> viewModel.onCanvasTap(offset, isDark, canvasBitmap, textMeasurer) }
            )
            ActionsBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                state = state,
                onActionClick = { action -> viewModel.onActionClick(action) },
                onToolClick = { tool -> viewModel.onToolClick(tool) },
                onColorClick = { colorOpt -> viewModel.onColorClick(colorOpt) },
                onChangeStrokeWidth = { width -> viewModel.onChangeStrokeWidth(width) },
                onReadyStrokeWidth = { _width -> viewModel.onReadyStrokeWidth(_width) },
                iconRotation = iconRotation,
                themeMode = themeMode
            )
            OptionsBar(
                modifier = Modifier.align(Alignment.TopEnd),
                isExpanded = state.isOptsDropdownExpanded,
                iconRotation = iconRotation,
                onOptClick = { opt -> viewModel.onOptClick(opt) },
                toggleOptsDropdown = { viewModel.toggleOptsDropdown() },
                themeMode = themeMode,
                onToggleTheme = onToggleTheme,
                state = state
            )
        }
        val targetText =
            (if (state.interactingElement != null) state.strokes.find { it is DrawElement.Text && it.id == state.interactingElement?.id }
            else state.strokes.lastOrNull()) as? DrawElement.Text
        LaunchedEffect(state.displayingEntry, targetText?.id) {
            if (state.displayingEntry && targetText != null) {
                focusRequester.requestFocus()
            }
        }
        BasicTextField(
            modifier = Modifier
                .size(1.dp)
                .alpha(0f)
                .focusRequester(focusRequester),
            value = targetText?.text ?: "",
            onValueChange = { viewModel.editText(id = state.interactingElement?.id, text = it) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus(); viewModel.finishTextEntry() },
            )
        )
    }
}
