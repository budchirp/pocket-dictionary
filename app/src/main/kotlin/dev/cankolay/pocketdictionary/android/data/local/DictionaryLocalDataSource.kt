package dev.cankolay.pocketdictionary.android.data.local

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import dev.cankolay.pocketdictionary.android.data.di.DictionaryDirectory
import dev.cankolay.pocketdictionary.android.domain.model.Language
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

internal data class WordEntry(
    val word: String,
    val partOfSpeech: String,
)

internal data class SearchEntry(
    val word: String,
    val translation: String,
)

@Singleton
class DictionaryLocalDataSource @Inject constructor(
    @DictionaryDirectory directory: File,
) {
    private val databaseFile = File(directory, "dictionary.db")

    @Volatile
    private var database: SQLiteDatabase? = null

    @Synchronized
    internal fun hasExpectedSize(): Boolean =
        databaseFile.isFile && databaseFile.length() == 28_200_960L

    @Synchronized
    internal fun isOpen(): Boolean = database?.isOpen == true

    @Synchronized
    internal fun close() {
        try {
            database?.close()
        } catch (_: SQLiteException) {
        }
        database = null
    }

    @Synchronized
    internal fun deleteFile() {
        databaseFile.delete()
    }

    @Synchronized
    internal fun openAndValidate(): Boolean {
        close()
        if (!databaseFile.isFile) return false

        return try {
            val opened = SQLiteDatabase.openDatabase(
                databaseFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY,
            )
            if (hasSchema(database = opened)) {
                database = opened
                true
            } else {
                try {
                    opened.close()
                } catch (_: SQLiteException) {
                }
                false
            }
        } catch (_: SQLiteException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    internal fun translations(
        source: Language,
        variants: List<String>,
    ): List<WordEntry> {
        if (variants.isEmpty()) return emptyList()
        val columns = columns(source = source)
        return queryWordEntries(
            table = "translations",
            wordColumn = columns.translation,
            filterColumn = columns.source,
            filterValues = variants,
        )
    }

    internal fun dictionaryRows(
        source: Language,
        variants: List<String>,
    ): List<WordEntry> {
        if (variants.isEmpty()) return emptyList()
        val columns = columns(source = source)
        if (source == Language.EN) {
            return queryWordEntries(
                table = "dictionary",
                wordColumn = columns.translation,
                filterColumn = columns.source,
                filterValues = variants,
            )
        }

        val placeholders = variants.joinToString(separator = ",") { "?" }
        val statement = buildString {
            append("SELECT ${columns.translation}, pos FROM dictionary")
            append(" WHERE ${columns.source} IN ($placeholders)")
            // These rows are mostly surnames/given names, abbreviations and single characters.
            append(" AND pos NOT IN ('name', 'abbrev', 'character')")
            append(" ORDER BY rowid")
            append(" LIMIT 200")
        }
        return requireDatabase().rawQuery(statement, variants.toTypedArray()).use { cursor ->
            cursor.readWordEntries()
        }
    }

    internal fun search(
        source: Language,
        prefixes: List<String>,
        limit: Int,
    ): List<SearchEntry> {
        if (prefixes.isEmpty()) return emptyList()
        val columns = columns(source = source)
        val database = requireDatabase()
        val maximum = limit.coerceIn(minimumValue = 1, maximumValue = 50)
        val locale = source.locale
        val words = LinkedHashMap<String, String>()

        for (prefix in prefixes) {
            val upperBound = prefix + "\uFFFF"
            val statement = """
                SELECT ${columns.source} FROM translations
                WHERE ${columns.source} >= ? AND ${columns.source} < ?
                UNION
                SELECT ${columns.source} FROM dictionary
                WHERE ${columns.source} >= ? AND ${columns.source} < ?
                ORDER BY 1 LIMIT $maximum
            """.trimIndent()
            database.rawQuery(
                statement,
                arrayOf(prefix, upperBound, prefix, upperBound),
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val word = cursor.getString(0)
                    if (!word.isNullOrBlank()) {
                        val key = word.lowercase(locale = locale)
                        if (key !in words) {
                            words[key] = word
                        }
                    }
                }
            }
        }

        return words.values.mapNotNull { word ->
            val translation = preview(
                database = database,
                columns = columns,
                word = word,
            )
            translation?.let { value ->
                SearchEntry(word = word, translation = value)
            }
        }
    }

    private fun preview(
        database: SQLiteDatabase,
        columns: Columns,
        word: String,
    ): String? {
        val tables = listOf("dictionary", "translations")
        for (table in tables) {
            val statement =
                "SELECT ${columns.translation} FROM $table" +
                    " WHERE ${columns.source} = ? AND ${columns.translation} != ''" +
                    " ORDER BY rowid LIMIT 1"
            database.rawQuery(statement, arrayOf(word)).use { cursor ->
                if (cursor.moveToFirst()) {
                    val value = cursor.getString(0)?.trim()
                    if (!value.isNullOrEmpty()) return value
                }
            }
        }
        return null
    }

    private fun columns(source: Language): Columns =
        when (source) {
            Language.EN -> Columns(source = "english", translation = "turkish")
            Language.TR -> Columns(source = "turkish", translation = "english")
        }

    private fun queryWordEntries(
        table: String,
        wordColumn: String,
        filterColumn: String,
        filterValues: List<String>,
    ): List<WordEntry> {
        val placeholders = filterValues.joinToString(separator = ",") { "?" }
        val statement = "SELECT $wordColumn, pos FROM $table" +
            " WHERE $filterColumn IN ($placeholders)" +
            " ORDER BY rowid"
        return requireDatabase().rawQuery(statement, filterValues.toTypedArray()).use { cursor ->
            cursor.readWordEntries()
        }
    }

    private fun Cursor.readWordEntries(): List<WordEntry> {
        val result = ArrayList<WordEntry>(count)
        while (moveToNext()) {
            val word = getString(0)
            val partOfSpeech = getString(1)
            if (!word.isNullOrBlank() && !partOfSpeech.isNullOrBlank()) {
                result += WordEntry(word = word, partOfSpeech = partOfSpeech)
            }
        }
        return result
    }

    private fun requireDatabase(): SQLiteDatabase =
        database?.takeIf { opened -> opened.isOpen }
            ?: throw IllegalStateException("Dictionary database is not open")

    private fun hasSchema(database: SQLiteDatabase): Boolean {
        val requiredColumns = mapOf(
            "dictionary" to setOf("english", "turkish", "pos"),
            "translations" to setOf("english", "turkish", "pos"),
        )
        for ((table, columns) in requiredColumns) {
            val foundColumns = mutableSetOf<String>()
            database.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) {
                    foundColumns += cursor.getString(nameIndex).orEmpty()
                }
            }
            if (!foundColumns.containsAll(columns)) return false
        }
        return true
    }

    private data class Columns(
        val source: String,
        val translation: String,
    )
}
