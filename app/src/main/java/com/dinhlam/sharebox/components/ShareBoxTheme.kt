package com.dinhlam.sharebox.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.dinhlam.sharebox.R

/**
 * Uses the resource palette and keeps content clear of system bars, cutouts, and the IME.
 * Embedded Compose views whose host already handles insets should disable [applySafeArea].
 */
@Composable
fun ShareBoxTheme(
    typography: Typography = TextStyles.typography,
    shapes: Shapes = MaterialTheme.shapes,
    applySafeArea: Boolean = true,
    content: @Composable () -> Unit,
) {
    val defaults = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val colors = defaults.copy(
        primary = colorResource(R.color.md_theme_primary),
        onPrimary = colorResource(R.color.md_theme_onPrimary),
        primaryContainer = colorResource(R.color.md_theme_primaryContainer),
        onPrimaryContainer = colorResource(R.color.md_theme_onPrimaryContainer),
        secondary = colorResource(R.color.md_theme_secondary),
        onSecondary = colorResource(R.color.md_theme_onSecondary),
        secondaryContainer = colorResource(R.color.md_theme_secondaryContainer),
        onSecondaryContainer = colorResource(R.color.md_theme_onSecondaryContainer),
        tertiary = colorResource(R.color.md_theme_tertiary),
        onTertiary = colorResource(R.color.md_theme_onTertiary),
        tertiaryContainer = colorResource(R.color.md_theme_tertiaryContainer),
        onTertiaryContainer = colorResource(R.color.md_theme_onTertiaryContainer),
        error = colorResource(R.color.md_theme_error),
        onError = colorResource(R.color.md_theme_onError),
        errorContainer = colorResource(R.color.md_theme_errorContainer),
        onErrorContainer = colorResource(R.color.md_theme_onErrorContainer),
        background = colorResource(R.color.md_theme_background),
        onBackground = colorResource(R.color.md_theme_onBackground),
        surface = colorResource(R.color.md_theme_surface),
        onSurface = colorResource(R.color.md_theme_onSurface),
        surfaceVariant = colorResource(R.color.md_theme_surfaceVariant),
        onSurfaceVariant = colorResource(R.color.md_theme_onSurfaceVariant),
        outline = colorResource(R.color.md_theme_outline),
        inverseSurface = colorResource(R.color.md_theme_inverseSurface),
        inverseOnSurface = colorResource(R.color.md_theme_inverseOnSurface),
        inversePrimary = colorResource(R.color.md_theme_inversePrimary),
        surfaceTint = colorResource(R.color.md_theme_primary),
        // Reuse the existing neutral palette for Material 3 roles without separate XML tokens.
        outlineVariant = colorResource(R.color.md_theme_outline),
        scrim = colorResource(android.R.color.black),
        surfaceBright = colorResource(R.color.md_theme_surface),
        surfaceDim = colorResource(R.color.md_theme_surfaceVariant),
        surfaceContainer = colorResource(R.color.md_theme_surfaceVariant),
        surfaceContainerHigh = colorResource(R.color.md_theme_surfaceVariant),
        surfaceContainerHighest = colorResource(R.color.md_theme_surfaceVariant),
        surfaceContainerLow = colorResource(R.color.md_theme_surface),
        surfaceContainerLowest = colorResource(R.color.md_theme_surface),
    )

    MaterialTheme(colorScheme = colors, typography = typography, shapes = shapes) {
        CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
            Box(modifier = if (applySafeArea) Modifier.safeDrawingPadding() else Modifier) {
                content()
            }
        }
    }
}
