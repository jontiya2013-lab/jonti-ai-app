package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixHighest = androidx.compose.ui.graphics.Color(0xFF202A46)

private val JontiDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = TextPrimary,
    primaryContainer = DeepIndigo,
    onPrimaryContainer = TextPrimary,
    secondary = VividPurple,
    onSecondary = TextPrimary,
    secondaryContainer = DeepViolet,
    onSecondaryContainer = TextPrimary,
    tertiary = LuminousCyan,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightCanvas,
    onSurface = TextPrimary,
    surfaceVariant = DeepSlateSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightCanvas,
    surfaceContainer = DeepSlateSurface,
    surfaceContainerHigh = ElevatedSlate,
    surfaceContainerHighest = ColorMixHighest,
    outline = GlassBorder,
    outlineVariant = SubtleDivider,
    error = ErrorRose,
    onError = ObsidianBg
)

val JontiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun JontiAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JontiDarkColorScheme,
        typography = JontiTypography,
        shapes = JontiShapes,
        content = content
    )
}
