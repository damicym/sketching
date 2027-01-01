package com.prueba.utils

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.prueba.data.DrawElement
import com.prueba.data.PaintConfig
import kotlin.math.abs
import androidx.compose.ui.graphics.drawscope.DrawScope

fun calcTextBottomRight(
    textMeasurer: TextMeasurer,
    topLeft: Offset,
    text: String,
    fontSize: TextUnit
): Offset {
    val measured = textMeasurer.measure(
        text = text.ifEmpty { " " },
        style = TextStyle(fontSize = fontSize)
    )
    return Offset(
        x = topLeft.x + measured.size.width,
        y = topLeft.y + measured.size.height
    )
}

fun DrawScope.drawSelect(stroke: DrawElement.Text, textMeasurer: TextMeasurer) {
    val topLeft: Offset = stroke.position + Offset(-PaintConfig.SELECT_WIDTH, 0f)
    val bottomRight: Offset = calcTextBottomRight(
        textMeasurer = textMeasurer,
        topLeft = topLeft,
        text = stroke.text,
        fontSize = stroke.fontSize.sp
    ) + Offset(2 * PaintConfig.SELECT_WIDTH, 0f)

//    val selectLineSize = abs(topLeft.y - bottomRight.y) / 3.5f

    drawRect(
        color = PaintConfig.SELECT_COLOR,
        topLeft = topLeft,
        size = Size(bottomRight.x - topLeft.x, bottomRight.y - topLeft.y),
        style = Stroke(width = PaintConfig.SELECT_WIDTH)
    )

    /*val cornersPath = Path().apply {
        moveTo(topLeft.x, topLeft.y + selectLineSize)
        lineTo(topLeft.x, topLeft.y)
        lineTo(topLeft.x + selectLineSize, topLeft.y)

        moveTo(bottomRight.x - selectLineSize, topLeft.y)
        lineTo(bottomRight.x, topLeft.y)
        lineTo(bottomRight.x, topLeft.y + selectLineSize)

        moveTo(bottomRight.x, bottomRight.y - selectLineSize)
        lineTo(bottomRight.x, bottomRight.y)
        lineTo(bottomRight.x - selectLineSize, bottomRight.y)

        moveTo(topLeft.x + selectLineSize, bottomRight.y)
        lineTo(topLeft.x, bottomRight.y)
        lineTo(topLeft.x, bottomRight.y - selectLineSize)
    }

    drawPath(
        path = cornersPath,
        color = PaintConfig.SELECT_COLOR,
        style = Stroke(width = 1.5f * PaintConfig.SELECT_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )*/
}
