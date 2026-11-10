package com.example.trackme.presentation.detail

import androidx.lifecycle.viewModelScope
import com.example.trackme.core.mvi.MviViewModel
import com.example.trackme.domain.repository.RunRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = RunDetailViewModel.Factory::class)
class RunDetailViewModel @AssistedInject constructor(
    @Assisted private val runId: Long,
    private val runRepository: RunRepository
) : MviViewModel<RunDetailState, RunDetailIntent, RunDetailEffect>(RunDetailState()) {

    @AssistedFactory
    interface Factory {
        fun create(runId: Long): RunDetailViewModel
    }

    init {
        loadRun()
    }

    override fun onIntent(intent: RunDetailIntent) {
        when (intent) {
            RunDetailIntent.BackClicked -> sendEffect(RunDetailEffect.NavigateBack)
            RunDetailIntent.DeleteClicked -> deleteRun()
        }
    }

    private fun loadRun() {
        viewModelScope.launch {
            val run = runRepository.getRun(runId)
            setState { copy(run = run, isLoading = false) }
        }
    }

    private fun deleteRun() {
        viewModelScope.launch {
            runCatching { runRepository.deleteRun(runId) }
                .onSuccess {
                    sendEffect(RunDetailEffect.ShowMessage("Marşrut silindi"))
                    sendEffect(RunDetailEffect.NavigateBack)
                }
                .onFailure { sendEffect(RunDetailEffect.ShowMessage("Silmək alınmadı")) }
        }
    }
}