package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class WallpaperVisualState(
  val wallpaperBitmap: ImageBitmap? = null,
  val primaryColor: Color = Color(0xFF284B7E),
  val secondaryColor: Color = Color(0xFF4B3869),
  val tertiaryColor: Color = Color(0xFF192841),
)

class WallpaperRepository(private val context: Context) {

  suspend fun loadWallpaperState(customBackdropPath: String?): WallpaperVisualState =
    withContext(Dispatchers.IO) {
      val wallpaperManager = WallpaperManager.getInstance(context)

      var primary = Color(0xFF284B7E)
      var secondary = Color(0xFF4B3869)
      var tertiary = Color(0xFF192841)

      runCatching {
        val colors = wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        if (colors != null) {
          primary = Color(colors.primaryColor.toArgb())
          colors.secondaryColor?.let { secondary = Color(it.toArgb()) }
          colors.tertiaryColor?.let { tertiary = Color(it.toArgb()) }
        }
      }

      // 1. Try user-picked custom backdrop file if present
      val customBitmap =
        customBackdropPath?.let { path ->
          runCatching {
            val file = File(path)
            if (file.exists()) {
              decodeSampledBitmapFromFile(file, 1080, 1920)?.asImageBitmap()
            } else {
              null
            }
          }
            .getOrNull()
        }

      // 2. Try reading live system wallpaper drawable (works on API 29-32 and OEMs allowing default launchers)
      val systemBitmap =
        if (customBitmap != null) {
          null
        } else {
          runCatching {
            val drawable = wallpaperManager.drawable
            drawable?.let { drawableToScaledBitmap(it, 1080, 1920).asImageBitmap() }
          }
            .getOrNull()
        }

      WallpaperVisualState(
        wallpaperBitmap = customBitmap ?: systemBitmap,
        primaryColor = primary,
        secondaryColor = secondary,
        tertiaryColor = tertiary,
      )
    }

  suspend fun saveCustomBackdropFromUri(uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
        val targetFile = File(context.filesDir, "custom_backdrop.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(targetFile).use { output -> input.copyTo(output) }
        }
        if (targetFile.exists()) targetFile.absolutePath else null
      }
        .getOrNull()
    }

  suspend fun clearCustomBackdrop(path: String?) =
    withContext(Dispatchers.IO) {
      path?.let { runCatching { File(it).delete() } }
    }

  private fun drawableToScaledBitmap(drawable: Drawable, maxWidth: Int, maxHeight: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
      val src = drawable.bitmap
      val scale = minOf(maxWidth.toFloat() / src.width, maxHeight.toFloat() / src.height, 1f)
      if (scale < 1f) {
        return Bitmap.createScaledBitmap(
          src,
          (src.width * scale).toInt().coerceAtLeast(1),
          (src.height * scale).toInt().coerceAtLeast(1),
          true,
        )
      }
      return src
    }

    val width = drawable.intrinsicWidth.takeIf { it > 0 }?.coerceAtMost(maxWidth) ?: maxWidth
    val height = drawable.intrinsicHeight.takeIf { it > 0 }?.coerceAtMost(maxHeight) ?: maxHeight
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, width, height)
    drawable.draw(canvas)
    return bitmap
  }

  private fun decodeSampledBitmapFromFile(file: File, reqWidth: Int, reqHeight: Int): Bitmap? {
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, options)
    var inSampleSize = 1
    if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
      val halfHeight = options.outHeight / 2
      val halfWidth = options.outWidth / 2
      while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
        inSampleSize *= 2
      }
    }
    val decodeOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
    return BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
  }
}
