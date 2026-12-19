package dev.cankolay.pocketdictionary.android.data.local.service

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import dev.cankolay.pocketdictionary.android.data.di.DictionaryDirectory
import dev.cankolay.pocketdictionary.android.data.local.model.SearchEntry
import dev.cankolay.pocketdictionary.android.data.local.model.WordEntry
import dev.cankolay.pocketdictionary.android.domain.model.Language
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DictionaryLocalService @Inject constructor(
    @DictionaryDirectory directory: File,
) {
    private val file = File(directory, "dictionary.db")

    @Volatile
    private var database: SQLiteDatabase? = null

    fun open(): Boolean {
        if (database?.isOpen == true) return true
        close()
        if (!file.isFile || file.length() != 28_200_960L) return false

        return try {
            val opened = SQLiteDatabase.openDatabase(
                file.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY,
            )
            if (hasSchema(database = opened)) {
                database = opened
                true
            } else {
                opened.close()
                false
            }
        } catch (_: SQLiteException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    fun close() {
        try {
            database?.close()
        } catch (_: SQLiteException) {
        }
        database = null
    }

    fun delete() {
        close()
        file.delete()
    }

    internal fun query(
        table: String,
        source: Language,
        variants: List<String>,
        limit: Int? = null,
    ): List<WordEntry> {
        if (variants.isEmpty()) return emptyList()
        val columns = columns(source = source)
        val placeholders = variants.joinToString(separator = ",") { "?" }
        val limitClause = limit?.let { value -> " LIMIT $value" }.orEmpty()
        val statement =
            "SELECT ${columns.translation}, pos FROM $table" +
                " WHERE ${columns.source} IN ($placeholders)" +
                " ORDER BY rowid$limitClause"
        return requireDatabase().rawQuery(statement, variants.toTypedArray()).use { cursor ->
            cursor.readEntries()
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
        val maximumResults = limit.coerceIn(minimumValue = 1, maximumValue = 50)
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
                ORDER BY 1 LIMIT $maximumResults
            """.trimIndent()
            database.rawQuery(
                statement,
                arrayOf(prefix, upperBound, prefix, upperBound),
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val word = cursor.getString(0)
                    if (!word.isNullOrBlank()) {
                        val normalizedWord = word.lowercase(locale = locale)
                        if (normalizedWord !in words) {
                            words[normalizedWord] = word
                        }
                    }
                }
            }
        }

        return words.values.mapNotNull { word ->
            val translation = findTranslation(
                database = database,
                columns = columns,
                word = word,
            )
            translation?.let { value ->
                SearchEntry(word = word, translation = value)
            }
        }
    }

    private fun findTranslation(
        database: SQLiteDatabase,
        columns: Columns,
        word: String,
    ): String? {
        for (table in listOf("dictionary", "translations")) {
            val statement =
                "SELECT ${columns.translation} FROM $table" +
                    " WHERE ${columns.source} = ? AND ${columns.translation} != ''" +
                    " ORDER BY rowid LIMIT 1"
            database.rawQuery(statement, arrayOf(word)).use { cursor ->
                if (cursor.moveToFirst()) {
                    val translation = cursor.getString(0)?.trim()
                    if (!translation.isNullOrEmpty()) return translation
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

    private fun Cursor.readEntries(): List<WordEntry> {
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
        val schema = mapOf(
            "dictionary" to setOf("english", "turkish", "pos"),
            "translations" to setOf("english", "turkish", "pos"),
        )
        for ((table, requiredColumns) in schema) {
            val foundColumns = mutableSetOf<String>()
            database.rawQuery("PRAGMA table_info($table)", null).use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow("name")
                while (cursor.moveToNext()) {
                    foundColumns += cursor.getString(nameIndex).orEmpty()
                }
            }
            if (!foundColumns.containsAll(requiredColumns)) return false
        }
        return true
    }

    private data class Columns(
        val source: String,
        val translation: String,
    )
}
