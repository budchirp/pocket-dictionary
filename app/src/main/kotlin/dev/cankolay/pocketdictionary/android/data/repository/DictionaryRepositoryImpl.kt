package dev.cankolay.pocketdictionary.android.data.repository

import dev.cankolay.pocketdictionary.android.data.api.DictionaryService
import dev.cankolay.pocketdictionary.android.data.local.DictionaryLocalDataSource
import dev.cankolay.pocketdictionary.android.data.local.SearchEntry
import dev.cankolay.pocketdictionary.android.data.local.WordEntry
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryEntry
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryError
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.Language
import dev.cankolay.pocketdictionary.android.domain.model.LookupResult
import dev.cankolay.pocketdictionary.android.domain.model.PartOfSpeech
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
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
                    entries = emptyList(),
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
                    !entry.word.equals(other = normalizedQuery, ignoreCase = true)
                }
                    .thenBy { entry -> entry.word.length }
                    .thenBy { entry -> entry.word.lowercase(locale = locale) }
                    .thenBy { entry -> entry.word }
            )
            .take(n = maximumMatches)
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
        val locale = Language.TR.locale
        val groups = groupEntries(
            rows = localDataSource.queryEntries(
                table = "translations",
                source = Language.EN,
                variants = variants,
            ),
            locale = locale,
        )

        for (entry in localDataSource.queryEntries(
            table = "dictionary",
            source = Language.EN,
            variants = variants,
        )) {
            val word = normalizeQuery(value = entry.word)
            if (word.isEmpty()) continue
            val partOfSpeech = PartOfSpeech.from(value = entry.partOfSpeech)
            groups.getOrPut(key = partOfSpeech) { PendingGroup(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }

        return DictionaryResult.Success(
            data = LookupResult(
                query = query,
                entries = groups.values.toDictionaryEntries(),
            )
        )
    }

    private fun lookupTurkish(query: String): DictionaryResult<LookupResult> {
        val variants = caseVariants(value = query, language = Language.TR)
        val locale = Language.EN.locale
        val groups = groupEntries(
            rows = localDataSource.queryEntries(
                table = "translations",
                source = Language.TR,
                variants = variants,
            ),
            locale = locale,
        )

        val validatedWords = HashSet<Pair<PartOfSpeech, String>>()
        for (entry in localDataSource.queryEntries(
            table = "dictionary",
            source = Language.TR,
            variants = variants,
            limit = 200,
        )) {
            val partOfSpeech = PartOfSpeech.from(value = entry.partOfSpeech)
            val word = normalizeQuery(value = entry.word)
            if (word.isEmpty()) continue
            validatedWords += partOfSpeech to word.lowercase(locale = locale)
            groups.getOrPut(key = partOfSpeech) { PendingGroup(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }

        val entries = groups.values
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
            .toDictionaryEntries()

        return DictionaryResult.Success(
            data = LookupResult(
                query = query,
                entries = entries,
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

    private fun Collection<PendingGroup>.toDictionaryEntries(): List<DictionaryEntry> {
        val entries = mutableListOf<DictionaryEntry>()
        var remaining = 12
        for (pendingGroup in this) {
            if (remaining <= 0) break
            val words = pendingGroup.words.take(n = remaining)
            if (words.isEmpty()) continue
            entries += DictionaryEntry(
                partOfSpeech = pendingGroup.partOfSpeech,
                text = words.joinToString(separator = ", "),
            )
            remaining -= words.size
        }
        return entries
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

private fun normalizeQuery(value: String): String =
    value.trim().replace(regex = Regex(pattern = "\\s+"), replacement = " ")
