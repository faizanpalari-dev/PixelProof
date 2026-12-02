package com.pixelproof.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Hilt needs this class to start dependency injection for the whole app.
@HiltAndroidApp
class PixelProofApp : Application()
