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
import com.prueba.data.MainAction
import com.prueba.ui.components.MainActionsBar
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
            MainActionsBar(
                modifier = Modifier.align(Alignment.BottomCenter),
                items = MainAction.entries,
                state = state,
                onActionClick = { action -> viewModel.onMainAction(action) },
                onToolSelected = { tool -> viewModel.onToolSelected(tool) }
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
