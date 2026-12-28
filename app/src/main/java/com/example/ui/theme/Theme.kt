package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KoinNusantaraColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = TextDarkOnGold,
    primaryContainer = GoldDeep,
    onPrimaryContainer = TextPrimary,
    secondary = EmeraldPrimary,
    onSecondary = TextPrimary,
    secondaryContainer = EmeraldDeep,
    onSecondaryContainer = TextPrimary,
    tertiary = AzureBright,
    onTertiary = NavyAbyss,
    background = NavyCanvas,
    onBackground = TextPrimary,
    surface = NavyCard,
    onSurface = TextPrimary,
    surfaceVariant = NavyCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = NavyStroke,
    error = RubyHot,
    onError = TextPrimary,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KoinNusantaraTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KoinNusantaraColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
