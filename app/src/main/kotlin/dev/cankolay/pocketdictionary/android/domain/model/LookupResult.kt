package dev.cankolay.pocketdictionary.android.domain.model

data class TranslationGroup(
    val partOfSpeech: PartOfSpeech,
    val words: List<String>,
)

data class Definition(
    val partOfSpeech: PartOfSpeech,
    val text: String,
)

data class LookupResult(
    val query: String,
    val translations: List<TranslationGroup>,
    val definitions: List<Definition>,
) {
    val isEmpty: Boolean
        get() = translations.isEmpty() && definitions.isEmpty()
}
