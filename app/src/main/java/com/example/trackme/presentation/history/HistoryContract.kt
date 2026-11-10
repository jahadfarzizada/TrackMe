package com.example.trackme.presentation.history

import com.example.trackme.domain.model.Run

data class HistoryState(
    val runs: List<Run> = emptyList(),
    val isLoading: Boolean = true
)

sealed interface HistoryIntent {
    data object BackClicked : HistoryIntent
    data class RunClicked(val runId: Long) : HistoryIntent
    data class DeleteRunClicked(val runId: Long) : HistoryIntent
}

sealed interface HistoryEffect {
    data object NavigateBack : HistoryEffect
    data class NavigateToDetail(val runId: Long) : HistoryEffect
    data class ShowMessage(val message: String) : HistoryEffect
}