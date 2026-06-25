package com.clubvdz.wordsearch.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Builds a Material typography whose sizes scale with the user's chosen text
 * size (spec §2). Base sizes are already larger than Material defaults because
 * the whole product is "large print".
 */
fun appTypography(scale: Float): Typography {
    fun sp(base: Float) = (base * scale).sp
    return Typography(
        displayLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = sp(40f), lineHeight = sp(48f)),
        headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = sp(32f), lineHeight = sp(40f)),
        headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = sp(28f), lineHeight = sp(36f)),
        headlineSmall = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = sp(24f), lineHeight = sp(32f)),
        titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = sp(22f), lineHeight = sp(30f)),
        titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = sp(20f), lineHeight = sp(28f)),
        bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = sp(20f), lineHeight = sp(28f)),
        bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = sp(18f), lineHeight = sp(26f)),
        labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = sp(20f), lineHeight = sp(26f)),
        labelMedium = TextStyle(fontWeight = FontWeight.Medium, fontSize = sp(16f), lineHeight = sp(22f)),
    )
}
