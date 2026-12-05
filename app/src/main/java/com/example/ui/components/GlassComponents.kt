package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InstalledApp
import com.example.ui.theme.GlassDarkBorderBottom
import com.example.ui.theme.GlassDarkBorderTop
import com.example.ui.theme.GlassDarkFill
import com.example.ui.theme.GlassLightBorderBottom
import com.example.ui.theme.GlassLightBorderTop
import com.example.ui.theme.GlassLightFill
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.LocalBackdropState
import com.example.ui.theme.LocalGlassVisualConfig
import kotlin.math.roundToInt

/**
 * True iOS-style frosted glass container.
 * Uses Android 12+ RenderEffect blur over the aligned copy of the system wallpaper behind the surface,
 * with a graceful higher-alpha frosted fallback on older Android versions or restricted wallpapers.
 */
@Composable
fun GlassSurface(
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 28.dp,
  alphaOverride: Float? = null,
  shadowElevation: Dp = 10.dp,
  content: @Composable BoxScope.() -> Unit,
) {
  val glassConfig = LocalGlassVisualConfig.current
  val backdrop = LocalBackdropState.current
  val density = LocalDensity.current
  val shape = RoundedCornerShape(cornerRadius)

  var boundsInRoot by remember { mutableStateOf(Rect.Zero) }

  val isRenderEffectSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  val baseAlpha = alphaOverride ?: glassConfig.glassAlpha
  val hasWallpaperBitmap = backdrop.wallpaperState.wallpaperBitmap != null

  // Graceful fallback to higher-alpha frosted fill on Android < 12 or when wallpaper bitmap is restricted
  val effectiveAlpha =
    if (isRenderEffectSupported && hasWallpaperBitmap) {
      baseAlpha
    } else {
      (baseAlpha + 0.14f).coerceAtMost(0.52f)
    }

  val fillBase = if (glassConfig.isDarkGlass) GlassDarkFill else GlassLightFill
  val borderTop = if (glassConfig.isDarkGlass) GlassDarkBorderTop else GlassLightBorderTop
  val borderBottom = if (glassConfig.isDarkGlass) GlassDarkBorderBottom else GlassLightBorderBottom
  val blurPx = with(density) { glassConfig.blurStrengthDp.dp.toPx() }

  Box(
    modifier =
      modifier
        .onGloballyPositioned { coords -> boundsInRoot = coords.boundsInRoot() }
        .shadow(
          elevation = shadowElevation,
          shape = shape,
          ambientColor = Color.Black.copy(alpha = 0.28f),
          spotColor = Color.Black.copy(alpha = 0.28f),
        )
        .clip(shape)
  ) {
    // 1. Real blurred backdrop layer aligned to the surface's root position
    val bitmap = backdrop.wallpaperState.wallpaperBitmap
    if (bitmap != null && backdrop.rootWidthPx > 0 && backdrop.rootHeightPx > 0) {
      Canvas(
        modifier =
          Modifier.matchParentSize().graphicsLayer {
            if (isRenderEffectSupported && blurPx > 0.5f) {
              renderEffect =
                AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                  .asComposeRenderEffect()
            }
          }
      ) {
        val dstWidth = backdrop.rootWidthPx
        val dstHeight = backdrop.rootHeightPx
        val offsetX = (-boundsInRoot.left + backdrop.parallaxOffsetPx).roundToInt()
        val offsetY = (-boundsInRoot.top).roundToInt()

        drawImage(
          image = bitmap,
          dstOffset = IntOffset(offsetX, offsetY),
          dstSize = IntSize(dstWidth, dstHeight),
        )
      }
    } else {
      // Wallpaper-derived ambient color sheen when raw pixels aren't directly readable
      Box(
        modifier =
          Modifier.matchParentSize()
            .graphicsLayer {
              if (isRenderEffectSupported && blurPx > 0.5f) {
                renderEffect =
                  AndroidRenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
              }
            }
            .background(
              Brush.linearGradient(
                colors =
                  listOf(
                    backdrop.wallpaperState.primaryColor.copy(alpha = 0.34f),
                    backdrop.wallpaperState.secondaryColor.copy(alpha = 0.28f),
                    backdrop.wallpaperState.tertiaryColor.copy(alpha = 0.34f),
                  )
              )
            )
      )
    }

    // 2. Semi-transparent glass tint + top specular highlight
    Box(
      modifier =
        Modifier.matchParentSize()
          .background(fillBase.copy(alpha = effectiveAlpha))
          .background(
            Brush.verticalGradient(
              colors =
                listOf(
                  Color.White.copy(alpha = if (glassConfig.isDarkGlass) 0.09f else 0.16f),
                  Color.Transparent,
                  Color.Black.copy(alpha = if (glassConfig.isDarkGlass) 0.14f else 0.04f),
                )
            )
          )
          .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(borderTop, borderBottom)),
            shape = shape,
          )
    )

    content()
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassScalePressable(
  onClick: () -> Unit,
  onLongClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 28.dp,
  alphaOverride: Float? = null,
  content: @Composable BoxScope.() -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.955f else 1f,
      animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
      label = "glass_card_scale",
    )
  val haptic = LocalHapticFeedback.current

  GlassSurface(
    modifier =
      modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(RoundedCornerShape(cornerRadius))
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick =
            onLongClick?.let {
              {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                it()
              }
            },
        ),
    cornerRadius = cornerRadius,
    alphaOverride = alphaOverride,
    content = content,
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
  app: InstalledApp,
  iconSize: Dp,
  showLabel: Boolean = true,
  isRearranging: Boolean = false,
  isSelectedForSwap: Boolean = false,
  isHiddenBadge: Boolean = false,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onRemoveClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val haptic = LocalHapticFeedback.current

  val pressScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.88f else 1f,
      animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
      label = "icon_press_scale",
    )

  val jiggleAngle =
    if (isRearranging) {
      val transition = rememberInfiniteTransition(label = "jiggle")
      val angle by
        transition.animateFloat(
          initialValue = -1.8f,
          targetValue = 1.8f,
          animationSpec = infiniteRepeatable(animation = tween(140), repeatMode = RepeatMode.Reverse),
          label = "jiggle_angle",
        )
      angle
    } else {
      0f
    }

  val squircleRadius = (iconSize.value * 0.24f).dp
  val iconShape = RoundedCornerShape(squircleRadius)

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      modifier
        .clip(RoundedCornerShape(16.dp))
        .combinedClickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
          },
        )
        .padding(vertical = 4.dp, horizontal = 2.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
          rotationZ = jiggleAngle
          alpha = if (isHiddenBadge) 0.58f else 1f
        },
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier =
          Modifier.size(iconSize)
            .shadow(
              elevation = 6.dp,
              shape = iconShape,
              ambientColor = Color.Black.copy(alpha = 0.35f),
              spotColor = Color.Black.copy(alpha = 0.35f),
            )
            .clip(iconShape)
            .background(Color.White.copy(alpha = 0.14f))
            .then(
              if (isSelectedForSwap) {
                Modifier.border(2.5.dp, Color(0xFF5AC8FA), iconShape)
              } else {
                Modifier.border(0.75.dp, Color.White.copy(alpha = 0.32f), iconShape)
              }
            ),
      ) {
        if (app.icon != null) {
          Image(
            bitmap = app.icon,
            contentDescription = app.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Icon(
            imageVector = Icons.Rounded.Apps,
            contentDescription = app.label,
            tint = Color.White,
            modifier = Modifier.size(iconSize * 0.55f),
          )
        }
      }

      if (isRearranging && onRemoveClick != null) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.align(Alignment.TopStart)
              .size(22.dp)
              .clip(CircleShape)
              .background(Color(0xEEFFFFFF))
              .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
              .clickable(onClick = onRemoveClick),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.remove_from_home),
            tint = Color(0xFF1C1C1E),
            modifier = Modifier.size(14.dp),
          )
        }
      }
    }

    if (showLabel) {
      Spacer(modifier = Modifier.height(5.dp))
      Text(
        text = app.label,
        style = MaterialTheme.typography.labelMedium,
        color = GlassTextPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 2.dp),
      )
    }
  }
}

/**
 * Page indicator dots inside a frosted pill.
 * Supports a hidden triple-tap gesture to jump straight to the One UI Switch / Settings screen.
 */
@Composable
fun PageDotsIndicator(
  pageCount: Int,
  currentPage: Int,
  onSelectPage: (Int) -> Unit,
  onTripleTap: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var tapCount by remember { mutableIntStateOf(0) }
  var lastTapTime by remember { mutableLongStateOf(0L) }
  val cd = stringResource(R.string.page_dots_cd)

  GlassSurface(
    cornerRadius = 20.dp,
    shadowElevation = 4.dp,
    modifier =
      modifier
        .semantics { contentDescription = cd }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
        ) {
          val now = System.currentTimeMillis()
          if (now - lastTapTime <= 500L) {
            tapCount += 1
          } else {
            tapCount = 1
          }
          lastTapTime = now
          if (tapCount >= 3) {
            tapCount = 0
            onTripleTap()
          }
        },
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
      for (index in 0 until pageCount) {
        val isSelected = index == currentPage
        val isLibraryPage = index == pageCount - 1
        val dotWidth by
          animateDpAsState(
            targetValue = if (isSelected) 16.dp else 7.dp,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
            label = "dot_width",
          )
        val dotColor by
          animateColorAsState(
            targetValue = if (isSelected) Color.White else Color.White.copy(alpha = 0.42f),
            label = "dot_color",
          )

        if (isLibraryPage) {
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.size(18.dp)
                .clip(CircleShape)
                .clickable { onSelectPage(index) },
          ) {
            Icon(
              imageVector = Icons.Rounded.Apps,
              contentDescription = stringResource(R.string.app_library_title),
              tint = dotColor,
              modifier = Modifier.size(14.dp),
            )
          }
        } else {
          Box(
            modifier =
              Modifier.width(dotWidth)
                .height(7.dp)
                .clip(CircleShape)
                .background(dotColor)
                .clickable { onSelectPage(index) }
          )
        }
      }
    }
  }
}
