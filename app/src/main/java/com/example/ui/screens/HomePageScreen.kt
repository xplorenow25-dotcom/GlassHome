package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InstalledApp
import com.example.ui.components.AppIconTile
import com.example.ui.components.GlassSurface
import com.example.ui.theme.GlassAccentBlue
import com.example.ui.theme.GlassTextSecondary
import com.example.viewmodel.SwapSlot

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomePageScreen(
  pageIndex: Int,
  isLastHomePage: Boolean,
  apps: List<InstalledApp>,
  hiddenPackages: Set<String>,
  iconSize: Dp,
  isRearranging: Boolean,
  selectedSwapSource: SwapSlot?,
  onAppClick: (InstalledApp, Int) -> Unit,
  onAppLongClick: (InstalledApp, Int) -> Unit,
  onRemoveApp: (Int) -> Unit,
  onEmptyLongPress: () -> Unit,
  onSwipeDownSearch: () -> Unit,
  onExitRearrange: () -> Unit,
  onAddPage: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptic = LocalHapticFeedback.current
  var dragAccumulator by remember { mutableFloatStateOf(0f) }
  var hasTriggeredSwipe by remember { mutableFloatStateOf(0f) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .pointerInput(Unit) {
          detectVerticalDragGestures(
            onDragStart = {
              dragAccumulator = 0f
              hasTriggeredSwipe = 0f
            },
            onVerticalDrag = { _, dragAmount ->
              dragAccumulator += dragAmount
              if (dragAccumulator > 85f && hasTriggeredSwipe == 0f) {
                hasTriggeredSwipe = 1f
                onSwipeDownSearch()
              }
            },
          )
        }
        .combinedClickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = { if (isRearranging) onExitRearrange() },
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onEmptyLongPress()
          },
        )
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
    ) {
      AnimatedVisibility(visible = isRearranging, enter = fadeIn(), exit = fadeOut()) {
        GlassSurface(
          cornerRadius = 22.dp,
          modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Text(
              text = stringResource(R.string.rearrange_hint),
              style = MaterialTheme.typography.labelSmall,
              color = Color.White,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            if (isLastHomePage) {
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.22f))
                    .clickable(onClick = onAddPage)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = "Add home page",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
            }
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.clip(RoundedCornerShape(14.dp))
                  .background(GlassAccentBlue)
                  .clickable(onClick = onExitRearrange)
                  .testTag("rearrange_done_button")
                  .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.done_action),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }
      }

      if (apps.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          GlassSurface(cornerRadius = 24.dp) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
            ) {
              Text(
                text = "Swipe down to search apps",
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Long-press empty space for Launcher Settings",
                style = MaterialTheme.typography.bodyMedium,
                color = GlassTextSecondary,
              )
            }
          }
        }
      } else {
        val rows = apps.chunked(4)
        Column(
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp),
        ) {
          rows.forEachIndexed { rowIndex, rowApps ->
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              for (colIndex in 0 until 4) {
                val app = rowApps.getOrNull(colIndex)
                val itemIndex = rowIndex * 4 + colIndex
                if (app != null) {
                  val slot = SwapSlot.Home(pageIndex, itemIndex)
                  AppIconTile(
                    app = app,
                    iconSize = iconSize,
                    showLabel = true,
                    isRearranging = isRearranging,
                    isSelectedForSwap = selectedSwapSource == slot,
                    isHiddenBadge = app.packageName in hiddenPackages,
                    onClick = { onAppClick(app, itemIndex) },
                    onLongClick = { onAppLongClick(app, itemIndex) },
                    onRemoveClick = { onRemoveApp(itemIndex) },
                    modifier = Modifier.weight(1f).testTag("home_app_${app.packageName}"),
                  )
                } else {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }

      // Subtle Spotlight Search Pill hint above page dots
      GlassSurface(
        cornerRadius = 18.dp,
        shadowElevation = 2.dp,
        modifier =
          Modifier.padding(bottom = 6.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSwipeDownSearch)
            .testTag("home_search_pill"),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.search_home_hint),
            tint = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.search_home_hint),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }
    }
  }
}

@Composable
fun GlassDockBar(
  dockApps: List<InstalledApp>,
  hiddenPackages: Set<String>,
  iconSize: Dp,
  isRearranging: Boolean,
  selectedSwapSource: SwapSlot?,
  onAppClick: (InstalledApp, Int) -> Unit,
  onAppLongClick: (InstalledApp, Int) -> Unit,
  onRemoveApp: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  GlassSurface(
    cornerRadius = 28.dp,
    shadowElevation = 12.dp,
    modifier = modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 16.dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
      if (dockApps.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier =
            Modifier.height(iconSize)
              .fillMaxWidth()
              .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(18.dp),
              ),
        ) {
          Text(
            text = "Long-press an app to Pin to Dock",
            style = MaterialTheme.typography.labelMedium,
            color = GlassTextSecondary,
          )
        }
      } else {
        dockApps.take(4).forEachIndexed { dockIndex, app ->
          val slot = SwapSlot.Dock(dockIndex)
          AppIconTile(
            app = app,
            iconSize = iconSize,
            showLabel = false,
            isRearranging = isRearranging,
            isSelectedForSwap = selectedSwapSource == slot,
            isHiddenBadge = app.packageName in hiddenPackages,
            onClick = { onAppClick(app, dockIndex) },
            onLongClick = { onAppLongClick(app, dockIndex) },
            onRemoveClick = { onRemoveApp(dockIndex) },
            modifier = Modifier.weight(1f).testTag("dock_app_${app.packageName}"),
          )
        }
      }
    }
  }
}
