package com.prueba.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.prueba.data.ColorOption
import com.prueba.data.DrawElement
import com.prueba.data.PaintUiState
import com.prueba.data.GlobalThemeMode
import com.prueba.data.ShapeType
import com.prueba.ui.theme.isDark
import kotlin.math.abs
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachReversed
import com.prueba.data.DrawTool
import com.prueba.data.PaintConfig
import com.prueba.utils.calcTextBottomRight
import com.prueba.utils.drawSelect
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PaintCanvas(
    modifier: Modifier = Modifier,
    state: PaintUiState,
    themeMode: GlobalThemeMode,
    onDragStart: (Offset, TextMeasurer) -> Unit,
    onDrag: (Offset, Offset) -> Unit,
    onDragEnd: () -> Unit,
    onTap: (Offset, Boolean, Bitmap?, TextMeasurer) -> Unit
) {
    val currentIsDark by rememberUpdatedState(themeMode.isDark())
    val currentState by rememberUpdatedState(state)
    val textMeasurer = rememberTextMeasurer()
    val graphicsLayer = rememberGraphicsLayer()
    val coroutineScope = rememberCoroutineScope()

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .drawWithContent { graphicsLayer.record { this@drawWithContent.drawContent() }; drawLayer(graphicsLayer) }
            .background(ColorOption.BACKGROUND.colorFor(currentIsDark))
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset -> onDragStart(offset, textMeasurer) },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        onDrag(change.position, dragAmount)
                    },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
            .pointerInput(Unit) {
                detectTapGestures(onTap = { offset ->
                    if (currentState.selectedTool == DrawTool.BUCKET) {
                        coroutineScope.launch {
                            val bitmap = graphicsLayer.toImageBitmap()
                                .asAndroidBitmap()
                                .copy(Bitmap.Config.ARGB_8888, true)
                            onTap(offset, currentIsDark, bitmap, textMeasurer)
                        }
                    } else {
                        onTap(offset, currentIsDark, null, textMeasurer)
                    }
                })
            }
    ) {
        currentState.strokes.forEach { stroke ->
            when (stroke) {
                is DrawElement.Clear -> drawRect(color = ColorOption.BACKGROUND.colorFor(currentIsDark))
                is DrawElement.Freehand -> stroke.lines.forEach { line ->
                    drawLine(
                        color = line.colorOpt.colorFor(currentIsDark),
                        start = line.start,
                        end = line.end,
                        strokeWidth = line.strokeWidth.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                is DrawElement.Text -> {
                    drawText(
                        textMeasurer = textMeasurer,
                        text = stroke.text,
                        topLeft = stroke.position,
                        style = TextStyle(
                            color = stroke.colorOpt.colorFor(currentIsDark),
                            fontSize = stroke.fontSize.sp
                        )
                    )
                }
                is DrawElement.Image -> {
                    drawImage(
                        image = stroke.bitmap,
                        dstOffset = IntOffset(stroke.topLeft.x.toInt(), stroke.topLeft.y.toInt()),
                        dstSize = stroke.size ?: IntSize(stroke.bitmap.width, stroke.bitmap.height)
                    )
                }
                is DrawElement.Shape -> {
                    val topLeft = Offset(
                        x = minOf(stroke.start.x, stroke.end.x),
                        y = minOf(stroke.start.y, stroke.end.y)
                    )
                    val size = Size(
                        width = abs(stroke.end.x - stroke.start.x),
                        height = abs(stroke.end.y - stroke.start.y)
                    )
                    val color = stroke.colorOpt.colorFor(currentIsDark)
                    val style = Stroke(
                        width = stroke.strokeWidth.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )

                    when (stroke.type) {
                        ShapeType.RECT -> drawRect(
                            color = color,
                            topLeft = topLeft,
                            size = size,
                            style = style
                        )
                        ShapeType.OVAL -> drawOval(
                            color = color,
                            topLeft = topLeft,
                            size = size,
                            style = style
                        )
                        ShapeType.ARROW -> {
                            if (size.height < PaintConfig.MIN_ARROW_SIZE && size.width < PaintConfig.MIN_ARROW_SIZE) return@forEach
                            val angle = atan2(stroke.end.y - stroke.start.y, stroke.end.x - stroke.start.x)
                            val headLength = (stroke.strokeWidth * 2.5f).dp.toPx()
                            val headAngle = Math.toRadians(30.0).toFloat()
                            val wing1 = Offset(
                                x = stroke.end.x - headLength * cos(angle - headAngle),
                                y = stroke.end.y - headLength * sin(angle - headAngle)
                            )
                            val wing2 = Offset(
                                x = stroke.end.x - headLength * cos(angle + headAngle),
                                y = stroke.end.y - headLength * sin(angle + headAngle)
                            )

                            val arrowPath = Path().apply {
                                moveTo(stroke.start.x, stroke.start.y)
                                lineTo(stroke.end.x, stroke.end.y)
                                moveTo(wing1.x, wing1.y)
                                lineTo(stroke.end.x, stroke.end.y)
                                lineTo(wing2.x, wing2.y)
                            }

                            drawPath(
                                color = color,
                                path = arrowPath,
                                style = style
                            )
                        }
                    }
                }
            }
        }
        if (currentState.selectedTool == DrawTool.TEXT) {
            for (stroke in currentState.strokes.asReversed()) {
                if (stroke is DrawElement.Clear) break
                if (stroke is DrawElement.Text) {
                    drawSelect(stroke, textMeasurer)
                }
            }
        }
    }
}
