package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = RydYellow,
    onPrimary = RydBlack,
    primaryContainer = RydYellowDarkContainer,
    onPrimaryContainer = RydYellowSoft,
    secondary = RydGreenLight,
    onSecondary = RydBlack,
    secondaryContainer = RydDarkSurface,
    onSecondaryContainer = Color(0xFFDCFCE7),
    background = RydBlack,
    onBackground = RydPureWhite,
    surface = RydCharcoal,
    onSurface = RydPureWhite,
    surfaceVariant = RydDarkSurface,
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = RydDarkOutline,
    error = CoralErrorDark,
    onError = RydBlack,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = RydYellow,
    onPrimary = RydBlack,
    primaryContainer = RydYellowSoft,
    onPrimaryContainer = RydBlack,
    secondary = RydGreen,
    onSecondary = RydPureWhite,
    secondaryContainer = RydSurfaceMuted,
    onSecondaryContainer = RydBlack,
    background = RydPureWhite,
    onBackground = RydBlack,
    surface = RydPureWhite,
    onSurface = RydBlack,
    surfaceVariant = RydSurfaceMuted,
    onSurfaceVariant = RydInkMuted,
    outline = RydLightOutline,
    error = CoralError,
    onError = RydPureWhite,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = AppShapes,
    content = content,
  )
}
