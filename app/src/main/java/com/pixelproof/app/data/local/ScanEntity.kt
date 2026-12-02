package com.pixelproof.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pixelproof.app.domain.model.ScanResult
import com.pixelproof.app.domain.model.Verdict

@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val imageUri: String,
    val fileName: String,
    val verdict: String,
    val aiScore: Int,
    val route: String,
    val errorRate: Int,
    val time: Long
)

fun ScanEntity.toDomain() = ScanResult(
    id = id, imageUri = imageUri, fileName = fileName,
    verdict = Verdict.valueOf(verdict), aiScore = aiScore,
    route = route, errorRate = errorRate, time = time
)

fun ScanResult.toEntity() = ScanEntity(
    id = id, imageUri = imageUri, fileName = fileName,
    verdict = verdict.name, aiScore = aiScore,
    route = route, errorRate = errorRate, time = time
)
