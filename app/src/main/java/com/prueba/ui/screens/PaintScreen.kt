package com.prueba.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.prueba.data.defaultMainActions
import com.prueba.ui.components.ActionsPill
import com.prueba.ui.components.OptionsBtn
import com.prueba.ui.components.PaintCanvas
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun PaintScreen() {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PaintCanvas()
            ActionsPill(
                modifier = Modifier.align(Alignment.BottomCenter),
                items = defaultMainActions
            )
            OptionsBtn(modifier = Modifier.align(Alignment.TopEnd))
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PaintScreenPreview() {
    MyApplicationTheme {
        PaintScreen()
    }
}
