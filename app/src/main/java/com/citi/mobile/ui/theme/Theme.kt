package com.citi.mobile.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CitiColorScheme = lightColorScheme(
    primary = CitiBlue,
    onPrimary = CitiSurface,
    primaryContainer = CitiBlueTint,
    onPrimaryContainer = CitiNavy,
    secondary = CitiNavy,
    onSecondary = CitiSurface,
    secondaryContainer = CitiBlueTint,
    onSecondaryContainer = CitiNavy,
    tertiary = CitiRed,
    onTertiary = CitiSurface,
    background = CitiBackground,
    onBackground = CitiInk,
    surface = CitiSurface,
    onSurface = CitiInk,
    surfaceVariant = CitiBackground,
    onSurfaceVariant = CitiInkMuted,
    outline = CitiOutline,
    outlineVariant = CitiDivider,
    error = CitiError,
    onError = CitiSurface,
    errorContainer = CitiErrorTint,
)

val CitiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CitiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CitiColorScheme,
        typography = CitiTypography,
        shapes = CitiShapes,
        content = content,
    )
}
