package com.prueba.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.prueba.data.DisplayableSubAction
import com.prueba.data.ColorOption
import com.prueba.data.DrawTool
import com.prueba.data.MainAction
import com.prueba.data.PaintConfig
import com.prueba.data.PaintUiState
import com.prueba.data.GlobalThemeMode
import com.prueba.ui.theme.isDark

@Composable
fun ActionsBar(
    modifier: Modifier = Modifier,
    state: PaintUiState = PaintUiState(),
    onActionClick: (MainAction) -> Unit = {},
    onToolClick: (DrawTool) -> Unit = {},
    onColorClick: (ColorOption) -> Unit = {},
    onChangeStrokeWidth: (Float) -> Unit = {},
    onReadyStrokeWidth: (Float) -> Unit = {},
    iconRotation: Float = 0f,
    themeMode: GlobalThemeMode
) {
    val isDark = themeMode.isDark()
    val selectedColor = state.selectedColorOpt.colorFor(isDark)

    val barShape = if (
        state.displayingSubAction == DisplayableSubAction.COLOR
        || state.displayingSubAction == DisplayableSubAction.STROKE_WIDTH
        || state.displayingSubAction == DisplayableSubAction.DRAW_TOOL
        ) {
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
                    MyIconBtn(
                        icon = MainAction.STROKE_WIDTH.icon,
                        iconRes = MainAction.STROKE_WIDTH.iconRes,
                        label = MainAction.STROKE_WIDTH.label,
                        onClick = { onActionClick(MainAction.STROKE_WIDTH) },
                        iconRotation = iconRotation,
                        iconSize = state.strokeWidth.dp
                    )
                    MyIconBtn(
                        icon = MainAction.UNDO.icon,
                        iconRes = MainAction.UNDO.iconRes,
                        label = MainAction.UNDO.label,
                        onClick = { onActionClick(MainAction.UNDO) },
                        iconRotation = iconRotation,
                        enabled = state.strokes.isNotEmpty()
                    )
                    MyIconBtn(
                        icon = state.selectedTool.icon,
                        iconRes = state.selectedTool.iconRes,
                        label = state.selectedTool.label,
                        onClick = { onActionClick(MainAction.DRAW_TOOL) },
                        iconRotation = iconRotation
                    )
                    MyIconBtn(
                        icon = MainAction.REDO.icon,
                        iconRes = MainAction.REDO.iconRes,
                        label = MainAction.REDO.label,
                        onClick = { onActionClick(MainAction.REDO) },
                        iconRotation = iconRotation,
                        enabled = state.redoStrokes.isNotEmpty()
                    )
                    IconButton(
                        modifier = Modifier
                            .size(56.dp)
                            .rotate(iconRotation),
                        onClick = { onActionClick(MainAction.COLOR) }
                    ) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = CircleShape,
                            color = selectedColor,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {}
                    }
                }
                DisplayableSubAction.DRAW_TOOL -> {
                    val tools = DrawTool.entries
                    val toolCount = tools.count()
                    val toolRowCount = if (toolCount <= 6) 1
                    else if (toolCount % 2 == 0) 2
                    else if (toolCount % 3 == 0) 3
                    else 4
                    val toolRows = tools.chunked(toolCount / toolRowCount)
                    Column(
                        modifier = Modifier.padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),

                        ) {
                        toolRows.forEach { column ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                column.forEach { tool ->
                                    val isSelected = state.selectedTool == tool
                                    MyIconBtn(
                                        icon = tool.icon,
                                        iconRes = tool.iconRes,
                                        label = tool.label,
                                        modifier = Modifier.border(
                                            width = 2.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                        iconRotation = iconRotation,
                                        onClick = { onToolClick(tool) }
                                    )
                                }
                            }
                        }
                    }
                }
                DisplayableSubAction.COLOR -> {
                    val colorOpts = ColorOption.entries.filter { it.isDisplayable }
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
                                    val isSelected = state.selectedColorOpt == option
                                    Surface(
                                        onClick = { onColorClick(option) },
                                        shape = CircleShape,
                                        color = option.colorFor(isDark),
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
                    MySlider(
                        value = state.strokeWidth,
                        onChange = { onChangeStrokeWidth(it) },
                        onFinished = { onReadyStrokeWidth(it) },
                        selectedColor = selectedColor,
                        state = state
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MySlider(
    value: Float,
    onChange: (Float) -> Unit,
    onFinished: (Float) -> Unit,
    selectedColor: Color,
    state: PaintUiState
){
    val animatedThumbSize by animateDpAsState(
        targetValue = value.coerceIn(PaintConfig.MIN_STROKE_WIDTH, PaintConfig.MAX_STROKE_WIDTH).dp,
        label = "thumbSize"
    )
    Slider(
        value = value,
        onValueChange = { onChange(it) },
        onValueChangeFinished = {
            onFinished(value)
        },
        valueRange = PaintConfig.MIN_STROKE_WIDTH..PaintConfig.MAX_STROKE_WIDTH,
        steps = PaintConfig.STROKE_WIDTH_SLIDER_STEPS,
        modifier = Modifier
            .width(300.dp)
            .padding(start= 8.dp, end = 8.dp),
        thumb = {
            Box(
                modifier = Modifier.size(PaintConfig.MAX_STROKE_WIDTH.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = selectedColor,
                    modifier = Modifier.size(animatedThumbSize)
                ) {}
            }
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = SliderDefaults.colors(
                    activeTrackColor = selectedColor,
                    inactiveTrackColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                thumbTrackGapSize = 1.dp,
                drawStopIndicator = null
            )
        }
    )
}
