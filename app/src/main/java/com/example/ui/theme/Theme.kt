package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = ShopeeOrangeLight,
    onPrimary = Color(0xFF280B00),
    primaryContainer = Color(0xFF6B240C),
    onPrimaryContainer = Color(0xFFFFDBD0),
    secondary = Color(0xFF9FB4D9),
    onSecondary = Color(0xFF0E1B30),
    secondaryContainer = ShopeeNavySurface,
    onSecondaryContainer = Color(0xFFD7E3F8),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkRowAlt,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ShopeeOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE5DB),
    onPrimaryContainer = ShopeeOrangeDeep,
    secondary = ShopeeNavy,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE4EAF4),
    onSecondaryContainer = ShopeeNavy,
    background = CreamBackground,
    onBackground = CreamInk,
    surface = CreamSurface,
    onSurface = CreamInk,
    surfaceVariant = CreamRowAlt,
    onSurfaceVariant = CreamInkMuted,
    outline = CreamBorder,
    outlineVariant = CreamBorder,
  )

@Composable
fun KisiShopeeTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
