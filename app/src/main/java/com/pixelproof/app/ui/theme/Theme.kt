package com.pixelproof.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colors copied from Mazhar's prototype.
val Bg = Color(0xFF090D12)
val Panel = Color(0xFF141B24)
val Line = Color(0xFF252F3B)
val TextMain = Color(0xFFF4F7FB)
val Muted = Color(0xFF8994A3)
val Lime = Color(0xFFC8FF2E)
val OnLime = Color(0xFF121900)
val Red = Color(0xFFFF646B)
val Gold = Color(0xFFFFC45D)

private val AppColors = darkColorScheme(
    primary = Lime,
    onPrimary = OnLime,
    background = Bg,
    onBackground = TextMain,
    surface = Panel,
    onSurface = TextMain,
    surfaceVariant = Panel,
    onSurfaceVariant = Muted,
    outline = Line,
    error = Red
)

// The design is dark only, so we always use the dark colors.
@Composable
fun PixelProofTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}
