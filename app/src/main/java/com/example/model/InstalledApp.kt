package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

data class InstalledApp(
  val packageName: String,
  val activityName: String,
  val label: String,
  val category: AppCategory,
  val systemCategory: Int,
  val firstInstallTime: Long,
  val lastUpdateTime: Long,
  val isSystemApp: Boolean,
  val icon: ImageBitmap?,
) {
  val componentKey: String
    get() = "$packageName/$activityName"
}
