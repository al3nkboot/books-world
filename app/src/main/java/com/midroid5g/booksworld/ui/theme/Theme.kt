package com.midroid5g.booksworld.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.midroid5g.booksworld.domain.ThemeMode

private val LightScheme = lightColorScheme(
    primary = Amber,
    onPrimary = Color.White,
    primaryContainer = AmberSoftLight,
    onPrimaryContainer = Color(0xFF3B2A0D),
    secondary = Color(0xFF6E6250),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEBE0CC),
    onSecondaryContainer = Color(0xFF3A3125),
    background = PaperLight,
    onBackground = InkLight,
    surface = PaperSurfaceLight,
    onSurface = InkLight,
    surfaceVariant = PaperVariantLight,
    onSurfaceVariant = InkMutedLight,
    surfaceContainer = Color(0xFFF9F2E5),
    surfaceContainerHigh = Color(0xFFF3EBDC),
    outline = Color(0xFF8C7E69),
    outlineVariant = Color(0xFFD9CDBA),
    error = Color(0xFFA3402F),
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = AmberDark,
    onPrimary = Color(0xFF3A2A0C),
    primaryContainer = AmberSoftDark,
    onPrimaryContainer = Color(0xFFF7E3BE),
    secondary = CreamMutedDark,
    onSecondary = Color(0xFF2A241B),
    secondaryContainer = Color(0xFF3A3125),
    onSecondaryContainer = CreamDark,
    background = InkDark,
    onBackground = CreamDark,
    surface = InkSurfaceDark,
    onSurface = CreamDark,
    surfaceVariant = InkVariantDark,
    onSurfaceVariant = CreamMutedDark,
    surfaceContainer = Color(0xFF251E16),
    surfaceContainerHigh = Color(0xFF2C241A),
    outline = Color(0xFF8C7F6C),
    outlineVariant = Color(0xFF443B2E),
    error = Color(0xFFF2B8AC),
    onError = Color(0xFF3A0A03),
)

@Composable
fun BooksWorldTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = BooksWorldTypography,
        content = content,
    )
}
