package com.learntelugu.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LightAppColors = AppColors(
    isDark = false,
    streak = Color(0xFFFF6D00),
    correct = Color(0xFF2E7D32),
    correctContainer = Color(0xFFE3F4E4),
    wrong = Color(0xFFC62828),
    wrongContainer = Color(0xFFFCE4E4),
)

internal val DarkAppColors = AppColors(
    isDark = true,
    streak = Color(0xFFFF8A3D),
    correct = Color(0xFF81C784),
    correctContainer = Color(0xFF1E3A21),
    wrong = Color(0xFFEF9A9A),
    wrongContainer = Color(0xFF4A1C1C),
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

internal val LightColors = appColorScheme(
    dark = false,
    primary = Color(0xFF0288D1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6EEFB),
    secondary = Color(0xFFFF9800),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFF1CC),
    background = Color(0xFFF4FAFE),
    card = Color(0xFFFFFFFF),
    variant = Color(0xFFE6F0F7),
    outline = Color(0xFFCFE0EC),
    text = Color(0xFF12202B),
    textSecondary = Color(0xFF53677A),
    colors = LightAppColors,
)

internal val DarkColors = appColorScheme(
    dark = true,
    primary = Color(0xFF6CC3F5),
    onPrimary = Color(0xFF00344F),
    primaryContainer = Color(0xFF004B72),
    secondary = Color(0xFFFFB74D),
    onSecondary = Color(0xFF452B00),
    secondaryContainer = Color(0xFF5C3F00),
    background = Color(0xFF0E1A23),
    card = Color(0xFF16242F),
    variant = Color(0xFF213140),
    outline = Color(0xFF344858),
    text = Color(0xFFE3EEF5),
    textSecondary = Color(0xFF9FB3C4),
    colors = DarkAppColors,
)

@Suppress("LongParameterList")
private fun appColorScheme(
    dark: Boolean,
    primary: Color,
    onPrimary: Color,
    primaryContainer: Color,
    secondary: Color,
    onSecondary: Color,
    secondaryContainer: Color,
    background: Color,
    card: Color,
    variant: Color,
    outline: Color,
    text: Color,
    textSecondary: Color,
    colors: AppColors,
): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = text,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = text,
        tertiary = colors.streak,
        onTertiary = onPrimary,
        background = background,
        onBackground = text,
        surface = card,
        onSurface = text,
        surfaceVariant = variant,
        onSurfaceVariant = textSecondary,
        // Read by cards, menus, dialogs and the nav bar; Material's defaults are purple-tinted.
        surfaceContainerLowest = card,
        surfaceContainerLow = card,
        surfaceContainer = card,
        surfaceContainerHigh = card,
        surfaceContainerHighest = variant,
        surfaceBright = card,
        surfaceDim = background,
        surfaceTint = primary,
        outline = outline,
        outlineVariant = outline,
        error = colors.wrong,
        onError = onPrimary,
        errorContainer = colors.wrongContainer,
        onErrorContainer = text,
    )
}

/** App colors with no Material 3 slot. The rest live in `MaterialTheme.colorScheme`. */
@Immutable
data class AppColors(
    val isDark: Boolean,
    val streak: Color,
    val correct: Color,
    val correctContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
)
