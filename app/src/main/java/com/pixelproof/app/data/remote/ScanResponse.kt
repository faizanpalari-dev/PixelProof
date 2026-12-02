package com.pixelproof.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// This is the JSON that Sher's /predict endpoint should send back.
// Example: {"verdict":"ai","ai_score":87,"route":"WhatsApp chat","error_rate":5}
@Serializable
data class ScanResponse(
    val verdict: String,
    @SerialName("ai_score") val aiScore: Int,
    val route: String,
    @SerialName("error_rate") val errorRate: Int
)
