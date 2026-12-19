package dev.cankolay.pocketdictionary.android.presentation.viewmodel.home

import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.cankolay.pocketdictionary.android.domain.usecase.PrepareDictionaryUseCase
import dev.cankolay.pocketdictionary.android.presentation.core.BaseViewModel
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState
import dev.cankolay.pocketdictionary.android.presentation.core.toOperationState
import javax.inject.Inject
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val prepareDictionary: PrepareDictionaryUseCase,
) : BaseViewModel<HomeUiState>(initialState = HomeUiState()) {
    init {
        prepare()
    }

    fun prepare() {
        _uiState.update { state ->
            state.copy(preparation = OperationState.Loading, progress = null)
        }
        viewModelScope.launch {
            val result = prepareDictionary(
                onProgress = { progress ->
                    _uiState.update { state -> state.copy(progress = progress) }
                },
            )
            _uiState.update { state ->
                state.copy(
                    preparation = result.toOperationState(),
                    progress = null,
                )
            }
        }
    }

    fun setQuery(value: String) {
        _uiState.update { state -> state.copy(query = value.take(n = 80)) }
    }

    fun clearQuery() {
        _uiState.update { state -> state.copy(query = "") }
    }

    fun toggleDirection() {
        _uiState.update { state ->
            state.copy(
                direction = state.direction.toggle(),
                query = "",
            )
        }
    }
}
