package dev.cankolay.pocketdictionary.android.data.repository

import dev.cankolay.pocketdictionary.android.data.local.WordEntry
import dev.cankolay.pocketdictionary.android.domain.model.Definition
import dev.cankolay.pocketdictionary.android.domain.model.LookupResult
import dev.cankolay.pocketdictionary.android.domain.model.PartOfSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DictionaryRepositoryImplTest {
    @Test
    fun selectedNameMatchHasLookupDetails() {
        val selectedMatch = WordEntry(
            word = "a surname",
            partOfSpeech = "name",
        )
        val lookupResult = LookupResult(
            query = "HIL",
            translations = emptyList(),
            definitions = listOfNotNull(selectedMatch.toDefinition()),
        )

        assertEquals(
            listOf(Definition(partOfSpeech = PartOfSpeech.NAME, text = "a surname")),
            lookupResult.definitions,
        )
        assertFalse(lookupResult.isEmpty)
    }
}
