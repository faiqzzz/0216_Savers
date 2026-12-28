package com.savers.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SaversLightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = PureWhite,
    primaryContainer = MintPillSurface,
    onPrimaryContainer = MintPillText,
    secondary = DeepForestInk,
    onSecondary = PureWhite,
    secondaryContainer = MintPillSurface,
    onSecondaryContainer = MintPillText,
    tertiary = WarmGoldPro,
    onTertiary = PureWhite,
    tertiaryContainer = WarmGoldContainerLight,
    onTertiaryContainer = WarmGoldOnContainerLight,
    background = CanvasSageWhite,
    onBackground = DeepForestInk,
    surface = PureWhite,
    onSurface = DeepForestInk,
    surfaceVariant = SurfaceMutedSage,
    onSurfaceVariant = MutedSageInk,
    outline = HairlineSage,
    outlineVariant = HairlineSage,
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralContainerLight,
    onErrorContainer = CoralOnContainerLight,
)

private val SaversDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkPrimary,
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkPrimaryContainer,
    onSecondaryContainer = DarkOnPrimaryContainer,
    tertiary = WarmGoldPro,
    onTertiary = PureWhite,
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = WarmGoldContainerLight,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = CoralError,
    onError = PureWhite,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

@Composable
fun SaversTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SaversDarkColorScheme else SaversLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SaversTypography,
        content = content,
    )
}
