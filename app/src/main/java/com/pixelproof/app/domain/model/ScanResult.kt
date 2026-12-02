package com.pixelproof.app.domain.model

enum class Verdict(val label: String) {
    AI("AI"),
    REAL("Real"),
    CANT_TELL("Can't tell");

    companion object {
        // The server sends "ai", "real" or "cant_tell".
        fun fromServer(text: String): Verdict = when (text.lowercase()) {
            "ai" -> AI
            "real" -> REAL
            else -> CANT_TELL
        }
    }
}

data class ScanResult(
    val id: Long = 0,
    val imageUri: String,
    val fileName: String,
    val verdict: Verdict,
    val aiScore: Int,       // 0 to 100
    val route: String,      // how the image was shared, for example "WhatsApp chat"
    val errorRate: Int,     // for example 5 means "at most 5% of real images called AI"
    val time: Long
)
