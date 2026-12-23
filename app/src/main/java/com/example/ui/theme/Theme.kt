package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoyalCreamLightScheme = lightColorScheme(
    primary = RoyalNavy,
    onPrimary = ChampagneGold,
    primaryContainer = AntiqueGoldContainer,
    onPrimaryContainer = RoyalNavyDeep,
    secondary = CoutureGold,
    onSecondary = RoyalNavyDeep,
    secondaryContainer = SoftChampagneBg,
    onSecondaryContainer = RoyalNavyDeep,
    tertiary = BlushPinkDeep,
    onTertiary = Color.White,
    tertiaryContainer = BlushPink,
    onTertiaryContainer = RoyalNavyDeep,
    background = WarmCreamCanvas,
    onBackground = RoyalNavyDeep,
    surface = WarmCreamCard,
    onSurface = RoyalNavyDeep,
    surfaceVariant = SoftChampagneBg,
    onSurfaceVariant = MutedTaupe,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmCreamCard,
    surfaceContainer = SoftChampagneBg,
    surfaceContainerHigh = AntiqueGoldContainer,
    outline = GoldBorderLight,
    outlineVariant = Color(0xFFE7D7B7),
    error = CrimsonError,
    onError = Color.White
)

private val RoyalNavyDarkScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = RoyalNavyDeep,
    primaryContainer = RoyalNavyElevated,
    onPrimaryContainer = BrightGold,
    secondary = CoutureGold,
    onSecondary = RoyalNavyDeep,
    secondaryContainer = RoyalNavySurface,
    onSecondaryContainer = SoftIvoryInk,
    tertiary = BlushPink,
    onTertiary = RoyalNavyDeep,
    background = RoyalNavyDeep,
    onBackground = SoftIvoryInk,
    surface = RoyalNavy,
    onSurface = SoftIvoryInk,
    surfaceVariant = RoyalNavySurface,
    onSurfaceVariant = Color(0xFFCDD3E0),
    surfaceContainerLowest = RoyalNavyDeep,
    surfaceContainerLow = RoyalNavy,
    surfaceContainer = RoyalNavySurface,
    surfaceContainerHigh = RoyalNavyElevated,
    outline = Color(0xFF5A4E33),
    outlineVariant = DarkOutline,
    error = Color(0xFFE07A88),
    onError = RoyalNavyDeep
)

val PariShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun PariBoutiqueTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RoyalNavyDarkScheme else RoyalCreamLightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PariTypography,
        shapes = PariShapes,
        content = content
    )
}
