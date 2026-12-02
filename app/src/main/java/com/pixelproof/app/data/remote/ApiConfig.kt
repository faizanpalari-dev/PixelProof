package com.pixelproof.app.data.remote

object ApiConfig {
    // Keep this true until Sher's server is ready. Then set it to false.
    val USE_MOCK = true

    // 10.0.2.2 means "my computer" when you run the app on the emulator.
    // On a real phone, use your computer's IP or the deployed server URL.
    const val BASE_URL = "http://10.0.2.2:8000"
}
