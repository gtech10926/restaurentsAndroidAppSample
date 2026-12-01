package com.gtech.samplefood.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = BrandColors.Primary,
    onPrimary = BrandColors.Surface,
    primaryContainer = BrandColors.PrimaryTint,
    onPrimaryContainer = BrandColors.PrimaryDark,
    secondary = BrandColors.Accent,
    onSecondary = BrandColors.TextDark,
    secondaryContainer = BrandColors.AccentTint,
    onSecondaryContainer = BrandColors.AccentDark,
    tertiary = BrandColors.AccentDark,
    background = BrandColors.Background,
    onBackground = BrandColors.TextDark,
    surface = BrandColors.Surface,
    onSurface = BrandColors.TextDark,
    surfaceVariant = BrandColors.Background,
    onSurfaceVariant = BrandColors.TextMuted,
    surfaceContainerLowest = BrandColors.Surface,
    surfaceContainerLow = BrandColors.Surface,
    surfaceContainer = BrandColors.Surface,
    surfaceContainerHigh = BrandColors.Surface,
    surfaceContainerHighest = BrandColors.Background,
    outline = BrandColors.Outline,
    outlineVariant = BrandColors.Divider,
    error = BrandColors.Error,
    errorContainer = BrandColors.ErrorTint,
)

/** The app ships a light theme only, as specified for the demo. */
@Composable
fun SampleFoodTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
