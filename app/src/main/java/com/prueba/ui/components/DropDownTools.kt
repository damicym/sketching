package com.prueba.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prueba.data.DrawTool
import com.prueba.ui.theme.MyApplicationTheme


@Composable
fun SubActionsBar(
    modifier: Modifier = Modifier,
    items: List<DrawTool> = DrawTool.entries,
    onToolSelected: (DrawTool) -> Unit
) {
    Surface(
        modifier = modifier
    ) {
        val bgColor = colorScheme.surfaceContainerHigh
        val borderColor = colorScheme.outlineVariant
        val flare = 12.dp

        Column(
            modifier = modifier
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val f = flare.toPx()
                    val r = (w - 2 * f) / 2f

                    val path = Path().apply {
                        moveTo(0f, h)
                        quadraticTo(f, h, f, h - f)
                        lineTo(f, r)
                        arcTo(
                            rect = Rect(f, 0f, w - f, 2 * r),
                            startAngleDegrees = 180f,
                            sweepAngleDegrees = 180f,
                            forceMoveTo = false
                        )
                        lineTo(w - f, h - f)
                        quadraticTo(w - f, h, w, h)
                    }
                    val fillPath = Path().apply {
                        addPath(path)
                        close()
                    }
                    drawPath(path = fillPath, color = bgColor)
                    drawPath(
                        path = path,
                        color = borderColor,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .padding(start = flare + 4.dp, end = flare + 4.dp, top = 4.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEach { item ->
                IconButton(
                    modifier = Modifier.size(56.dp),
                    onClick = { onToolSelected(item) }
                ) {
                    Icon(
                        modifier = Modifier.size(32.dp),
                        imageVector = item.icon,
                        contentDescription = item.name
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SubActionsBarPreview() {
    MyApplicationTheme {
        SubActionsBar(
            items = DrawTool.entries,
            onToolSelected = {}
        )
    }
}
