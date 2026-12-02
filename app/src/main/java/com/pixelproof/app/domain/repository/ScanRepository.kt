package com.pixelproof.app.domain.repository

import com.pixelproof.app.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow

interface ScanRepository {
    suspend fun scanImage(uriText: String): Result<ScanResult>
    suspend fun getScan(id: Long): ScanResult?
    fun getHistory(): Flow<List<ScanResult>>
    suspend fun clearHistory()
}
