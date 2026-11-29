package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val InacapDarkColorScheme = darkColorScheme(
    primary = InacapRedBright,
    onPrimary = Color.White,
    primaryContainer = InacapRedDark,
    onPrimaryContainer = Color.White,
    secondary = InacapDarkSurfaceElevated,
    onSecondary = Color(0xFFF3F4F6),
    secondaryContainer = Color(0xFF2D313A),
    onSecondaryContainer = Color(0xFFE5E7EB),
    tertiary = IoTManualAmberLight,
    onTertiary = InacapCharcoal,
    background = InacapCharcoal,
    onBackground = Color(0xFFF3F4F6),
    surface = InacapDarkSurface,
    onSurface = Color(0xFFF9FAFB),
    surfaceVariant = InacapDarkSurfaceElevated,
    onSurfaceVariant = Color(0xFFA6AEBC),
    outline = Color(0xFF4B5260),
    outlineVariant = InacapDarkOutline,
    error = IoTOccupiedRedLight,
    onError = Color(0xFF3B0909)
)

private val InacapLightColorScheme = lightColorScheme(
    primary = InacapRed,
    onPrimary = Color.White,
    primaryContainer = InacapRedContainer,
    onPrimaryContainer = OnInacapRedContainer,
    secondary = InacapCharcoal,
    onSecondary = Color.White,
    secondaryContainer = InacapDarkSurface,
    onSecondaryContainer = Color.White,
    tertiary = IoTManualAmber,
    onTertiary = Color.White,
    background = InacapLightBackground,
    onBackground = InacapCharcoal,
    surface = InacapCardSurface,
    onSurface = InacapCharcoal,
    surfaceVariant = InacapSurfaceVariant,
    onSurfaceVariant = InacapSlate,
    outline = Color(0xFF9CA3AF),
    outlineVariant = InacapLightOutline,
    error = IoTOccupiedRed,
    onError = Color.White
)

val InacapShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun InacapIoTTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) InacapDarkColorScheme else InacapLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = InacapShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    InacapIoTTheme(darkTheme = darkTheme, content = content)
}
