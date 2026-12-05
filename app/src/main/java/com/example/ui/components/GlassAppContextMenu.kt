package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.ui.theme.GlassAccentBlue
import com.example.ui.theme.GlassAccentDestructive
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.viewmodel.AppLocation
import com.example.viewmodel.ContextMenuTarget

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlassAppContextMenu(
  target: ContextMenuTarget?,
  isHidden: Boolean,
  isInDock: Boolean,
  onDismiss: () -> Unit,
  onMoveCategory: (AppCategory) -> Unit,
  onOpenAppInfo: () -> Unit,
  onUninstall: () -> Unit,
  onToggleHide: () -> Unit,
  onStartRearrange: () -> Unit,
  onAddToHome: () -> Unit,
  onRemoveFromHome: (Int, Int) -> Unit,
  onPinToDock: () -> Unit,
  onRemoveFromDock: (Int) -> Unit,
) {
  AnimatedVisibility(
    visible = target != null,
    enter = fadeIn() + scaleIn(initialScale = 0.90f),
    exit = fadeOut() + scaleOut(targetScale = 0.90f),
  ) {
    if (target == null) return@AnimatedVisibility
    var showCategories by remember(target.app.componentKey) { mutableStateOf(false) }

    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.42f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .padding(horizontal = 24.dp),
    ) {
      GlassSurface(
        cornerRadius = 28.dp,
        alphaOverride = 0.28f,
        shadowElevation = 20.dp,
        modifier =
          Modifier.widthIn(max = 360.dp)
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          // App Header
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier =
                Modifier.size(44.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(Color.White.copy(alpha = 0.16f)),
            ) {
              if (target.app.icon != null) {
                Image(
                  bitmap = target.app.icon,
                  contentDescription = target.app.label,
                  modifier = Modifier.fillMaxSize(),
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.Apps,
                  contentDescription = target.app.label,
                  tint = Color.White,
                )
              }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = target.app.label,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = target.app.category.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = GlassTextSecondary,
              )
            }
          }

          HorizontalDivider(color = Color.White.copy(alpha = 0.18f))
          Spacer(modifier = Modifier.height(6.dp))

          // Move to Category
          ContextMenuItem(
            icon = Icons.Rounded.Category,
            label = stringResource(R.string.move_to_category),
            trailingIcon =
              if (showCategories) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            onClick = { showCategories = !showCategories },
            testTag = "menu_move_category",
          )

          AnimatedVisibility(visible = showCategories) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
              AppCategory.entries.forEach { category ->
                val isCurrent = category == target.app.category
                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(14.dp))
                      .background(
                        if (isCurrent) GlassAccentBlue.copy(alpha = 0.55f)
                        else Color.White.copy(alpha = 0.14f)
                      )
                      .border(
                        width = 1.dp,
                        color =
                          if (isCurrent) Color.White.copy(alpha = 0.65f)
                          else Color.White.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(14.dp),
                      )
                      .clickable { onMoveCategory(category) }
                      .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                  Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                  )
                }
              }
            }
          }

          when (val loc = target.location) {
            is AppLocation.HomeGrid -> {
              ContextMenuItem(
                icon = Icons.Rounded.OpenWith,
                label = stringResource(R.string.rearrange_apps),
                onClick = onStartRearrange,
                testTag = "menu_rearrange",
              )
              if (!isInDock) {
                ContextMenuItem(
                  icon = Icons.Rounded.Dock,
                  label = stringResource(R.string.add_to_dock),
                  onClick = onPinToDock,
                  testTag = "menu_pin_dock",
                )
              }
              ContextMenuItem(
                icon = Icons.Rounded.RemoveCircleOutline,
                label = stringResource(R.string.remove_from_home),
                onClick = { onRemoveFromHome(loc.pageIndex, loc.itemIndex) },
                testTag = "menu_remove_home",
              )
            }
            is AppLocation.Dock -> {
              ContextMenuItem(
                icon = Icons.Rounded.OpenWith,
                label = stringResource(R.string.rearrange_apps),
                onClick = onStartRearrange,
                testTag = "menu_rearrange",
              )
              ContextMenuItem(
                icon = Icons.Rounded.RemoveCircleOutline,
                label = stringResource(R.string.remove_from_dock),
                onClick = { onRemoveFromDock(loc.dockIndex) },
                testTag = "menu_remove_dock",
              )
            }
            AppLocation.AppLibrary -> {
              ContextMenuItem(
                icon = Icons.Rounded.AddToHomeScreen,
                label = stringResource(R.string.add_to_home),
                onClick = onAddToHome,
                testTag = "menu_add_home",
              )
              if (!isInDock) {
                ContextMenuItem(
                  icon = Icons.Rounded.Dock,
                  label = stringResource(R.string.add_to_dock),
                  onClick = onPinToDock,
                  testTag = "menu_pin_dock",
                )
              }
            }
          }

          ContextMenuItem(
            icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
            label =
              stringResource(if (isHidden) R.string.unhide_app else R.string.hide_app),
            onClick = onToggleHide,
            testTag = "menu_hide_app",
          )

          ContextMenuItem(
            icon = Icons.Rounded.Info,
            label = stringResource(R.string.app_info),
            onClick = onOpenAppInfo,
            testTag = "menu_app_info",
          )

          if (!target.app.isSystemApp) {
            ContextMenuItem(
              icon = Icons.Rounded.DeleteOutline,
              label = stringResource(R.string.uninstall_app),
              tint = GlassAccentDestructive,
              onClick = onUninstall,
              testTag = "menu_uninstall",
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ContextMenuItem(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit,
  testTag: String,
  tint: Color = GlassTextPrimary,
  trailingIcon: ImageVector? = null,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag(testTag)
        .padding(horizontal = 10.dp, vertical = 12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
    Spacer(modifier = Modifier.width(12.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = tint,
      modifier = Modifier.weight(1f),
    )
    if (trailingIcon != null) {
      Icon(
        imageVector = trailingIcon,
        contentDescription = null,
        tint = GlassTextSecondary,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
