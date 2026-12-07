package com.jejakrp.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JejakRpLightColorScheme = lightColorScheme(
    primary = PrimaryPlum,
    onPrimary = Color.White,
    primaryContainer = PrimaryPink,
    onPrimaryContainer = OnPrimaryPink,
    secondary = SecondaryTeal,
    onSecondary = Color.White,
    secondaryContainer = SecondarySky,
    onSecondaryContainer = OnSecondarySky,
    tertiary = OnTertiarySage,
    onTertiary = Color.White,
    tertiaryContainer = TertiarySageContainer,
    onTertiaryContainer = OnTertiarySage,
    background = SurfaceCream,
    onBackground = InkBlack,
    surface = SurfaceCream,
    onSurface = InkBlack,
    surfaceVariant = SurfaceLow,
    onSurfaceVariant = InkVariant,
    outline = OutlineMuted,
    outlineVariant = OutlineVariant,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorCoral,
    onErrorContainer = OnErrorCoral
)

@Composable
fun JejakRpTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JejakRpLightColorScheme,
        typography = JejakRpTypography,
        shapes = JejakRpShapes,
        content = content
    )
}
