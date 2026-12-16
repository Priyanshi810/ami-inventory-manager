package com.ami.inventory.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = InkBlack,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFF3F4F6),
    onPrimaryContainer = InkBlack,
    secondary = BrandGreen,
    onSecondary = PureWhite,
    secondaryContainer = BrandGreenContainer,
    onSecondaryContainer = BrandOnGreenContainer,
    tertiary = BrandAmber,
    background = PureWhite,
    surface = PureWhite,
    surfaceVariant = PureWhite,
    onBackground = TextPrimaryLight,
    onSurface = TextPrimaryLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorderLight,
    error = BrandRed,
    errorContainer = BrandRedContainer,
    onErrorContainer = BrandRed
)

@Composable
fun AMIInventoryManagerTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
