package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InstalledApp
import com.example.ui.components.AppIconTile
import com.example.ui.components.GlassSurface

@Composable
fun SearchOverlayScreen(
  visible: Boolean,
  query: String,
  allVisibleApps: List<InstalledApp>,
  suggestions: List<InstalledApp>,
  hiddenPackages: Set<String>,
  iconSize: Dp,
  onQueryChange: (String) -> Unit,
  onDismiss: () -> Unit,
  onAppClick: (InstalledApp) -> Unit,
  onAppLongClick: (InstalledApp) -> Unit,
) {
  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInVertically { -it / 6 },
    exit = fadeOut() + slideOutVertically { -it / 6 },
  ) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(visible) {
      if (visible) {
        runCatching { focusRequester.requestFocus() }
      }
    }

    val filtered =
      remember(query, allVisibleApps) {
        if (query.isBlank()) {
          allVisibleApps.sortedBy { it.label.lowercase() }
        } else {
          allVisibleApps
            .filter {
              it.label.contains(query, ignoreCase = true) ||
                it.category.displayName.contains(query, ignoreCase = true)
            }
            .sortedBy { it.label.lowercase() }
        }
      }

    Box(
      contentAlignment = Alignment.TopCenter,
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.52f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .statusBarsPadding()
          .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.widthIn(max = 600.dp)
            .fillMaxSize()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          GlassSearchBarField(
            query = query,
            onQueryChange = onQueryChange,
            hint = stringResource(R.string.search_home_hint),
            modifier =
              Modifier.weight(1f)
                .focusRequester(focusRequester)
                .testTag("spotlight_search_input"),
          )
          Spacer(modifier = Modifier.width(10.dp))
          GlassSurface(
            cornerRadius = 22.dp,
            modifier =
              Modifier.height(48.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onDismiss)
                .testTag("spotlight_cancel_button"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 16.dp).height(48.dp),
            ) {
              Text(
                text = stringResource(R.string.cancel_action),
                style = MaterialTheme.typography.bodyLarge,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (query.isBlank() && suggestions.isNotEmpty()) {
          GlassSurface(
            cornerRadius = 28.dp,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text(
                text = stringResource(R.string.suggestions_title),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 4.dp, bottom = 10.dp),
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                suggestions.take(4).forEach { app ->
                  AppIconTile(
                    app = app,
                    iconSize = iconSize,
                    showLabel = true,
                    isHiddenBadge = app.packageName in hiddenPackages,
                    onClick = { onAppClick(app) },
                    onLongClick = { onAppLongClick(app) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
            }
          }
          Spacer(modifier = Modifier.height(14.dp))
        }

        GlassSurface(
          cornerRadius = 28.dp,
          modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
          if (filtered.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              Text(
                text = stringResource(R.string.empty_search_results),
                style = MaterialTheme.typography.titleMedium,
              )
            }
          } else {
            LazyColumn(
              contentPadding = PaddingValues(vertical = 8.dp),
              modifier = Modifier.fillMaxSize(),
            ) {
              items(filtered, key = { it.componentKey }) { app ->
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
      }
    }
  }
}
