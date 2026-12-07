package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OpenGymDarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = OnElectricLime,
    primaryContainer = ElectricLimeContainer,
    onPrimaryContainer = ElectricLime,
    secondary = NeonCyan,
    onSecondary = OnNeonCyan,
    secondaryContainer = NeonCyanContainer,
    onSecondaryContainer = NeonCyan,
    tertiary = AmberGold,
    onTertiary = OnElectricLime,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberGold,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = ElevatedCard,
    outline = SubtleBorder,
    error = EmberCoral,
    onError = TextPrimary,
    errorContainer = EmberContainer,
    onErrorContainer = EmberCoral
)

private val OpenGymLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightSurface,
    secondary = LightSecondary,
    onSecondary = LightSurface,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCard,
    onSurfaceVariant = LightTextSecondary,
    error = EmberCoral,
    onError = LightSurface
)

val OpenGymShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OpenGymTheme(
    darkTheme: Boolean = true,
    isRtlScript: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) OpenGymDarkColorScheme else OpenGymLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildOpenGymTypography(isRtlScript = isRtlScript),
        shapes = OpenGymShapes,
        content = content
    )
}
