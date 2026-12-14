package com.codex.remote

import androidx.compose.runtime.Composable
import com.codex.remote.domain.AppUiState

interface PadExtension {
    @Composable
    fun WorkspaceDock(
        viewModel: AppViewModel,
        state: AppUiState,
        onCollapse: () -> Unit,
    )
}
