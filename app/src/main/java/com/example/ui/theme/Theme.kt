package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ZamalekRedLight,
    onPrimary = ZamalekWhite,
    secondary = ZamalekGold,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = ZamalekWhite,
    onSurface = ZamalekWhite,
    surfaceVariant = DarkBorder,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = ZamalekRed,
    onPrimary = ZamalekWhite,
    secondary = ZamalekRedDark,
    tertiary = ZamalekGold,
    background = BackgroundLight,
    surface = SurfaceLight,
    onBackground = RoyalTextDark,
    onSurface = RoyalTextDark,
    surfaceVariant = CardBorderLight,
    outline = CardBorderLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Keep Zamalek royal white/red aesthetic consistent
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
