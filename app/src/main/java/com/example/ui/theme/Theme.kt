package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.WallpaperVisualState

@Immutable
data class GlassVisualConfig(
  val blurStrengthDp: Float = 20f,
  val glassAlpha: Float = 0.20f,
  val isDarkGlass: Boolean = false,
  val iconSizeDp: Float = 56f,
)

@Immutable
data class BackdropState(
  val wallpaperState: WallpaperVisualState = WallpaperVisualState(),
  val rootWidthPx: Int = 0,
  val rootHeightPx: Int = 0,
  val parallaxOffsetPx: Float = 0f,
)

val LocalGlassVisualConfig = staticCompositionLocalOf { GlassVisualConfig() }
val LocalBackdropState = staticCompositionLocalOf { BackdropState() }

private val LauncherColorScheme =
  darkColorScheme(
    primary = GlassAccentBlue,
    secondary = GlassAccentCyan,
    error = GlassAccentDestructive,
    background = Color.Transparent,
    surface = Color(0x33FFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
  )

@Composable
fun GlassHomeTheme(
  glassConfig: GlassVisualConfig = GlassVisualConfig(),
  backdropState: BackdropState = BackdropState(),
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(
    LocalGlassVisualConfig provides glassConfig,
    LocalBackdropState provides backdropState,
  ) {
    MaterialTheme(
      colorScheme = LauncherColorScheme,
      typography = GlassTypography,
      content = content,
    )
  }
}
