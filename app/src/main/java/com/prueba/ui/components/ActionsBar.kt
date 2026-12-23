package com.prueba.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prueba.data.DisplayableSubAction
import com.prueba.data.ColorOption
import com.prueba.data.DrawTool
import com.prueba.data.MainAction
import com.prueba.data.PaintUiState
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun ActionsBar(
    modifier: Modifier = Modifier,
    state: PaintUiState = PaintUiState(),
    onActionClick: (MainAction) -> Unit = {},
    onToolClick: (DrawTool) -> Unit = {},
    onColorClick: (Color) -> Unit = {}
) {
    val barShape = if (state.displayingSubAction == DisplayableSubAction.COLOR) {
        RoundedCornerShape(28.dp)
    } else {
        RoundedCornerShape(50)
    }

    Surface(
        modifier = modifier.padding(bottom = 12.dp),
        shape = barShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (state.displayingSubAction) {
                null -> {
                    ActionIconButton(
                        icon = MainAction.STROKE_WIDTH.icon,
                        iconRes = MainAction.STROKE_WIDTH.iconRes,
                        label = MainAction.STROKE_WIDTH.label,
                        onClick = { onActionClick(MainAction.STROKE_WIDTH) }
                    )
                    ActionIconButton(
                        icon = MainAction.UNDO.icon,
                        iconRes = MainAction.UNDO.iconRes,
                        label = MainAction.UNDO.label,
                        onClick = { onActionClick(MainAction.UNDO) }
                    )
                    ActionIconButton(
                        icon = state.selectedTool.icon,
                        iconRes = state.selectedTool.iconRes,
                        label = state.selectedTool.label,
                        onClick = { onActionClick(MainAction.DRAW_TOOL) }
                    )
                    ActionIconButton(
                        icon = MainAction.REDO.icon,
                        iconRes = MainAction.REDO.iconRes,
                        label = MainAction.REDO.label,
                        onClick = { onActionClick(MainAction.REDO) }
                    )
                    IconButton(
                        modifier = Modifier.size(56.dp),
                        onClick = { onActionClick(MainAction.COLOR) }
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = state.selectedColor,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {}
                    }
                }
                DisplayableSubAction.DRAW_TOOL -> DrawTool.entries.forEach { tool ->
                    val isSelected = state.selectedTool == tool
                    IconButton(
                        modifier = Modifier
                            .size(56.dp)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = CircleShape
                            ),
                        onClick = { onToolClick(tool) }
                    ) {
                        if (tool.icon != null) {
                            Icon(
                                modifier = Modifier.size(32.dp),
                                imageVector = tool.icon,
                                contentDescription = tool.label
                            )
                        } else if (tool.iconRes != null) {
                            Icon(
                                modifier = Modifier.size(32.dp),
                                painter = painterResource(tool.iconRes),
                                contentDescription = tool.label
                            )
                        }
                    }
                }
                DisplayableSubAction.COLOR -> {
                    val colorOpts = ColorOption.entries
                    val colorCount = colorOpts.count()
                    val colorRowCount = if (colorCount <= 6) 1
                        else if (colorCount % 2 == 0) 2
                        else if (colorCount % 3 == 0) 3
                        else 4
                    val colorRows = colorOpts.chunked(colorCount / colorRowCount)
                    Column(
                        modifier = Modifier.padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),

                    ) {
                        colorRows.forEach { column ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                column.forEach { option ->
                                    val isSelected = state.selectedColor == option.color
                                    Surface(
                                        onClick = { onColorClick(option.color) },
                                        shape = CircleShape,
                                        color = option.color,
                                        border = BorderStroke(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                                        ),
                                        modifier = Modifier.size(40.dp)
                                    ) {}
                                }
                            }
                        }
                    }
                }
                DisplayableSubAction.STROKE_WIDTH -> {

                }
            }
        }
    }
}

@Composable
private fun ActionIconButton(
    icon: ImageVector?,
    iconRes: Int?,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    IconButton(
        modifier = modifier.size(56.dp),
        onClick = onClick
    ) {
        when {
            icon != null -> Icon(
                modifier = Modifier.size(32.dp),
                imageVector = icon,
                contentDescription = label
            )
            iconRes != null -> Icon(
                modifier = Modifier.size(32.dp),
                painter = painterResource(iconRes),
                contentDescription = label
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionsBarPreview() {
    MyApplicationTheme {
        ActionsBar(
            onActionClick = {},
        )
    }
}
