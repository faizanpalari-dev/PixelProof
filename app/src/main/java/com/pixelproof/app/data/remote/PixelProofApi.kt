package com.pixelproof.app.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import javax.inject.Inject

class PixelProofApi @Inject constructor(private val client: HttpClient) {

    // Sends the image exactly as received. We do NOT compress it again,
    // because that would damage the traces the detector looks for.
    suspend fun predict(
        bytes: ByteArray,
        fileName: String,
        mimeType: String,
        sensitivity: String
    ): ScanResponse {
        return client.submitFormWithBinaryData(
            url = "${ApiConfig.BASE_URL}/predict",
            formData = formData {
                append("sensitivity", sensitivity)
                append("image", bytes, Headers.build {
                    append(HttpHeaders.ContentType, mimeType)
                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                })
            }
        ).body()
    }
}
