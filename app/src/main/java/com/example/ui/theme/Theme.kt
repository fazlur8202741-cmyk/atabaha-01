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

private val LightNavyColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = PureWhite,
    primaryContainer = IceBlueContainer,
    onPrimaryContainer = NavyPrimaryDark,
    secondary = NavySecondary,
    onSecondary = PureWhite,
    secondaryContainer = IceBlueSurface,
    onSecondaryContainer = TextPrimary,
    tertiary = VerifiedTeal,
    onTertiary = PureWhite,
    tertiaryContainer = VerifiedTealContainer,
    onTertiaryContainer = Color(0xFF064E3B),
    background = SoftAlabaster,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = IceBlueSurface,
    onSurfaceVariant = TextSecondary,
    outline = BorderSlate,
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorCrimsonContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkNavyColorScheme = darkColorScheme(
    primary = DarkSkyPrimary,
    onPrimary = NavyPrimaryDark,
    primaryContainer = DarkSkyContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = Color(0xFF9AC7FA),
    onSecondary = NavyPrimaryDark,
    secondaryContainer = DarkNavySurfaceHigh,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = Color(0xFF5EEAD4),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF134E4A),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = DarkNavyBackground,
    onBackground = DarkTextPrimary,
    surface = DarkNavySurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkNavySurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    outline = Color(0xFF28466E),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AtabahaVoterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkNavyColorScheme else LightNavyColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
