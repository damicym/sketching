package com.prueba.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prueba.data.MainOption
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun OptionsBar(
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    iconRotation: Float = 0f,
    onOptClick: (MainOption) -> Unit = {}
) {
    val toggleMenuIconRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f
    )

    Row(
        modifier = modifier
            .padding(top = 8.dp/*, end = if (isExpanded) 8.dp else 0.dp*/)
            .heightIn(min = 46.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val opts = MainOption.entries
        val toggleMenuOpt = opts.find { !it.inDropdown } as MainOption
        Surface(
            onClick = { onOptClick(toggleMenuOpt) },
            modifier = Modifier
                .width(24.dp)
                .height(46.dp),
            shape = RoundedCornerShape(
                topStartPercent = 50,
                bottomStartPercent = 50
            ),
            color = if (isExpanded) Color.Transparent
                else MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = if (isExpanded) 0.dp else 2.dp,
            border = if (isExpanded) null
                else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                val iconTint = MaterialTheme.colorScheme.onSurfaceVariant
                val iconModifier = Modifier
                    .size(18.dp)
                    .rotate(toggleMenuIconRotation)
                when {
                    toggleMenuOpt.icon != null -> Icon(
                        modifier = iconModifier,
                        imageVector = toggleMenuOpt.icon,
                        contentDescription = toggleMenuOpt.label,
                        tint = iconTint
                    )
                    toggleMenuOpt.iconRes != null -> Icon(
                        modifier = iconModifier,
                        painter = painterResource(toggleMenuOpt.iconRes),
                        contentDescription = toggleMenuOpt.label,
                        tint = iconTint
                    )
                }
            }
        }
        AnimatedVisibility(visible = isExpanded) {
            Surface(
                shape = RoundedCornerShape(25),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    opts.filter {
                        it.inDropdown
                    }.forEach { opt ->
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
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionsBarPreview() {
    MyApplicationTheme {
        OptionsBar(isExpanded = true)
    }
}
