package com.prueba.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.prueba.data.Line
import com.prueba.data.PaintUiState

@Composable
fun PaintCanvas(
    modifier: Modifier = Modifier,
    state: PaintUiState,
    onAddLine: (Line) -> Unit
) {
    val currentState by rememberUpdatedState(state)
    val currentOnAddLine by rememberUpdatedState(onAddLine)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val latestState = currentState
                    val line = Line(
                        start = change.position - dragAmount,
                        end = change.position,
                        color = latestState.selectedColorOpt.color,
                        strokeWidth = latestState.strokeWidth
                    )
                    currentOnAddLine(line)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val latestState = currentState
                    val line = Line(
                        start = offset,
                        end = offset,
                        color = latestState.selectedColorOpt.color,
                        strokeWidth = latestState.strokeWidth
                    )
                    currentOnAddLine(line)
                }
            }
    ) {
        state.lines.forEach { line ->
            drawLine(
                color = line.color,
                start = line.start,
                end = line.end,
                strokeWidth = line.strokeWidth.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
