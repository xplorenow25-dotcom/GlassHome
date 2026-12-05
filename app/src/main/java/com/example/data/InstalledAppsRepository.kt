package com.example.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCategory
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

  private val packageManager: PackageManager = context.packageManager

  fun observePackageChanges(): Flow<Unit> = callbackFlow {
    val receiver =
      object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
          trySend(Unit)
        }
      }
    val filter =
      IntentFilter().apply {
        addAction(Intent.ACTION_PACKAGE_ADDED)
        addAction(Intent.ACTION_PACKAGE_REMOVED)
        addAction(Intent.ACTION_PACKAGE_CHANGED)
        addAction(Intent.ACTION_PACKAGE_REPLACED)
        addDataScheme("package")
      }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
    } else {
      @Suppress("DEPRECATION")
      context.registerReceiver(receiver, filter)
    }
    trySend(Unit)
    awaitClose {
      runCatching { context.unregisterReceiver(receiver) }
    }
  }

  suspend fun loadInstalledApps(overrides: Map<String, AppCategory>): List<InstalledApp> =
    withContext(Dispatchers.IO) {
      val launchIntent =
        Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }

      val resolveInfos: List<ResolveInfo> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          packageManager.queryIntentActivities(
            launchIntent,
            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
          )
        } else {
          @Suppress("DEPRECATION")
          packageManager.queryIntentActivities(launchIntent, 0)
        }

      val selfPackage = context.packageName

      resolveInfos
        .asSequence()
        .filter { it.activityInfo != null && it.activityInfo.packageName != selfPackage }
        .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
        .map { resolveInfo ->
          val activityInfo = resolveInfo.activityInfo
          val packageName = activityInfo.packageName
          val appInfo = activityInfo.applicationInfo
          val label = resolveInfo.loadLabel(packageManager)?.toString()?.trim().orEmpty()
            .ifEmpty { packageName }

          val packageInfo =
            runCatching {
              if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getPackageInfo(
                  packageName,
                  PackageManager.PackageInfoFlags.of(0L),
                )
              } else {
                @Suppress("DEPRECATION")
                packageManager.getPackageInfo(packageName, 0)
              }
            }
              .getOrNull()

          val systemCategory = appInfo.category
          val resolvedCategory = AppCategorizer.categorize(packageName, systemCategory, overrides)
          val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
          val icon =
            runCatching { drawableToImageBitmap(resolveInfo.loadIcon(packageManager)) }.getOrNull()

          InstalledApp(
            packageName = packageName,
            activityName = activityInfo.name,
            label = label,
            category = resolvedCategory,
            systemCategory = systemCategory,
            firstInstallTime = packageInfo?.firstInstallTime ?: 0L,
            lastUpdateTime = packageInfo?.lastUpdateTime ?: 0L,
            isSystemApp = isSystem,
            icon = icon,
          )
        }
        .sortedBy { it.label.lowercase() }
        .toList()
    }

  fun launchApp(app: InstalledApp): Boolean {
    val explicitIntent =
      Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
        component = ComponentName(app.packageName, app.activityName)
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
      }
    val launchedExplicit =
      runCatching {
        context.startActivity(explicitIntent)
        true
      }
        .getOrDefault(false)
    if (launchedExplicit) return true

    val fallbackIntent = packageManager.getLaunchIntentForPackage(app.packageName) ?: return false
    fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
      context.startActivity(fallbackIntent)
      true
    }
      .getOrDefault(false)
  }

  fun openAppInfo(packageName: String) {
    val intent =
      Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
  }

  fun requestUninstall(packageName: String) {
    val intent =
      Intent(Intent.ACTION_DELETE).apply {
        data = Uri.fromParts("package", packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(intent) }
  }

  /**
   * Attempts to launch Samsung One UI Home (com.sec.android.app.launcher) first,
   * then opens Settings.ACTION_HOME_SETTINGS so the user can set it as default in one tap.
   */
  fun switchToOneUiHomeAndOpenSettings(): Boolean {
    val oneUiIntent =
      packageManager.getLaunchIntentForPackage(SAMSUNG_ONE_UI_PACKAGE)
        ?: Intent(Intent.ACTION_MAIN).apply {
          addCategory(Intent.CATEGORY_HOME)
          setPackage(SAMSUNG_ONE_UI_PACKAGE)
        }
    oneUiIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    val launchedOneUi =
      runCatching {
        val resolved = packageManager.resolveActivity(oneUiIntent, 0)
        if (resolved != null) {
          context.startActivity(oneUiIntent)
          true
        } else {
          false
        }
      }
        .getOrDefault(false)

    val homeSettingsIntent =
      Intent(Settings.ACTION_HOME_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    val openedSettings =
      runCatching {
        context.startActivity(homeSettingsIntent)
        true
      }
        .getOrDefault(false)

    if (!openedSettings) {
      val fallbackManageDefaultApps =
        Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      runCatching { context.startActivity(fallbackManageDefaultApps) }
    }

    return launchedOneUi || openedSettings
  }

  private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
    val targetSize = 144
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
      val bmp = drawable.bitmap
      if (bmp.width == targetSize && bmp.height == targetSize) {
        return bmp.asImageBitmap()
      }
    }

    val bitmap = Bitmap.createBitmap(targetSize, targetSize, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    if (drawable is AdaptiveIconDrawable) {
      drawable.setBounds(0, 0, targetSize, targetSize)
      drawable.draw(canvas)
    } else {
      drawable.setBounds(0, 0, targetSize, targetSize)
      drawable.draw(canvas)
    }
    return bitmap.asImageBitmap()
  }

  companion object {
    const val SAMSUNG_ONE_UI_PACKAGE = "com.sec.android.app.launcher"
  }
}
