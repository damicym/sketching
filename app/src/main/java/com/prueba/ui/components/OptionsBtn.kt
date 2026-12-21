package com.prueba.ui.components

import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun OptionsBtn(modifier: Modifier = Modifier) {
    IconButton(
        modifier = modifier,
        onClick = {
            Log.d("app", "tocó opts")
        }
    ) {
        Icon(
            imageVector = Icons.Default.MoreVert,
            contentDescription = "Configuración"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionsBtnPreview() {
    MyApplicationTheme {
        OptionsBtn()
    }
}
