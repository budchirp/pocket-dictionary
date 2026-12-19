package dev.cankolay.pocketdictionary.android.data.repository.network

import dev.cankolay.pocketdictionary.android.data.network.service.DictionaryService
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.domain.repository.network.DictionaryNetworkRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DictionaryNetworkRepositoryImpl @Inject constructor(
    private val service: DictionaryService,
) : DictionaryNetworkRepository {
    override suspend fun download(
        onProgress: (PreparationProgress) -> Unit,
    ): DictionaryResult<Unit> = service.download(onProgress = onProgress)
}
