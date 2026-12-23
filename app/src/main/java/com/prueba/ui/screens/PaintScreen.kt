package com.prueba.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.prueba.ui.components.ActionsBar
import com.prueba.ui.components.OptionsBtn
import com.prueba.ui.components.PaintCanvas
import com.prueba.ui.theme.MyApplicationTheme

@Composable
fun PaintScreen(viewModel: PaintViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PaintCanvas()
            ActionsBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                state = state,
                onActionClick = { action -> viewModel.onActionClick(action) },
                onToolClick = { tool -> viewModel.onToolClick(tool) },
                onColorClick = { color -> viewModel.onColorClick(color) }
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
