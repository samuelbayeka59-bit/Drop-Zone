package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DropZoneDarkScheme = darkColorScheme(
    primary = SunsetAmber,
    onPrimary = ObsidianBg,
    primaryContainer = SunsetCoral,
    onPrimaryContainer = TextPrimary,
    secondary = EmeraldTactical,
    onSecondary = ObsidianBg,
    secondaryContainer = ElevatedSlateCard,
    onSecondaryContainer = TextPrimary,
    tertiary = CyanZone,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = DeepSlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSlateCard,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    error = DangerCrimson,
    onError = TextPrimary
)

private val DropZoneShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DropZoneTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DropZoneDarkScheme,
        typography = DropZoneTypography,
        shapes = DropZoneShapes,
        content = content
    )
}
