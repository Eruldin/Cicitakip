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
    primary = RoseGold,
    secondary = ChampagneGold,
    tertiary = LutealAmber,
    background = SlateBlack,
    surface = SlateBlack,
    onPrimary = SlateBlack,
    onSecondary = SlateBlack,
    onBackground = Color.White,
    onSurface = Color.White,
  )

private val LightColorScheme = DarkColorScheme // Standard Dark styling across both modes for premium feel

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force premium dark by default
  dynamicColor: Boolean = false, // Disable dynamic colors to enforce the Rose-Gold custom brand colors
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme // Always use premium Dark schema for CiciTakip

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
