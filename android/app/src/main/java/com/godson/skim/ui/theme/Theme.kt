package com.godson.skim.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Tokens from docs/DESIGN.md that Material 3's ColorScheme has no slot for. */
@Immutable
class SkimColors(
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val onAccentSoft: Color,
    val cardDark: Color,
    val cardLight: Color,
    val onCardLight: Color,
    val dock: Color,
    val skeleton: Color,
)

private val LightSkim = SkimColors(
    accent = Color(0xFFFFE500),
    onAccent = Color(0xFF111111),
    accentSoft = Color(0xFFFFF3A6),
    onAccentSoft = Color(0xFF2E2900),
    cardDark = Color(0xFF202020),
    cardLight = Color(0xFFE9E9EC),
    onCardLight = Color(0xFF161616),
    dock = Color(0xFF000000),
    skeleton = Color(0xFFE6E6E1),
)

private val DarkSkim = SkimColors(
    accent = Color(0xFFFFE500),
    onAccent = Color(0xFF111111),
    accentSoft = Color(0xFF4A4300),
    onAccentSoft = Color(0xFFFFF1A0),
    cardDark = Color(0xFF222222),
    cardLight = Color(0xFF38393B),
    onCardLight = Color(0xFFF2F2F2),
    dock = Color(0xFF000000),
    skeleton = Color(0xFF333333),
)

// Accent is a fill only (DESIGN.md), so it is not mapped to M3 `primary`: stock
// components draw primary as text and thin lines, which fails contrast on yellow.
private val LightScheme = lightColorScheme(
    primary = Color(0xFF1A1C1B),
    onPrimary = Color(0xFFF3F3F0),
    background = Color(0xFFF3F3F0),
    onBackground = Color(0xFF1A1C1B),
    surface = Color(0xFFF3F3F0),
    onSurface = Color(0xFF1A1C1B),
    onSurfaceVariant = Color(0xFF505A56),
    outlineVariant = Color(0xFFE2E2DD),
    error = Color(0xFFB3261C),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFE0E3E1),
    onPrimary = Color(0xFF0B0B0B),
    background = Color(0xFF0B0B0B),
    onBackground = Color(0xFFE0E3E1),
    surface = Color(0xFF0B0B0B),
    onSurface = Color(0xFFE0E3E1),
    onSurfaceVariant = Color(0xFFBFC9C5),
    outlineVariant = Color(0xFF2A2A2A),
    error = Color(0xFFF2B8B5),
)

private val LocalSkimColors = staticCompositionLocalOf { LightSkim }

object SkimTheme {
    val colors: SkimColors
        @Composable @ReadOnlyComposable get() = LocalSkimColors.current
}

@Composable
fun SkimTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSkimColors provides if (darkTheme) DarkSkim else LightSkim) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            content = content,
        )
    }
}
