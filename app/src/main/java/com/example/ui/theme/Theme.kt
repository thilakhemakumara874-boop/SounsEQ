package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SonusDarkColorScheme = darkColorScheme(
    primary = NeonLime,
    onPrimary = VoidBlack,
    primaryContainer = NeonLimeDim,
    onPrimaryContainer = TextPrimary,
    secondary = ControlCap,
    onSecondary = TextPrimary,
    secondaryContainer = PanelElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = NeonLimeBright,
    onTertiary = VoidBlack,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = ConsoleBase,
    onSurface = TextPrimary,
    surfaceVariant = PanelDark,
    onSurfaceVariant = TextSecondary,
    outline = ControlBorder,
    outlineVariant = ControlBorderSubtle,
    error = PeakRed,
    onError = TextPrimary
)

private val SonusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SonusEqTheme(
    content: @Composable () -> Unit
) {
    // Hardware console UI intentionally locks to OLED obsidian dark mode matching reference design
    MaterialTheme(
        colorScheme = SonusDarkColorScheme,
        typography = SonusTypography,
        shapes = SonusShapes,
        content = content
    )
}
