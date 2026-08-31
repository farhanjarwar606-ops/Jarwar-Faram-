package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = FarmGreenDarkPrimary,
    onPrimary = Color.Black,
    primaryContainer = FarmGreenSecondary,
    onPrimaryContainer = Color.White,
    secondary = HarvestGold,
    background = FarmDarkBackground,
    surface = FarmDarkSurface,
    surfaceVariant = Color(0xFF222620),
    onSurface = Color(0xFFE2E3DE),
    onBackground = Color(0xFFE2E3DE),
    outline = Color(0xFF42493F),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CleanPrimary,
    onPrimary = Color.White,
    primaryContainer = CleanPrimaryContainer,
    onPrimaryContainer = CleanOnPrimaryContainer,
    secondary = CleanTextSub,
    onSecondary = Color.White,
    secondaryContainer = CleanChipBg,
    onSecondaryContainer = CleanTextTitle,
    tertiary = CleanCreditGreen,
    background = CleanBackground,
    onBackground = CleanTextBody,
    surface = CleanSurface,
    onSurface = CleanTextBody,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = CleanTextMuted,
    outline = CleanBorder,
    outlineVariant = CleanBorderStrong,
  )

@Composable
fun ZamindarKhataTheme(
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  ZamindarKhataTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
