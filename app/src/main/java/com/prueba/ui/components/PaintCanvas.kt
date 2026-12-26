package com.prueba.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.prueba.data.ColorOption
import com.prueba.data.Line
import com.prueba.data.PaintUiState
import com.prueba.data.GlobalThemeMode
import com.prueba.ui.theme.isDark

@Composable
fun PaintCanvas(
    modifier: Modifier = Modifier,
    state: PaintUiState,
    themeMode: GlobalThemeMode,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset, Offset) -> Unit,
    onDragEnd: () -> Unit,
    onTap: (Offset) -> Unit
) {
    val currentIsDark by rememberUpdatedState(themeMode.isDark())

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(ColorOption.BACKGROUND.colorFor(currentIsDark))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> onDragStart(offset) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(change.position, dragAmount)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(onTap = { offset -> onTap(offset) })
            }
    ) {
        state.strokes.forEach { stroke ->
            if (stroke.isClear) {
                drawRect(color = ColorOption.BACKGROUND.colorFor(currentIsDark))
            } else {
                stroke.lines.forEach { line ->
                    drawLine(
                        color = line.colorOpt.colorFor(currentIsDark),
                        start = line.start,
                        end = line.end,
                        strokeWidth = line.strokeWidth.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
