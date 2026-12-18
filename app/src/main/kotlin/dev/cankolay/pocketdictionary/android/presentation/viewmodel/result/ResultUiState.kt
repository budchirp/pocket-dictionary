package dev.cankolay.pocketdictionary.android.presentation.viewmodel.result

import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.LookupResult
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState

data class ResultUiState(
    val query: String = "",
    val direction: Direction = Direction.EN_TO_TR,
    val result: LookupResult? = null,
    val load: OperationState = OperationState.Idle,
)
