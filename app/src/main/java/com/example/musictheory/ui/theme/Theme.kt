package com.example.musictheory.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StudioBackground = Color(0xFF0F111A)
val StudioSurface = Color(0xFF1A1E2E)
val StudioSurfaceAlt = Color(0xFF24293E)
val AccentGold = Color(0xFFF5B041)
val AccentIndigo = Color(0xFF6C8CFF)
val InTuneEmerald = Color(0xFF2ECC71)
val TextPrimary = Color(0xFFF4F6FB)
val TextSecondary = Color(0xFFA0A8C0)

private val StudioColorScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = Color(0xFF141414),
    secondary = AccentIndigo,
    onSecondary = Color.White,
    background = StudioBackground,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceAlt,
    onSurfaceVariant = TextSecondary
)

@Composable
fun MusicTheoryStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        content = content
    )
}
