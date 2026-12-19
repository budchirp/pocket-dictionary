package dev.cankolay.pocketdictionary.android.domain.repository.local

import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.LookupResult
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.domain.model.WordMatch

interface DictionaryRepository {
    suspend fun prepare(
        onProgress: (PreparationProgress) -> Unit = {},
    ): DictionaryResult<Unit>

    suspend fun lookup(
        query: String,
        direction: Direction,
    ): DictionaryResult<LookupResult>

    suspend fun search(
        query: String,
        direction: Direction,
        limit: Int = 8,
    ): DictionaryResult<List<WordMatch>>
}
