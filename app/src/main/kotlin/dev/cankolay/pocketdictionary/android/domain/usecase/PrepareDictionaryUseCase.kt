package dev.cankolay.pocketdictionary.android.domain.usecase

import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.domain.repository.local.DictionaryRepository
import javax.inject.Inject

class PrepareDictionaryUseCase @Inject constructor(
    private val repository: DictionaryRepository,
) {
    suspend operator fun invoke(
        onProgress: (PreparationProgress) -> Unit = {},
    ) = repository.prepare(onProgress = onProgress)
}
