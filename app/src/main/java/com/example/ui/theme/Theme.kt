package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = ElegantDarkPrimary,
  onPrimary = ElegantDarkOnPrimary,
  secondary = ElegantDarkSecondary,
  onSecondary = ElegantDarkOnSecondary,
  tertiary = ElegantDarkSecondary,
  background = ElegantDarkBackground,
  surface = ElegantDarkSurface,
  surfaceVariant = ElegantDarkSurfaceVariant,
  onBackground = ElegantDarkOnBackground,
  onSurface = ElegantDarkOnSurface,
  onSurfaceVariant = ElegantDarkOnSurfaceVariant,
  outline = ElegantDarkOutline,
  error = ElegantDarkError
)

private val LightColorScheme = lightColorScheme(
  primary = PrimaryColor,
  onPrimary = Color.White,
  secondary = SecondaryColor,
  onSecondary = Color.White,
  tertiary = TertiaryColor,
  background = BackgroundColor,
  surface = SurfaceColor,
  surfaceVariant = SurfaceContainer,
  onBackground = OnSurfaceColor,
  onSurface = OnSurfaceColor,
  onSurfaceVariant = Color(0xFF454652),
  outline = OutlineColor,
  error = ErrorColor
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Set to false to enforce branding
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

