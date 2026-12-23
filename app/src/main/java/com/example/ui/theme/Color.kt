package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Pari Boutique Neemuch — Royal Midnight Navy, Warm Cream & Champagne Gold Palette
val RoyalNavyDeep = Color(0xFF050E1E)
val RoyalNavy = Color(0xFF08162E)
val RoyalNavySurface = Color(0xFF0D1F3F)
val RoyalNavyElevated = Color(0xFF142B52)

val WarmCreamCanvas = Color(0xFFFBF3E4)
val WarmCreamCard = Color(0xFFFDF8EE)
val SoftChampagneBg = Color(0xFFF5E8D0)
val GoldBorderLight = Color(0xFFD6B265)

val CoutureGold = Color(0xFFC79B3B)
val ChampagneGold = Color(0xFFE7C66E)
val BrightGold = Color(0xFFF6DF97)
val AntiqueGold = Color(0xFFA87D24)
val AntiqueGoldContainer = Color(0xFFF5E5BC)

val BlushPink = Color(0xFFF3D5DC)
val BlushPinkDeep = Color(0xFFC97B90)

val ObsidianBlack = Color(0xFF0E1320)
val CharcoalInk = Color(0xFF1F2430)
val MutedTaupe = Color(0xFF5D564B)

val EmeraldSuccess = Color(0xFF1E8A56)
val CrimsonError = Color(0xFFB3394A)
val WhatsAppGreen = Color(0xFF1DB954)
val InstagramPink = Color(0xFFE1306C)

// Velvet Noir Dark Mode aliases
val MidnightCharcoal = RoyalNavyDeep
val VelvetDarkSurface = RoyalNavy
val VelvetCard = RoyalNavySurface
val SoftIvoryInk = Color(0xFFFDF7EC)
val DarkOutline = Color(0xFF334568)

val GoldButtonBrush: Brush = Brush.horizontalGradient(
    colors = listOf(Color(0xFFCFA243), Color(0xFFF3D785), Color(0xFFD5A644))
)

val RoyalNavyGradient: Brush = Brush.verticalGradient(
    colors = listOf(RoyalNavyDeep, RoyalNavy, RoyalNavySurface)
)
