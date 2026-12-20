package com.aspera.space.ui.theme

import android.app.Activity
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

private val DarkColorScheme = darkColorScheme(
    primary = SoftBluePrimaryDark,
    onPrimary = Color(0xFF102A43),
    primaryContainer = Color(0xFF243B53),
    secondary = SoftBlueSecondaryDark,
    secondaryContainer = Color(0xFF334E68),
    tertiary = SoftPeachTertiaryDark,
    background = Color(0xFF101418),
    surface = Color(0xFF101418),
    surfaceContainer = Color(0xFF1A2026),
    surfaceContainerLow = Color(0xFF22394D),
    surfaceContainerHigh = Color(0xFF222831),
    surfaceVariant = Color(0xFF1A2026),
    onSurfaceVariant = Color(0xFFBCD9EE)
)

private val LightColorScheme = lightColorScheme(
    primary = SoftBluePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E3F8),
    secondary = SoftBlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9E2EC),
    tertiary = SoftPeachTertiary,
    background = Color(0xFFF8F9FA),
    surface = Color(0xFFF8F9FA),
    surfaceContainer = Color(0xFFEEF2F6),
    surfaceContainerLow = Color(0xFFB1D9FF),
    surfaceContainerHigh = Color(0xFFE8ECEF),
    surfaceVariant = Color(0xFFEEF2F6),
    onSurfaceVariant = Color(0xFF18262C)
)

@Composable
fun AsperaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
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
      content = content
    )
}
