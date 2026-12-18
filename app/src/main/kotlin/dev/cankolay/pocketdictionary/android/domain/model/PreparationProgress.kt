package dev.cankolay.pocketdictionary.android.domain.model

sealed interface PreparationProgress {
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
    ) : PreparationProgress

    data object Verifying : PreparationProgress
}
