package com.prueba.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MyIconBtn(
    icon: ImageVector?,
    iconRes: Int?,
    label: String,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 56.dp,
    iconSize: Dp = 32.dp,
    tint: Color = LocalContentColor.current,
    iconRotation: Float = 0f,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    IconButton(
        modifier = modifier
            .size(buttonSize)
            .rotate(iconRotation),
        onClick = onClick,
        enabled = enabled
    ) {
        val iconTint = if (enabled) tint else tint.copy(alpha = 0.38f)
        when {
            icon != null -> Icon(
                modifier = Modifier.size(iconSize),
                imageVector = icon,
                contentDescription = label,
                tint = iconTint
            )
            iconRes != null -> Icon(
                modifier = Modifier.size(iconSize),
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = tint
            )
        }
    }
}
