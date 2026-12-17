package com.example.lansiacare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LansiaCareColorScheme = lightColorScheme(
    primary = CareBlue,
    onPrimary = Color.White,
    primaryContainer = CareBlueSoft,
    onPrimaryContainer = CareBlueDark,
    secondary = CareBlueDark,
    onSecondary = Color.White,
    secondaryContainer = CareBlueTint,
    onSecondaryContainer = TextPrimary,
    tertiary = StatusNormal,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = CareBlueSoft,
    onSurfaceVariant = TextSecondary,
    outline = CareBorder,
    error = StatusHigh,
    onError = Color.White,
    errorContainer = StatusHighBg,
    onErrorContainer = StatusHigh
)

@Composable
fun LansiaCareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LansiaCareColorScheme,
        typography = Typography,
        content = content
    )
}
