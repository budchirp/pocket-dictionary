package dev.cankolay.pocketdictionary.android.domain.repository.network

import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress

interface DictionaryNetworkRepository {
    suspend fun download(
        onProgress: (PreparationProgress) -> Unit,
    ): DictionaryResult<Unit>
}
