package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SbblLightColorScheme = lightColorScheme(
    primary = BrandGold,
    onPrimary = BrandBlack,
    primaryContainer = BrandGoldSoft,
    onPrimaryContainer = BrandGoldDark,
    secondary = BrandBlack,
    onSecondary = Color.White,
    secondaryContainer = AiBlueSoft,
    onSecondaryContainer = AiBlue,
    tertiary = AiBlue,
    onTertiary = Color.White,
    background = BrandCanvas,
    onBackground = BrandBlack,
    surface = BrandSurfaceCard,
    onSurface = BrandBlack,
    surfaceVariant = Color(0xFFEEEEEE),
    onSurfaceVariant = BrandMuted,
    outline = BrandLine,
    outlineVariant = Color(0xFFECECEC),
    error = StatusRed,
    onError = Color.White,
    errorContainer = StatusRedSoft,
    onErrorContainer = StatusRedText
)

val SbblShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SbblTheme(
    content: @Composable () -> Unit
) {
    // Keep the distinctive matte black + royal gold brand aesthetic consistent
    MaterialTheme(
        colorScheme = SbblLightColorScheme,
        typography = SbblTypography,
        shapes = SbblShapes,
        content = content
    )
}
