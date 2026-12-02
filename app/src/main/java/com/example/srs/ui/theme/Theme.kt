package com.example.srs.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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
        if (darkTheme) {
            darkColorScheme(
                primary = c.action,
                onPrimary = Color.White,
                background = c.background,
                onBackground = c.onSurface,
                surface = c.background,
                onSurface = c.onSurface,
                onSurfaceVariant = c.onSurfaceVariant,
                surfaceContainerHigh = c.background,
                surfaceVariant = c.selected,
                secondaryContainer = c.selected,
                outline = c.onSurfaceVariant,
                error = c.accent,
            )
        } else {
            lightColorScheme(
                primary = c.action,
                onPrimary = Color.White,
                background = c.background,
                onBackground = c.onSurface,
                surface = c.background,
                onSurface = c.onSurface,
                onSurfaceVariant = c.onSurfaceVariant,
                surfaceContainerHigh = c.background,
                surfaceVariant = c.selected,
                secondaryContainer = c.selected,
                outline = c.onSurfaceVariant,
                error = c.accent,
            )
        }
    CompositionLocalProvider(LocalSrsColors provides c) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
