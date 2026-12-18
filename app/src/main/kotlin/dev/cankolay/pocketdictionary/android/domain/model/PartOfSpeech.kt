package dev.cankolay.pocketdictionary.android.domain.model

import java.util.Locale

enum class PartOfSpeech(val value: String) {
    NOUN(value = "noun"),
    ADJECTIVE(value = "adj"),
    VERB(value = "verb"),
    ADVERB(value = "adv"),
    PHRASE(value = "phrase"),
    INTERJECTION(value = "intj"),
    PREPOSITION(value = "prep"),
    PREPOSITIONAL_PHRASE(value = "prep_phrase"),
    SUFFIX(value = "suffix"),
    NUMERAL(value = "num"),
    PROVERB(value = "proverb"),
    CONJUNCTION(value = "conj"),
    PRONOUN(value = "pron"),
    DETERMINER(value = "det"),
    PREFIX(value = "prefix"),
    PARTICLE(value = "particle"),
    CONTRACTION(value = "contraction"),
    POSTPOSITION(value = "postp"),
    ARTICLE(value = "article"),
    SYMBOL(value = "symbol"),
    ABBREVIATION(value = "abbrev"),
    NAME(value = "name"),
    CHARACTER(value = "character"),
    OTHER(value = "other");

    val isDisplayable: Boolean
        get() = this != NAME && this != ABBREVIATION && this != CHARACTER

    companion object {
        private val valuesByValue = entries.associateBy { partOfSpeech -> partOfSpeech.value }

        fun from(value: String): PartOfSpeech =
            valuesByValue[value.trim().lowercase(locale = Locale.ROOT)] ?: OTHER

        fun displayable(value: String): PartOfSpeech? =
            from(value = value).takeIf { partOfSpeech -> partOfSpeech.isDisplayable }
    }
}
