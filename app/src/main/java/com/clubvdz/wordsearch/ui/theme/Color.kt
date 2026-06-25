package com.clubvdz.wordsearch.ui.theme

import androidx.compose.ui.graphics.Color

// High-contrast, warm, calm palette (spec §2). Light = paper-on-cream for tired
// eyes; Dark = a true dark theme for evening play.

// Light theme
val LightPrimary = Color(0xFF0F766E)        // deep teal — buttons, found-word ink
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondary = Color(0xFFB45309)      // warm amber accent
val LightBackground = Color(0xFFFFFBF5)     // warm cream
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF1A1A1A)      // near-black for max contrast
val LightGridLine = Color(0xFFD8D2C7)
val LightSelection = Color(0xFFFFC43D)      // selection sweep
val LightHint = Color(0xFFEA580C)           // hint highlight (distinct from found)

// Found-word highlight colours (cycled so overlapping words stay readable).
val LightFound1 = Color(0xFF14B8A6)
val LightFound2 = Color(0xFF6366F1)
val LightFound3 = Color(0xFFDB2777)
val LightFound4 = Color(0xFF65A30D)

// Dark theme
val DarkPrimary = Color(0xFF5EEAD4)         // bright teal on dark
val DarkOnPrimary = Color(0xFF06302C)
val DarkSecondary = Color(0xFFFBBF24)
val DarkBackground = Color(0xFF121212)      // true dark
val DarkSurface = Color(0xFF1E1E1E)
val DarkOnSurface = Color(0xFFF5F5F5)
val DarkGridLine = Color(0xFF3A3A3A)
val DarkSelection = Color(0xFFFBBF24)
val DarkHint = Color(0xFFFB923C)

val DarkFound1 = Color(0xFF2DD4BF)
val DarkFound2 = Color(0xFF818CF8)
val DarkFound3 = Color(0xFFF472B6)
val DarkFound4 = Color(0xFFA3E635)
