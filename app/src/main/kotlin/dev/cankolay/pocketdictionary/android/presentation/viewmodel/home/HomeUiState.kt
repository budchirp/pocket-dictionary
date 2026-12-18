package dev.cankolay.pocketdictionary.android.presentation.viewmodel.home

import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState

data class HomeUiState(
    val direction: Direction = Direction.EN_TO_TR,
    val query: String = "",
    val preparation: OperationState = OperationState.Idle,
    val progress: PreparationProgress? = null,
)
