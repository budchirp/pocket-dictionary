package dev.cankolay.pocketdictionary.android.data.network.service

import dev.cankolay.pocketdictionary.android.data.di.DictionaryDirectory
import dev.cankolay.pocketdictionary.android.data.network.client.KtorClient
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryError
import dev.cankolay.pocketdictionary.android.domain.model.DictionaryResult
import dev.cankolay.pocketdictionary.android.domain.model.PreparationProgress
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.contentLength
import io.ktor.http.isSuccess
import io.ktor.utils.io.readAvailable
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

@Singleton
class DictionaryService @Inject constructor(
    @DictionaryDirectory private val directory: File,
    private val httpClient: KtorClient,
) {
    private val databaseFile = File(directory, "dictionary.db")
    private val partialFile = File(directory, "dictionary.db.part")

    suspend fun download(
        onProgress: (PreparationProgress) -> Unit,
    ): DictionaryResult<Unit> = withContext(context = Dispatchers.IO) {
        try {
            if (directory.exists()) {
                if (!directory.isDirectory) {
                    throw StorageException(message = "Dictionary storage path is not a directory")
                }
            } else if (!directory.mkdirs() && !directory.isDirectory) {
                throw StorageException(message = "Could not create dictionary storage directory")
            }

            if (partialFile.exists() && !partialFile.delete()) {
                throw StorageException(message = "Could not remove stale partial download")
            }

            httpClient().prepareGet(
                urlString = "https://raw.githubusercontent.com/ali354126/Lexora-Dictionary/2ade1e538651218f52c414da8a917887da371df7/dictionary.db"
            ) {
                header(key = HttpHeaders.Accept, value = "application/octet-stream")
                header(key = HttpHeaders.UserAgent, value = "PocketDictionary")
            }.execute { response ->
                if (!response.status.isSuccess()) {
                    throw IOException("Unexpected HTTP status: ${response.status.value}")
                }

                val expectedBytes = 28_200_960L
                val contentLength = response.contentLength()
                if (contentLength != null && contentLength != expectedBytes) {
                    throw IntegrityException(
                        message = "Unexpected content length: $contentLength (expected $expectedBytes)"
                    )
                }

                onProgress(
                    PreparationProgress.Downloading(
                        downloadedBytes = 0L,
                        totalBytes = expectedBytes,
                    )
                )

                val digest = MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(size = 64 * 1024)
                var downloadedBytes = 0L
                val channel = response.bodyAsChannel()

                val output = try {
                    FileOutputStream(partialFile)
                } catch (exception: IOException) {
                    throw StorageException(
                        message = "Could not create dictionary file",
                        cause = exception,
                    )
                }

                output.use { fileOutput ->
                    while (true) {
                        coroutineContext.ensureActive()
                        val bytesRead = channel.readAvailable(
                            buffer = buffer,
                            offset = 0,
                            length = buffer.size,
                        )
                        if (bytesRead < 0) break
                        if (bytesRead == 0) continue

                        try {
                            fileOutput.write(buffer, 0, bytesRead)
                        } catch (exception: IOException) {
                            throw StorageException(
                                message = "Could not write dictionary file",
                                cause = exception,
                            )
                        }

                        digest.update(buffer, 0, bytesRead)
                        downloadedBytes += bytesRead
                        if (downloadedBytes > expectedBytes) {
                            throw IntegrityException(
                                message = "Downloaded more bytes than expected: $downloadedBytes"
                            )
                        }
                        onProgress(
                            PreparationProgress.Downloading(
                                downloadedBytes = downloadedBytes,
                                totalBytes = expectedBytes,
                            )
                        )
                    }
                    try {
                        fileOutput.flush()
                    } catch (exception: IOException) {
                        throw StorageException(
                            message = "Could not flush dictionary file",
                            cause = exception,
                        )
                    }
                }

                onProgress(PreparationProgress.Verifying)

                if (downloadedBytes != expectedBytes) {
                    throw IntegrityException(
                        message = "Downloaded $downloadedBytes bytes (expected $expectedBytes)"
                    )
                }

                val actualHash = digest.digest().joinToString(separator = "") { byte ->
                    (byte.toInt() and 0xFF)
                        .toString(radix = 16)
                        .padStart(length = 2, padChar = '0')
                }

                if (!actualHash.equals(
                        other = "3f6ff8f2afbbe839284e639d4931fde45da0f0ef13d7f3e518cb7514e0248257",
                        ignoreCase = true,
                    )
                ) {
                    throw IntegrityException(message = "Downloaded dictionary failed SHA-256 verification")
                }
            }

            if (databaseFile.exists() && !databaseFile.delete()) {
                throw StorageException(message = "Could not replace existing dictionary file")
            }
            if (!partialFile.renameTo(databaseFile)) {
                throw StorageException(message = "Could not move dictionary file into place")
            }
            DictionaryResult.Success(data = Unit)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: IntegrityException) {
            DictionaryResult.Failure(error = DictionaryError.INTEGRITY, cause = exception)
        } catch (exception: StorageException) {
            DictionaryResult.Failure(error = DictionaryError.STORAGE, cause = exception)
        } catch (exception: IOException) {
            DictionaryResult.Failure(error = DictionaryError.NETWORK, cause = exception)
        } catch (exception: Exception) {
            DictionaryResult.Failure(error = DictionaryError.UNKNOWN, cause = exception)
        } finally {
            partialFile.delete()
        }
    }

    private class IntegrityException(message: String) : Exception(message)

    private class StorageException(
        message: String,
        cause: Throwable? = null,
    ) : Exception(message, cause)
}
