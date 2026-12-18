package dev.cankolay.pocketdictionary.android.presentation.viewmodel.search

import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.WordMatch
import dev.cankolay.pocketdictionary.android.presentation.core.OperationState

data class SearchUiState(
    val query: String = "",
    val direction: Direction = Direction.EN_TO_TR,
    val matches: List<WordMatch> = emptyList(),
    val load: OperationState = OperationState.Idle,
)
