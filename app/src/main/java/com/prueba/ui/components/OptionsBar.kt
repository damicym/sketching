package com.prueba.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prueba.data.MainOption
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun OptionsBar(
    modifier: Modifier = Modifier,
    iconRotation: Float = 0f,
    onOptClick: (MainOption) -> Unit = {}
) {
    Surface(
        modifier = modifier.padding(top = 8.dp, end = 8.dp),
        shape = RoundedCornerShape(25),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainOption.entries.forEach { opt ->
                MyIconBtn(
                    icon = opt.icon,
                    iconRes = opt.iconRes,
                    label = opt.label,
                    buttonSize = 40.dp,
                    iconSize = 20.dp,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    iconRotation = iconRotation,
                    onClick = { onOptClick(opt) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionsBarPreview() {
    MyApplicationTheme {
        OptionsBar()
    }
}
