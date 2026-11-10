package com.example.trackme.presentation.history

import androidx.lifecycle.viewModelScope
import com.example.trackme.core.mvi.MviViewModel
import com.example.trackme.domain.repository.RunRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val runRepository: RunRepository
) : MviViewModel<HistoryState, HistoryIntent, HistoryEffect>(HistoryState()) {

    init {
        runRepository.observeRuns()
            .onEach { runs -> setState { copy(runs = runs, isLoading = false) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.BackClicked -> sendEffect(HistoryEffect.NavigateBack)
            is HistoryIntent.RunClicked -> sendEffect(HistoryEffect.NavigateToDetail(intent.runId))
            is HistoryIntent.DeleteRunClicked -> deleteRun(intent.runId)
        }
    }

    private fun deleteRun(runId: Long) {
        viewModelScope.launch {
            runCatching { runRepository.deleteRun(runId) }
                .onSuccess { sendEffect(HistoryEffect.ShowMessage("Marşrut silindi")) }
                .onFailure { sendEffect(HistoryEffect.ShowMessage("Silmək alınmadı")) }
        }
    }
}