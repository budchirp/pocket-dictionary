package dev.cankolay.pocketdictionary.android.data.repository.local

import dev.cankolay.pocketdictionary.android.data.local.model.SearchEntry
import dev.cankolay.pocketdictionary.android.data.local.model.WordEntry
import dev.cankolay.pocketdictionary.android.data.local.service.DictionaryLocalService
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryEntry
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryError
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.Direction
import dev.cankolay.pocketdictionary.android.domain.model.Language
import dev.cankolay.pocketdictionary.android.domain.model.LookupResult
import dev.cankolay.pocketdictionary.android.domain.model.PartOfSpeech
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import dev.cankolay.pocketdictionary.android.domain.model.WordMatch
import dev.cankolay.pocketdictionary.android.domain.repository.local.DictionaryRepository
import dev.cankolay.pocketdictionary.android.domain.repository.network.DictionaryNetworkRepository
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class DictionaryRepositoryImpl @Inject constructor(
    private val network: DictionaryNetworkRepository,
    private val local: DictionaryLocalService,
) : DictionaryRepository {
    override suspend fun prepare(
        onProgress: (PreparationProgress) -> Unit,
    ): DictionaryResult<Unit> = withContext(context = Dispatchers.IO) {
        if (local.open()) {
            return@withContext DictionaryResult.Success(data = Unit)
        }

        when (val download = network.download(onProgress = onProgress)) {
            is DictionaryResult.Failure -> return@withContext download
            is DictionaryResult.Success -> Unit
        }

        if (local.open()) {
            DictionaryResult.Success(data = Unit)
        } else {
            local.delete()
            DictionaryResult.Failure(error = DictionaryError.DATABASE)
        }
    }

    override suspend fun lookup(
        query: String,
        direction: Direction,
    ): DictionaryResult<LookupResult> = read {
        val normalizedQuery = normalize(value = query)
        if (normalizedQuery.isEmpty()) {
            return@read DictionaryResult.Success(
                data = LookupResult(
                    query = normalizedQuery,
                    entries = emptyList(),
                )
            )
        }

        when (direction) {
            Direction.EN_TO_TR -> english(query = normalizedQuery)
            Direction.TR_TO_EN -> turkish(query = normalizedQuery)
        }
    }

    override suspend fun search(
        query: String,
        direction: Direction,
        limit: Int,
    ): DictionaryResult<List<WordMatch>> = read {
        val normalizedQuery = normalize(value = query)
        if (normalizedQuery.isEmpty() || limit <= 0) {
            return@read DictionaryResult.Success(data = emptyList())
        }

        val maximumMatches = limit.coerceAtMost(maximumValue = 20)
        val candidates = local.search(
            source = direction.source,
            prefixes = variants(value = normalizedQuery, language = direction.source),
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
                    word = normalize(value = entry.word),
                    translation = normalize(value = entry.translation),
                )
            }
            .filter { match -> match.word.isNotEmpty() && match.translation.isNotEmpty() }
            .toList()

        DictionaryResult.Success(data = matches)
    }

    private fun english(query: String): DictionaryResult<LookupResult> {
        val locale = Language.TR.locale
        val groups = group(
            entries = local.query(
                table = "translations",
                source = Language.EN,
                variants = variants(value = query, language = Language.EN),
            ),
            locale = locale,
        )

        for (entry in local.query(
            table = "dictionary",
            source = Language.EN,
            variants = variants(value = query, language = Language.EN),
        )) {
            val word = normalize(value = entry.word)
            if (word.isEmpty()) continue
            val partOfSpeech = PartOfSpeech.from(value = entry.partOfSpeech)
            groups.getOrPut(key = partOfSpeech) { Group(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }

        return DictionaryResult.Success(
            data = LookupResult(
                query = query,
                entries = groups.values.flatten(),
            )
        )
    }

    private fun turkish(query: String): DictionaryResult<LookupResult> {
        val locale = Language.EN.locale
        val queryVariants = variants(value = query, language = Language.TR)
        val groups = group(
            entries = local.query(
                table = "translations",
                source = Language.TR,
                variants = queryVariants,
            ),
            locale = locale,
        )

        val validatedWords = HashSet<Pair<PartOfSpeech, String>>()
        for (entry in local.query(
            table = "dictionary",
            source = Language.TR,
            variants = queryVariants,
            limit = 200,
        )) {
            val partOfSpeech = PartOfSpeech.from(value = entry.partOfSpeech)
            val word = normalize(value = entry.word)
            if (word.isEmpty()) continue
            validatedWords += partOfSpeech to word.lowercase(locale = locale)
            groups.getOrPut(key = partOfSpeech) { Group(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }

        val entries = groups.values
            .withIndex()
            .sortedWith(
                compareByDescending<IndexedValue<Group>> { indexed ->
                    indexed.value.words.count { word ->
                        (indexed.value.partOfSpeech to word.lowercase(locale = locale)) in validatedWords
                    }
                }
                    .thenByDescending { indexed -> indexed.value.words.size }
                    .thenBy { indexed -> indexed.index }
            )
            .map { indexed -> indexed.value }
            .flatten()

        return DictionaryResult.Success(
            data = LookupResult(
                query = query,
                entries = entries,
            )
        )
    }

    private fun group(
        entries: List<WordEntry>,
        locale: Locale,
    ): LinkedHashMap<PartOfSpeech, Group> {
        val groups = LinkedHashMap<PartOfSpeech, Group>()
        for (entry in entries) {
            val word = normalize(value = entry.word)
            if (word.isEmpty()) continue
            val partOfSpeech = PartOfSpeech.from(value = entry.partOfSpeech)
            groups.getOrPut(key = partOfSpeech) { Group(partOfSpeech = partOfSpeech) }
                .add(word = word, locale = locale)
        }
        return groups
    }

    private fun Collection<Group>.flatten(): List<DictionaryEntry> {
        val entries = mutableListOf<DictionaryEntry>()
        var remaining = 12
        for (group in this) {
            if (remaining <= 0) break
            val words = group.words.take(n = remaining)
            if (words.isEmpty()) continue
            entries += DictionaryEntry(
                partOfSpeech = group.partOfSpeech,
                text = words.joinToString(separator = ", "),
            )
            remaining -= words.size
        }
        return entries
    }

    private suspend fun <T> read(
        block: () -> DictionaryResult<T>,
    ): DictionaryResult<T> = withContext(context = Dispatchers.IO) {
        try {
            if (!local.open()) {
                return@withContext DictionaryResult.Failure(error = DictionaryError.DATABASE)
            }
            block()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            DictionaryResult.Failure(error = DictionaryError.DATABASE, cause = exception)
        }
    }

    private fun variants(
        value: String,
        language: Language,
    ): List<String> {
        val collapsed = normalize(value = value)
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

    private class Group(val partOfSpeech: PartOfSpeech) {
        val words: MutableList<String> = mutableListOf()
        private val normalizedWords = HashSet<String>()

        fun add(word: String, locale: Locale) {
            if (normalizedWords.add(word.lowercase(locale = locale))) {
                words += word
            }
        }
    }
}

private fun normalize(value: String): String =
    value.trim().replace(regex = Regex(pattern = "\\s+"), replacement = " ")
