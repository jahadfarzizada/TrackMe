package com.example.trackme.presentation.detail

import com.example.trackme.domain.model.Run

data class RunDetailState(
    val run: Run? = null,
    val isLoading: Boolean = true
)

sealed interface RunDetailIntent {
    data object BackClicked : RunDetailIntent
    data object DeleteClicked : RunDetailIntent
}

sealed interface RunDetailEffect {
    data object NavigateBack : RunDetailEffect
    data class ShowMessage(val message: String) : RunDetailEffect
}