package dev.cankolay.pocketdictionary.android.presentation.viewmodel.result

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.usecase.LookupWordUseCase
import dev.cankolay.pocketdictionary.android.presentation.core.BaseViewModel
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import javax.inject.Inject
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val lookupWord: LookupWordUseCase,
) : BaseViewModel<ResultUiState>(initialState = ResultUiState()) {
    private var initialized = false

    fun initialize(query: String, direction: Direction) {
        if (initialized) return
        initialized = true
        _uiState.update { state ->
            state.copy(query = query, direction = direction)
        }
        load()
    }

    fun load() {
        val state = uiState.value
        if (state.query.isEmpty() || state.load == OperationState.Loading) return

        _uiState.update { current -> current.copy(load = OperationState.Loading) }
        viewModelScope.launch {
            val result = lookupWord(query = state.query, direction = state.direction)
            _uiState.update { current ->
                when (result) {
                    is DictionaryResult.Success -> current.copy(
                        result = result.data,
                        load = OperationState.Success,
                    )

                    is DictionaryResult.Failure -> current.copy(
                        result = null,
                        load = OperationState.Failure(error = result.error),
                    )
                }
            }
        }
    }
}
