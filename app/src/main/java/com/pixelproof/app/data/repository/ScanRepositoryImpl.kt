package com.pixelproof.app.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.pixelproof.app.data.local.ScanDao
import com.pixelproof.app.data.local.SettingsStore
import com.pixelproof.app.data.local.toDomain
import com.pixelproof.app.data.local.toEntity
import com.pixelproof.app.data.remote.ApiConfig
import com.pixelproof.app.data.remote.PixelProofApi
import com.pixelproof.app.data.remote.ScanResponse
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.model.Verdict
import com.pixelproof.app.domain.repository.ScanRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class ScanRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: PixelProofApi,
    private val dao: ScanDao,
    private val settings: SettingsStore
) : ScanRepository {

    // When "Save scan history" is off, we keep only the latest result here.
    private var unsavedResult: ScanResult? = null

    override suspend fun scanImage(uriText: String): Result<ScanResult> = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(uriText)

            val mime = context.contentResolver.getType(uri).orEmpty()
            if (mime !in ALLOWED_TYPES) error("Please select a JPG, PNG or WebP image")

            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: error("Could not open this image")
            if (bytes.size > MAX_SIZE_BYTES) error("Image must be 20 MB or smaller")

            val fileName = getFileName(uri)

            val response = if (ApiConfig.USE_MOCK) {
                mockResponse()
            } else {
                api.predict(bytes, fileName, mime, settings.current.sensitivity)
            }

            // Keep a private copy so history thumbnails still work later.
            val folder = File(context.filesDir, "scans").apply { mkdirs() }
            val localFile = File(folder, "scan_${System.currentTimeMillis()}.img")
            localFile.writeBytes(bytes)

            var result = ScanResult(
                imageUri = Uri.fromFile(localFile).toString(),
                fileName = fileName,
                verdict = Verdict.fromServer(response.verdict),
                aiScore = response.aiScore,
                route = response.route,
                errorRate = response.errorRate,
                time = System.currentTimeMillis()
            )

            if (settings.current.saveHistory) {
                val newId = dao.insert(result.toEntity())
                result = result.copy(id = newId)
            } else {
                result = result.copy(id = UNSAVED_ID)
                unsavedResult = result
            }

            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Could not reach the server. Please check your internet."))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Something went wrong. Please try again."))
        }
    }

    override suspend fun getScan(id: Long): ScanResult? {
        return if (id == UNSAVED_ID) unsavedResult else dao.getById(id)?.toDomain()
    }

    override fun getHistory(): Flow<List<ScanResult>> =
        dao.getAll().map { list -> list.map { it.toDomain() } }

    override suspend fun clearHistory() {
        dao.deleteAll()
        withContext(Dispatchers.IO) { File(context.filesDir, "scans").deleteRecursively() }
    }

    private fun getFileName(uri: Uri): String {
        context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) return cursor.getString(0)
            }
        return "image_${System.currentTimeMillis()}"
    }

    // Fake answer so we can build and test the app before the real model is ready.
    private suspend fun mockResponse(): ScanResponse {
        delay(1500)
        val score = Random.nextInt(5, 99)
        val verdict = when {
            score >= 75 -> "ai"
            score <= 30 -> "real"
            else -> "cant_tell"
        }
        return ScanResponse(verdict, score, "WhatsApp chat", 5)
    }

    companion object {
        private const val UNSAVED_ID = -1L
        private const val MAX_SIZE_BYTES = 20 * 1024 * 1024
        private val ALLOWED_TYPES = listOf("image/jpeg", "image/png", "image/webp")
    }
}
