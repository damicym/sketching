package com.prueba.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prueba.data.ActiveDropdown
import com.prueba.data.DrawTool
import com.prueba.data.MainAction
import com.prueba.data.PaintUiState
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun MainActionsBar(
    modifier: Modifier = Modifier,
    items: List<MainAction> = MainAction.entries,
    state: PaintUiState = PaintUiState(),
    onActionClick: (MainAction) -> Unit,
    onToolSelected: (DrawTool) -> Unit
) {
    Column(modifier = modifier) {
        when (state.activeDropdown) {
            ActiveDropdown.DRAW_TOOL -> SubActionsBar(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                items = DrawTool.entries,
                onToolSelected = onToolSelected
            )
            ActiveDropdown.COLOR -> {  }
            ActiveDropdown.STROKE_WIDTH -> {  }
            null -> Unit
        }
        Surface(
            modifier = Modifier.padding(bottom = 12.dp),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    IconButton(
                        modifier = Modifier.size(56.dp),
                        onClick = { onActionClick(item) }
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
}

@Preview(showBackground = true)
@Composable
private fun MainActionsBarPreview() {
    MyApplicationTheme {
        MainActionsBar(
            items = MainAction.entries,
            onActionClick = {},
            onToolSelected = {}
        )
    }
}
