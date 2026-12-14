package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DeepPurplePrimary,
    onPrimary = OnDeepPurple,
    primaryContainer = DeepPurpleContainer,
    onPrimaryContainer = OnDeepPurpleContainer,
    secondary = BerryRoseSecondary,
    onSecondary = OnBerryRose,
    secondaryContainer = BerryRoseContainer,
    onSecondaryContainer = OnBerryRoseContainer,
    tertiary = LilacGlowTertiary,
    onTertiary = OnLilacGlow,
    tertiaryContainer = LilacContainer,
    onTertiaryContainer = OnLilacContainer,
    background = ObsidianPlumBg,
    onBackground = OnPlum,
    surface = ObsidianPlumSurface,
    onSurface = OnPlum,
    surfaceVariant = ObsidianPlumSurfaceHigh,
    onSurfaceVariant = OnPlumMuted,
    surfaceContainerLow = ObsidianPlumSurface,
    surfaceContainer = ObsidianPlumSurfaceHigh,
    surfaceContainerHigh = ObsidianPlumSurfaceHighest,
    outline = PlumOutline,
    outlineVariant = ObsidianPlumSurfaceHighest,
    error = ErrorRed,
    onError = OnErrorRed,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBg,
    onBackground = OnLight,
    surface = LightSurface,
    onSurface = OnLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = OnLightMuted,
    outline = LightOutline,
    error = ErrorRed,
    onError = OnErrorRed,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TreinoToonTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
