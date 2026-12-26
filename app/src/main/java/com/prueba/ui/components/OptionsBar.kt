package com.prueba.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.unit.dp
import com.prueba.data.MainOption
import com.prueba.data.PaintConfig
import com.prueba.data.PaintUiState
import com.prueba.data.GlobalThemeMode

@Composable
fun OptionsBar(
    modifier: Modifier = Modifier,
    isExpanded: Boolean = false,
    iconRotation: Float = 0f,
    onOptClick: (MainOption) -> Unit = {},
    toggleOptsDropdown: () -> Unit,
    themeMode: GlobalThemeMode = GlobalThemeMode.SYSTEM,
    onToggleTheme: () -> Unit = {},
    state: PaintUiState
) {
    val toggleMenuIconRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f
    )

    val toggleBgColor by animateColorAsState(
        targetValue = if (isExpanded) {
            Color.Transparent
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = if (isExpanded) {
            tween(durationMillis = 0)
        } else {
            tween(durationMillis = 150, delayMillis = 250)
        }
    )

    Row(
        modifier = modifier
            .padding(top = 8.dp)
            .heightIn(min = 46.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val opts = MainOption.entries
        Surface(
            onClick = { toggleOptsDropdown() },
            modifier = Modifier
                .width(if (isExpanded) 32.dp else 24.dp)
                .height(46.dp),
            shape = RoundedCornerShape(
                topStartPercent = 50,
                bottomStartPercent = 50
            ),
            color = toggleBgColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                val iconTint = if (isExpanded) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.surfaceContainerLow
                val iconModifier = Modifier
                    .size(18.dp)
                    .rotate(toggleMenuIconRotation)
                Icon(
                    modifier = iconModifier,
                    imageVector = PaintConfig.TOGGLE_MENU_ICON,
                    contentDescription = "Menú",
                    tint = iconTint
                )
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
                    opts.forEach { opt ->
                        val isEnabled = when (opt) {
                            MainOption.BLANK, MainOption.SAVE -> state.strokes.isNotEmpty()
                            MainOption.HOME -> true
                        }

                        MyIconBtn(
                            icon = opt.icon,
                            iconRes = opt.iconRes,
                            label = opt.label,
                            buttonSize = 40.dp,
                            iconSize = 20.dp,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            iconRotation = iconRotation,
                            onClick = { onOptClick(opt) },
                            enabled = isEnabled
                        )
                    }
                    MyIconBtn(
                        icon = themeMode.icon,
                        iconRes = null,
                        label = themeMode.label,
                        buttonSize = 40.dp,
                        iconSize = 20.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        iconRotation = iconRotation,
                        onClick = onToggleTheme
                    )
                }
            }
        }
    }
}
