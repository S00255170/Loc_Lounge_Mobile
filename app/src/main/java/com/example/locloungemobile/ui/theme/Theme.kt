package com.example.locloungemobile.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = OnGold,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = Gold,
    secondary = ButtonGold,
    onSecondary = OnGold,
    background = Black,
    onBackground = Ivory,
    surface = Black,
    onSurface = Ivory,
    surfaceVariant = Charcoal,
    onSurfaceVariant = Sand,
    surfaceContainerLow = Charcoal,
    surfaceContainer = Charcoal,
    surfaceContainerHigh = CharcoalHigh,
    outline = Sand,
    outlineVariant = DarkLine,
    error = ErrorDark,
)

private val LightColorScheme = lightColorScheme(
    primary = DeepGold,
    onPrimary = White,
    primaryContainer = GoldContainerLight,
    onPrimaryContainer = DeepGold,
    secondary = ButtonGold,
    onSecondary = OnGold,
    background = Cream,
    onBackground = Ink,
    surface = Cream,
    onSurface = Ink,
    surfaceVariant = White,
    onSurfaceVariant = Taupe,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = CreamHigh,
    outline = Taupe,
    outlineVariant = LightLine,
    error = ErrorLight,
)

/**
 * LocLounge theme. Dynamic colour is left out on purpose so the
 * black and gold brand shows on every phone.
 */
@Composable
fun LocLoungeMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
