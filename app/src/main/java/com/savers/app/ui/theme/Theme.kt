package com.savers.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SaversLightColorScheme = lightColorScheme(
    primary = DeepEmerald,
    onPrimary = PureWhite,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = EmeraldOnContainerLight,
    secondary = MintSecondary,
    onSecondary = PureWhite,
    secondaryContainer = MintContainerLight,
    tertiary = WarmGoldPro,
    tertiaryContainer = WarmGoldContainerLight,
    background = SoftAlabaster,
    onBackground = TextPrimaryLight,
    surface = PureWhite,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderSlate,
    error = CoralError,
    errorContainer = CoralContainerLight,
)

private val SaversDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = EmeraldContainerLight,
    secondary = MintSecondary,
    tertiary = WarmGoldPro,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkBorder,
    error = CoralError,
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
