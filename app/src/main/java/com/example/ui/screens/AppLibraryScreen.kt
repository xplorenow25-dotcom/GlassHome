package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.ui.components.AppIconTile
import com.example.ui.components.GlassScalePressable
import com.example.ui.components.GlassSurface
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary

@Composable
fun AppLibraryScreen(
  allVisibleApps: List<InstalledApp>,
  suggestionsApps: List<InstalledApp>,
  recentlyAddedApps: List<InstalledApp>,
  categorizedGroups: List<Pair<AppCategory, List<InstalledApp>>>,
  hiddenPackages: Set<String>,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
  onCategoryClick: (AppCategory) -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var query by remember { mutableStateOf("") }
  val filteredApps =
    remember(query, allVisibleApps) {
      if (query.isBlank()) {
        emptyList()
      } else {
        allVisibleApps
          .filter {
            it.label.contains(query, ignoreCase = true) ||
              it.category.displayName.contains(query, ignoreCase = true)
          }
          .sortedBy { it.label.lowercase() }
      }
    }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
  ) {
    // Top Glass Search Bar + Glass Settings Gear Icon
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(top = 6.dp, bottom = 14.dp),
    ) {
      GlassSearchBarField(
        query = query,
        onQueryChange = { query = it },
        hint = stringResource(R.string.search_apps_hint),
        modifier = Modifier.weight(1f).testTag("app_library_search_bar"),
      )

      GlassSurface(
        cornerRadius = 24.dp,
        shadowElevation = 6.dp,
        modifier = Modifier.size(48.dp),
      ) {
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.fillMaxSize().testTag("app_library_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Settings,
            contentDescription = stringResource(R.string.open_settings_cd),
            tint = Color.White,
          )
        }
      }
    }

    if (query.isNotBlank()) {
      if (filteredApps.isEmpty()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          GlassSurface(cornerRadius = 24.dp) {
            Text(
              text = stringResource(R.string.empty_search_results),
              style = MaterialTheme.typography.titleMedium,
              modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
            )
          }
        }
      } else {
        GlassSurface(
          cornerRadius = 28.dp,
          modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().weight(1f),
        ) {
          LazyColumn(
            contentPadding = PaddingValues(vertical = 8.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(filteredApps, key = { it.componentKey }) { app ->
              AppListRow(
                app = app,
                isHidden = app.packageName in hiddenPackages,
                onClick = { onAppClick(app) },
                onLongClick = { onAppLongClick(app) },
              )
            }
          }
        }
      }
    } else {
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth().weight(1f),
      ) {
        // Top pair: Suggestions & Recently Added
        item {
          QuickSmartFolderCard(
            title = stringResource(R.string.suggestions_title),
            apps = suggestionsApps,
            onAppClick = onAppClick,
            onAppLongClick = onAppLongClick,
            modifier = Modifier.testTag("card_suggestions"),
          )
        }
        item {
          QuickSmartFolderCard(
            title = stringResource(R.string.recently_added_title),
            apps = recentlyAddedApps,
            onAppClick = onAppClick,
            onAppLongClick = onAppLongClick,
            modifier = Modifier.testTag("card_recently_added"),
          )
        }

        // Section subtitle
        item(span = { GridItemSpan(2) }) {
          Text(
            text = stringResource(R.string.app_library_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(top = 6.dp, start = 4.dp),
          )
        }

        // 2-column grid of Category Folder Cards
        items(categorizedGroups, key = { it.first.name }) { (category, categoryApps) ->
          CategoryFolderCard(
            category = category,
            apps = categoryApps,
            onCardClick = { onCategoryClick(category) },
            onDirectAppClick = onAppClick,
            onDirectAppLongClick = onAppLongClick,
            modifier = Modifier.testTag("category_card_${category.name}"),
          )
        }
      }
    }
  }
}

@Composable
fun GlassSearchBarField(
  query: String,
  onQueryChange: (String) -> Unit,
  hint: String,
  modifier: Modifier = Modifier,
) {
  GlassSurface(
    cornerRadius = 24.dp,
    shadowElevation = 6.dp,
    modifier = modifier.height(48.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.85f),
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(10.dp))
      Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.weight(1f)) {
        if (query.isEmpty()) {
          Text(
            text = hint,
            style = MaterialTheme.typography.bodyLarge,
            color = GlassTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        BasicTextField(
          value = query,
          onValueChange = onQueryChange,
          singleLine = true,
          textStyle = MaterialTheme.typography.bodyLarge.copy(color = GlassTextPrimary),
          cursorBrush = SolidColor(Color.White),
          modifier = Modifier.fillMaxWidth(),
        )
      }
      if (query.isNotEmpty()) {
        IconButton(
          onClick = { onQueryChange("") },
          modifier = Modifier.size(32.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = stringResource(R.string.clear_search_cd),
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun QuickSmartFolderCard(
  title: String,
  apps: List<InstalledApp>,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
    GlassSurface(
      cornerRadius = 28.dp,
      modifier = Modifier.fillMaxWidth().aspectRatio(1f),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().padding(14.dp),
      ) {
        for (row in 0 until 2) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) {
            for (col in 0 until 2) {
              val app = apps.getOrNull(row * 2 + col)
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxSize(),
              ) {
                if (app != null) {
                  SquircleAppIconOnly(
                    app = app,
                    cornerRadius = 14.dp,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                  )
                }
              }
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.labelMedium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun CategoryFolderCard(
  category: AppCategory,
  apps: List<InstalledApp>,
  onCardClick: () -> Unit,
  onDirectAppClick: (InstalledApp) -> Unit,
  onDirectAppLongClick: (InstalledApp) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
    GlassScalePressable(
      onClick = onCardClick,
      cornerRadius = 28.dp,
      modifier = Modifier.fillMaxWidth().aspectRatio(1f),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize().padding(14.dp),
      ) {
        // Row 1: App 0 and App 1
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          for (idx in 0..1) {
            val app = apps.getOrNull(idx)
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.weight(1f).fillMaxSize(),
            ) {
              if (app != null) {
                SquircleAppIconOnly(
                  app = app,
                  cornerRadius = 14.dp,
                  onClick = { onDirectAppClick(app) },
                  onLongClick = { onDirectAppLongClick(app) },
                )
              }
            }
          }
        }

        // Row 2: App 2 and (App 3 OR 2x2 mini-cluster if > 4 apps)
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
          val app2 = apps.getOrNull(2)
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f).fillMaxSize(),
          ) {
            if (app2 != null) {
              SquircleAppIconOnly(
                app = app2,
                cornerRadius = 14.dp,
                onClick = { onDirectAppClick(app2) },
                onLongClick = { onDirectAppLongClick(app2) },
              )
            }
          }

          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.weight(1f).fillMaxSize(),
          ) {
            if (apps.size <= 4) {
              val app3 = apps.getOrNull(3)
              if (app3 != null) {
                SquircleAppIconOnly(
                  app = app3,
                  cornerRadius = 14.dp,
                  onClick = { onDirectAppClick(app3) },
                  onLongClick = { onDirectAppLongClick(app3) },
                )
              }
            } else {
              // Small 2x2 cluster of remaining apps (indices 3, 4, 5, 6)
              val clusterApps = apps.drop(3).take(4)
              Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize().clickable(onClick = onCardClick),
              ) {
                for (r in 0..1) {
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                  ) {
                    for (c in 0..1) {
                      val clusterApp = clusterApps.getOrNull(r * 2 + c)
                      Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.weight(1f).fillMaxSize(),
                      ) {
                        if (clusterApp?.icon != null) {
                          Image(
                            bitmap = clusterApp.icon,
                            contentDescription = clusterApp.label,
                            contentScale = ContentScale.Crop,
                            modifier =
                              Modifier.fillMaxSize()
                                .clip(RoundedCornerShape(7.dp))
                                .border(
                                  0.5.dp,
                                  Color.White.copy(alpha = 0.28f),
                                  RoundedCornerShape(7.dp),
                                ),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Text(
        text = category.displayName,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = "${apps.size}",
        style = MaterialTheme.typography.labelSmall,
        color = GlassTextSecondary,
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SquircleAppIconOnly(
  app: InstalledApp,
  cornerRadius: Dp,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.fillMaxSize()
        .clip(shape)
        .background(Color.White.copy(alpha = 0.14f))
        .border(0.75.dp, Color.White.copy(alpha = 0.30f), shape)
        .combinedClickable(
          onClick = onClick,
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
          },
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
      )
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppListRow(
  app: InstalledApp,
  isHidden: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier =
      Modifier.fillMaxWidth()
        .combinedClickable(
          onClick = onClick,
          onLongClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onLongClick()
          },
        )
        .padding(horizontal = 16.dp, vertical = 10.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.size(44.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(Color.White.copy(alpha = 0.16f))
          .border(0.75.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(11.dp)),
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
        )
      }
    }
    Spacer(modifier = Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = app.label,
        style = MaterialTheme.typography.bodyLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = app.category.displayName,
        style = MaterialTheme.typography.labelSmall,
        color = GlassTextSecondary,
      )
    }
    if (isHidden) {
      Text(
        text = stringResource(R.string.hidden_badge),
        style = MaterialTheme.typography.labelSmall,
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.18f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      )
    }
  }
}

/**
 * Full-screen glass category list sorted A-Z when tapping any category folder card.
 */
@Composable
fun CategoryDetailOverlay(
  category: AppCategory?,
  apps: List<InstalledApp>,
  hiddenPackages: Set<String>,
  iconSize: Dp,
  onClose: () -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
) {
  AnimatedVisibility(
    visible = category != null,
    enter = fadeIn() + scaleIn(initialScale = 0.94f),
    exit = fadeOut() + scaleOut(targetScale = 0.94f),
  ) {
    if (category == null) return@AnimatedVisibility
    val sortedApps = remember(apps) { apps.sortedBy { it.label.lowercase() } }

    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.50f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClose,
          )
          .padding(horizontal = 18.dp, vertical = 48.dp),
    ) {
      GlassSurface(
        cornerRadius = 28.dp,
        alphaOverride = 0.24f,
        shadowElevation = 20.dp,
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxSize()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
      ) {
        Column(modifier = Modifier.fillMaxSize().padding(18.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
          ) {
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.close_cd),
                tint = Color.White,
              )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = category.displayName,
              style = MaterialTheme.typography.headlineMedium,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "${sortedApps.size}",
              style = MaterialTheme.typography.titleMedium,
              color = GlassTextSecondary,
              modifier = Modifier.padding(end = 8.dp),
            )
          }

          if (sortedApps.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Text(
                text = stringResource(R.string.no_apps_in_category),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
              )
            }
          } else {
            LazyVerticalGrid(
              columns = GridCells.Fixed(4),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp),
              contentPadding = PaddingValues(bottom = 16.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              items(sortedApps, key = { it.componentKey }) { app ->
                AppIconTile(
                  app = app,
                  iconSize = iconSize,
                  showLabel = true,
                  isHiddenBadge = app.packageName in hiddenPackages,
                  onClick = { onAppClick(app) },
                  onLongClick = { onAppLongClick(app) },
                )
              }
            }
          }
        }
      }
    }
  }
}
