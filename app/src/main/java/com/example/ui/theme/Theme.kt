package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = NeonOrange,
    secondary = PetroleumBlue,
    tertiary = MinimalWhite,
    background = AppBackground,
    surface = DarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = MatteBlack,
    onBackground = MinimalWhite,
    onSurface = MinimalWhite,
    error = RedError,
    onError = Color.White
  )

private val NavyColorScheme =
  lightColorScheme(
    primary = PetroleumBlue,
    secondary = NeonOrange,
    tertiary = Color(0xFF00334E), // Darker navy
    background = IceWhite,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF151515),
    onSurface = Color(0xFF151515),
    error = RedError,
    onError = Color.White
  )

@Composable
fun MyApplicationTheme(isNavyTheme: Boolean = false, content: @Composable () -> Unit) {
  MaterialTheme(
      colorScheme = if (isNavyTheme) NavyColorScheme else DarkColorScheme, 
      typography = Typography, 
      content = content
  )
}
