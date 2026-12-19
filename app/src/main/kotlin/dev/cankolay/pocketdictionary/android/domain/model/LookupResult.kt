package dev.cankolay.pocketdictionary.android.domain.model

data class DictionaryEntry(
    val partOfSpeech: PartOfSpeech,
    val text: String,
)

data class LookupResult(
    val query: String,
    val entries: List<DictionaryEntry>,
) {
    val isEmpty: Boolean
        get() = entries.isEmpty()
}
