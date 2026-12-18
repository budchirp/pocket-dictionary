package dev.cankolay.pocketdictionary.android.data.repository

import dev.cankolay.pocketdictionary.android.data.api.DictionaryService
import dev.cankolay.pocketdictionary.android.data.local.DictionaryLocalDataSource
import dev.cankolay.pocketdictionary.android.data.local.SearchEntry
import dev.cankolay.pocketdictionary.android.data.local.WordEntry
import dev.cankolay.pocketdictionary.android.domain.model.Definition
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryError
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.Language
import dev.cankolay.pocketdictionary.android.domain.model.LookupResult
import dev.cankolay.pocketdictionary.android.domain.model.PartOfSpeech
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.domain.model.TranslationGroup
import dev.cankolay.pocketdictionary.android.domain.model.WordMatch
import dev.cankolay.pocketdictionary.android.domain.repository.DictionaryRepository
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class DictionaryRepositoryImpl @Inject constructor(
    private val service: DictionaryService,
    private val localDataSource: DictionaryLocalDataSource,
) : DictionaryRepository {
    private val readinessMutex = Mutex()

    override suspend fun prepare(
        onProgress: (PreparationProgress) -> Unit,
    ): DictionaryResult<Unit> = withContext(context = Dispatchers.IO) {
        readinessMutex.withLock {
            if (localDataSource.isOpen()) {
                return@withLock DictionaryResult.Success(data = Unit)
            }

            val existingFileIsValid = localDataSource.hasExpectedSize() &&
                localDataSource.openAndValidate()
            if (existingFileIsValid) {
                return@withLock DictionaryResult.Success(data = Unit)
            }

            localDataSource.close()
            when (val download = service.download(onProgress = onProgress)) {
                is DictionaryResult.Failure -> return@withLock download
                is DictionaryResult.Success -> Unit
            }

            if (localDataSource.openAndValidate()) {
                DictionaryResult.Success(data = Unit)
            } else {
                localDataSource.close()
                localDataSource.deleteFile()
                DictionaryResult.Failure(error = DictionaryError.DATABASE)
            }
        }
    }

    override suspend fun lookup(
        query: String,
        direction: Direction,
    ): DictionaryResult<LookupResult> = withDatabase {
        val normalizedQuery = normalizeQuery(value = query)
        if (normalizedQuery.isEmpty()) {
            return@withDatabase DictionaryResult.Success(
                data = LookupResult(
                    query = normalizedQuery,
                    translations = emptyList(),
                    definitions = emptyList(),
                )
            )
        }

        when (direction) {
            Direction.EN_TO_TR -> lookupEnglish(query = normalizedQuery)
            Direction.TR_TO_EN -> lookupTurkish(query = normalizedQuery)
        }
    }

    override suspend fun search(
        query: String,
        direction: Direction,
        limit: Int,
    ): DictionaryResult<List<WordMatch>> = withDatabase {
        val normalizedQuery = normalizeQuery(value = query)
        if (normalizedQuery.isEmpty() || limit <= 0) {
            return@withDatabase DictionaryResult.Success(data = emptyList())
        }

        val maximumMatches = limit.coerceAtMost(maximumValue = 20)
        val candidates = localDataSource.search(
            source = direction.source,
            prefixes = caseVariants(value = normalizedQuery, language = direction.source),
            limit = maximumMatches * 3,
        )

        val locale = direction.source.locale
        val matches = candidates
            .asSequence()
            .distinctBy { entry -> entry.word.lowercase(locale = locale) }
            .sortedWith(
                compareBy<SearchEntry> { entry ->
                    !entry.word.equals(normalizedQuery, ignoreCase = true)
                }
                    .thenBy { entry -> entry.word.length }
                    .thenBy { entry -> entry.word.lowercase(locale = locale) }
                    .thenBy { entry -> entry.word }
            )
            .take(maximumMatches)
            .map { entry ->
                WordMatch(
                    word = normalizeQuery(value = entry.word),
                    translation = normalizeQuery(value = entry.translation),
                )
            }
            .filter { match -> match.word.isNotEmpty() && match.translation.isNotEmpty() }
            .toList()

        DictionaryResult.Success(data = matches)
    }

    private fun lookupEnglish(query: String): DictionaryResult<LookupResult> {
        val variants = caseVariants(value = query, language = Language.EN)
        val translations = groupEntries(
            rows = localDataSource.translations(source = Language.EN, variants = variants),
            locale = Language.TR.locale,
        ).values.toTranslationGroups()

        val definitions = localDataSource.dictionaryRows(
            source = Language.EN,
            variants = variants,
        ).mapNotNull { entry -> entry.toDefinition() }
            .distinctBy { definition -> definition.text.lowercase(locale = Language.TR.locale) }
            .take(8)

        return DictionaryResult.Success(
            data = LookupResult(
                query = query,
                translations = translations,
                definitions = definitions,
            )
        )
    }

    private fun lookupTurkish(query: String): DictionaryResult<LookupResult> {
        val variants = caseVariants(value = query, language = Language.TR)
        val locale = Language.EN.locale
        val groups = groupEntries(
            rows = localDataSource.translations(source = Language.TR, variants = variants),
            locale = locale,
        )

        val validatedWords = HashSet<Pair<PartOfSpeech, String>>()
        for (entry in localDataSource.dictionaryRows(source = Language.TR, variants = variants)) {
            val partOfSpeech = PartOfSpeech.displayable(value = entry.partOfSpeech) ?: continue
            val word = normalizeQuery(value = entry.word)
            if (word.isEmpty()) continue
            validatedWords += partOfSpeech to word.lowercase(locale = locale)
            groups.getOrPut(key = partOfSpeech) { PendingGroup(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }

        val translations = groups.values
            .withIndex()
            .sortedWith(
                compareByDescending<IndexedValue<PendingGroup>> { indexed ->
                    indexed.value.words.count { word ->
                        (indexed.value.partOfSpeech to word.lowercase(locale = locale)) in validatedWords
                    }
                }
                    .thenByDescending { indexed -> indexed.value.words.size }
                    .thenBy { indexed -> indexed.index }
            )
            .map { indexed -> indexed.value }
            .toTranslationGroups()

        return DictionaryResult.Success(
            data = LookupResult(
                query = query,
                translations = translations,
                definitions = emptyList(),
            )
        )
    }

    private fun groupEntries(
        rows: List<WordEntry>,
        locale: Locale,
    ): LinkedHashMap<PartOfSpeech, PendingGroup> {
        val groups = LinkedHashMap<PartOfSpeech, PendingGroup>()
        for (entry in rows) {
            val word = normalizeQuery(value = entry.word)
            if (word.isEmpty()) continue
            val partOfSpeech = PartOfSpeech.from(value = entry.partOfSpeech)
            groups.getOrPut(key = partOfSpeech) { PendingGroup(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }
        return groups
    }

    private fun Collection<PendingGroup>.toTranslationGroups(): List<TranslationGroup> {
        val translationGroups = mutableListOf<TranslationGroup>()
        var remaining = 12
        for (pendingGroup in this) {
            if (remaining <= 0) break
            val words = pendingGroup.words.take(n = remaining)
            if (words.isEmpty()) continue
            translationGroups += TranslationGroup(partOfSpeech = pendingGroup.partOfSpeech, words = words)
            remaining -= words.size
        }
        return translationGroups
    }

    private suspend fun <T> withDatabase(
        block: () -> DictionaryResult<T>,
    ): DictionaryResult<T> = withContext(context = Dispatchers.IO) {
        try {
            if (!localDataSource.isOpen()) {
                val canOpen = localDataSource.hasExpectedSize() &&
                    localDataSource.openAndValidate()
                if (!canOpen) {
                    return@withContext DictionaryResult.Failure(error = DictionaryError.DATABASE)
                }
            }
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            DictionaryResult.Failure(error = DictionaryError.DATABASE, cause = exception)
        }
    }

    private fun caseVariants(
        value: String,
        language: Language,
    ): List<String> {
        val collapsed = normalizeQuery(value = value)
        if (collapsed.isEmpty()) return emptyList()

        val locale = language.locale
        return buildSet {
            add(element = collapsed)
            add(element = collapsed.lowercase(locale = Locale.ROOT))
            add(element = collapsed.lowercase(locale = locale))
            add(element = collapsed.replaceFirstChar { character -> character.titlecase(locale = Locale.ROOT) })
            add(element = collapsed.replaceFirstChar { character -> character.titlecase(locale = locale) })
            add(element = collapsed.uppercase(locale = Locale.ROOT))
            add(element = collapsed.uppercase(locale = locale))
        }.filter { variant -> variant.isNotEmpty() }
    }

    private class PendingGroup(val partOfSpeech: PartOfSpeech) {
        val words: MutableList<String> = mutableListOf()
        private val normalizedWords = HashSet<String>()

        fun add(word: String, locale: Locale) {
            if (normalizedWords.add(word.lowercase(locale = locale))) {
                words += word
            }
        }
    }
}

private val whitespace = Regex(pattern = "\\s+")

internal fun WordEntry.toDefinition(): Definition? {
    val displayPartOfSpeech = PartOfSpeech.displayable(value = partOfSpeech)
        ?: return null
    val definitionText = normalizeQuery(value = word)
    return definitionText.takeIf { text -> text.isNotEmpty() }?.let { text ->
        Definition(partOfSpeech = displayPartOfSpeech, text = text)
    }
}

private fun normalizeQuery(value: String): String =
    value.trim().replace(regex = whitespace, replacement = " ")
