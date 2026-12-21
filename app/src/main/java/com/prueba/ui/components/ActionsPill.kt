package com.prueba.ui.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun ActionsPill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.padding(bottom = 12.dp),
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
            IconButton(
                modifier = Modifier.size(56.dp),
                onClick = {
                    Log.d("app", "tocó grosor")
                }
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = Icons.Default.Circle,
                    contentDescription = "Grosor"
                )
            }
            IconButton(
                modifier = Modifier.size(56.dp),
                onClick = {
                    Log.d("app", "tocó atrás")
                }
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = "Atrás"
                )
            }
            IconButton(
                modifier = Modifier.size(56.dp),
                onClick = {
                    Log.d("app", "tocó herramienta")
                }
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = Icons.Default.Brush,
                    contentDescription = "Herramienta"
                )
            }
            IconButton(
                modifier = Modifier.size(56.dp),
                onClick = {
                    Log.d("app", "tocó adelante")
                }
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = Icons.AutoMirrored.Filled.Redo,
                    contentDescription = "Adelante"
                )
            }
            IconButton(
                modifier = Modifier.size(56.dp),
                onClick = {
                    Log.d("app", "tocó color")
                }
            ) {
                Icon(
                    modifier = Modifier.size(32.dp),
                    imageVector = Icons.Default.Palette,
                    contentDescription = "Color"
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionsPillPreview() {
    MyApplicationTheme {
        ActionsPill()
    }
}
