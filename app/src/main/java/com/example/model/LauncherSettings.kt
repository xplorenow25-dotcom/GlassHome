package com.example.model

data class LauncherSettings(
  val blurStrength: Float = 20f,
  val glassAlpha: Float = 0.20f,
  val iconSizeDp: Float = 56f,
  val showHiddenApps: Boolean = false,
  val isDarkGlass: Boolean = false,
  val hasSeenOneUiTip: Boolean = false,
  val hasInitializedLayout: Boolean = false,
  val homePages: List<List<String>> = emptyList(),
  val dockApps: List<String> = emptyList(),
  val hiddenApps: Set<String> = emptySet(),
  val categoryOverrides: Map<String, AppCategory> = emptyMap(),
  val customBackdropPath: String? = null,
)
