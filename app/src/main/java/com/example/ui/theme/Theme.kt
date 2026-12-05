package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BlueVioletColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = OnDarkPrimary,
    primaryContainer = ElectricIndigo,
    onPrimaryContainer = OnDarkPrimary,
    secondary = VividViolet,
    onSecondary = OnDarkPrimary,
    secondaryContainer = UltravioletSticker,
    onSecondaryContainer = OnDarkPrimary,
    tertiary = NeonCyanEye,
    onTertiary = DeepIndigoBg,
    background = DeepIndigoBg,
    onBackground = OnDarkPrimary,
    surface = SurfaceCardDark,
    onSurface = OnDarkPrimary,
    surfaceVariant = SurfaceCardElevated,
    onSurfaceVariant = OnDarkSecondary,
    outline = SurfaceCardBorder,
    error = MissRose,
    onError = OnDarkPrimary
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun LadushkiBioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BlueVioletColorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
