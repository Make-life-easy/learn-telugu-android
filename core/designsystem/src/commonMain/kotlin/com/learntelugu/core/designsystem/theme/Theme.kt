package com.learntelugu.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalAppColors provides if (darkTheme) DarkAppColors else LightAppColors,
        LocalScriptTypography provides appScriptTypography(),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = appTypography(),
            content = content,
        )
    }
}

/** `AppTheme.spacing.lg`, `AppTheme.colors.correct`, `AppTheme.script.telugu` alongside `MaterialTheme`. */
object AppTheme {
    val spacing: Spacing
        @Composable @ReadOnlyComposable
        get() = LocalSpacing.current

    val colors: AppColors
        @Composable @ReadOnlyComposable
        get() = LocalAppColors.current

    val script: AppScriptTypography
        @Composable @ReadOnlyComposable
        get() = LocalScriptTypography.current
}
