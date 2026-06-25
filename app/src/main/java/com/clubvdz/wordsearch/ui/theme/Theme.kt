package com.clubvdz.wordsearch.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.clubvdz.wordsearch.data.TextSize
import com.clubvdz.wordsearch.data.ThemeMode

/** Game-specific colours not covered by Material's scheme (grid, hints, etc.). */
data class GameColors(
    val gridLine: Color,
    val selection: Color,
    val hint: Color,
    val foundPalette: List<Color>,
)

val LocalGameColors = staticCompositionLocalOf {
    GameColors(LightGridLine, LightSelection, LightHint, listOf(LightFound1))
}

private val LightScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    secondary = LightSecondary,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = Color(0xFFF1ECE3),
    onSurfaceVariant = Color(0xFF45413A),
)

private val DarkScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    secondary = DarkSecondary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFCFCFCF),
)

@Composable
fun WordSearchTheme(
    themeMode: ThemeMode,
    textSize: TextSize,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (dark) DarkScheme else LightScheme
    val gameColors = if (dark) {
        GameColors(DarkGridLine, DarkSelection, DarkHint, listOf(DarkFound1, DarkFound2, DarkFound3, DarkFound4))
    } else {
        GameColors(LightGridLine, LightSelection, LightHint, listOf(LightFound1, LightFound2, LightFound3, LightFound4))
    }

    CompositionLocalProvider(LocalGameColors provides gameColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(textSize.scale),
            content = content,
        )
    }
}
