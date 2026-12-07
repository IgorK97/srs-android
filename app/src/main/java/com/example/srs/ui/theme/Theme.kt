package com.example.srs.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalDarkTheme = compositionLocalOf { false }

/** Палитра приложения (из макетов Figma). Все цвета — только здесь. */
@Immutable
data class SrsColors(
    val topBar: Color,
    val onTopBar: Color,
    val background: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val selected: Color,
    val accent: Color,
    val action: Color,
    val actionText: Color,
    val learning: Color,
    val newCards: Color,
    val review: Color,
    val divider: Color,
)

val LightSrsColors =
    SrsColors(
        topBar = Color(0xFF2B8584),
        onTopBar = Color.White,
        background = Color.White,
        onSurface = Color(0xFF111111),
        onSurfaceVariant = Color(0xFF5F6B6B),
        selected = Color(0xFFD9EEEE),
        accent = Color(0xFFDB4171),
        action = Color(0xFF2F8F8F),
        actionText = Color(0xFF2F8F8F),
        learning = Color(0xFFC62A57),
        newCards = Color(0xFF1C6FA8),
        review = Color(0xFF1B7F44),
        divider = Color(0xFFE0E6E6),
    )

val DarkSrsColors =
    SrsColors(
        topBar = Color(0xFF2B8584),
        onTopBar = Color.White,
        background = Color(0xFF303030),
        onSurface = Color(0xFFF2F2F2),
        onSurfaceVariant = Color(0xFFB0BABA),
        selected = Color(0xFF2C3A3A),
        accent = Color(0xFFDB4171),
        action = Color(0xFF2F8F8F),
        actionText = Color(0xFF7DD7D7),
        learning = Color(0xFFDB4171),
        newCards = Color(0xFF8EC8E8),
        review = Color(0xFF7FE0A0),
        divider = Color(0xFF444C4C),
    )

val OrangeDot = Color(0xFFC9801A)
val PurpleAction = Color(0xFF6F4FD8)

val LocalSrsColors = staticCompositionLocalOf { LightSrsColors }

object Srs {
    val colors: SrsColors
        @Composable @ReadOnlyComposable
        get() = LocalSrsColors.current
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun SrsTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val c = if (darkTheme) DarkSrsColors else LightSrsColors
    val scheme =
        remember(darkTheme) {
            if (darkTheme) {
                darkColorScheme(
                    primary = c.action,
                    onPrimary = Color.White,
                    primaryContainer = c.selected,
                    onPrimaryContainer = c.onSurface,
                    inversePrimary = Color(0xFF1B6B6B),
                    secondary = c.action,
                    onSecondary = Color.White,
                    secondaryContainer = c.selected,
                    onSecondaryContainer = c.onSurface,
                    tertiary = c.accent,
                    onTertiary = Color.White,
                    tertiaryContainer = c.selected,
                    onTertiaryContainer = c.onSurface,
                    background = c.background,
                    onBackground = c.onSurface,
                    surface = c.background,
                    onSurface = c.onSurface,
                    surfaceVariant = c.selected,
                    onSurfaceVariant = c.onSurfaceVariant,
                    surfaceTint = Color.Transparent,
                    inverseSurface = Color(0xFFE6ECEC),
                    inverseOnSurface = Color(0xFF111111),
                    error = c.accent,
                    onError = Color.White,
                    errorContainer = Color(0xFF5A2A3A),
                    onErrorContainer = Color(0xFFFFD9E2),
                    outline = c.onSurfaceVariant,
                    outlineVariant = c.divider,
                    scrim = Color.Black,
                    surfaceBright = Color(0xFF454B4B),
                    surfaceDim = Color(0xFF262626),
                    surfaceContainerLowest = Color(0xFF262626),
                    surfaceContainerLow = Color(0xFF2B2B2B),
                    surfaceContainer = Color(0xFF363A3A), // dropdown menus
                    surfaceContainerHigh = Color(0xFF3C4141), // dialogs
                    surfaceContainerHighest = Color(0xFF444C4C), // text-field container, switch track
                )
            } else {
                lightColorScheme(
                    primary = c.action,
                    onPrimary = Color.White,
                    primaryContainer = c.selected,
                    onPrimaryContainer = c.onSurface,
                    inversePrimary = Color(0xFF7DD7D7),
                    secondary = c.action,
                    onSecondary = Color.White,
                    secondaryContainer = c.selected,
                    onSecondaryContainer = c.onSurface,
                    tertiary = c.accent,
                    onTertiary = Color.White,
                    tertiaryContainer = c.selected,
                    onTertiaryContainer = c.onSurface,
                    background = c.background,
                    onBackground = c.onSurface,
                    surface = c.background,
                    onSurface = c.onSurface,
                    surfaceVariant = c.selected,
                    onSurfaceVariant = c.onSurfaceVariant,
                    surfaceTint = Color.Transparent,
                    inverseSurface = Color(0xFF303030),
                    inverseOnSurface = Color(0xFFF2F2F2),
                    error = c.accent,
                    onError = Color.White,
                    errorContainer = Color(0xFFFBE3EA),
                    onErrorContainer = Color(0xFF7A1736),
                    outline = c.onSurfaceVariant,
                    outlineVariant = c.divider,
                    scrim = Color.Black,
                    surfaceBright = Color.White,
                    surfaceDim = Color(0xFFE3EAEA),
                    surfaceContainerLowest = Color.White,
                    surfaceContainerLow = Color(0xFFF6F9F9),
                    surfaceContainer = Color(0xFFF0F5F5), // dropdown menus
                    surfaceContainerHigh = c.background, // dialogs (same as before)
                    surfaceContainerHighest = Color(0xFFE6EEEE), // text-field container, switch track
                )
            }
        }
    CompositionLocalProvider(
        LocalSrsColors provides c,
        LocalDarkTheme provides darkTheme,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
