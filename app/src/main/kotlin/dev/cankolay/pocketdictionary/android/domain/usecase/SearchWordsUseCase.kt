package dev.cankolay.pocketdictionary.android.domain.usecase

import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.repository.local.DictionaryRepository
import javax.inject.Inject

class SearchWordsUseCase @Inject constructor(
    private val repository: DictionaryRepository,
) {
    suspend operator fun invoke(
        query: String,
        direction: Direction,
    ) = repository.search(query = query, direction = direction)
}
