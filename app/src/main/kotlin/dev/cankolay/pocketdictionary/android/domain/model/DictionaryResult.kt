package dev.cankolay.pocketdictionary.android.domain.model

enum class DictionaryError {
    NETWORK,
    INTEGRITY,
    STORAGE,
    DATABASE,
    UNKNOWN,
}

sealed interface DictionaryResult<out T> {
    data class Success<T>(val data: T) : DictionaryResult<T>

    data class Failure(
        val error: DictionaryError,
        val cause: Throwable? = null,
    ) : DictionaryResult<Nothing>
}
