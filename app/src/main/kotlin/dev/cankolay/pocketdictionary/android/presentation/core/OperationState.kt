package dev.cankolay.pocketdictionary.android.presentation.core

import dev.cankolay.pocketdictionary.android.domain.model.DictionaryError
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult

sealed interface OperationState {
    data object Idle : OperationState

    data object Loading : OperationState

    data object Success : OperationState

    data class Failure(val error: DictionaryError) : OperationState

    val succeeded: Boolean
        get() = this == Success
}

fun DictionaryResult<*>.toOperationState(): OperationState =
    when (this) {
        is DictionaryResult.Success -> OperationState.Success
        is DictionaryResult.Failure -> OperationState.Failure(error = error)
    }
