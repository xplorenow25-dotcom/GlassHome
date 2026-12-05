package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LauncherSettings
import com.example.ui.components.GlassSurface
import com.example.ui.theme.GlassAccentBlue
import com.example.ui.theme.GlassAccentCyan
import com.example.ui.theme.GlassAccentDestructive
import com.example.ui.theme.GlassTextSecondary
import kotlin.math.roundToInt

@Composable
fun SettingsSheet(
  visible: Boolean,
  settings: LauncherSettings,
  onClose: () -> Unit,
  onSwitchToOneUi: () -> Unit,
  onBlurChange: (Float) -> Unit,
  onAlphaChange: (Float) -> Unit,
  onIconSizeChange: (Float) -> Unit,
  onDarkGlassChange: (Boolean) -> Unit,
  onShowHiddenChange: (Boolean) -> Unit,
  onResetCategories: () -> Unit,
  onPickBackdropUri: (Uri) -> Unit,
  onClearBackdrop: () -> Unit,
) {
  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        onPickBackdropUri(uri)
      }
    }

  AnimatedVisibility(
    visible = visible,
    enter = fadeIn() + slideInVertically { it / 4 },
    exit = fadeOut() + slideOutVertically { it / 4 },
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier =
        Modifier.fillMaxSize()
          .background(Color.Black.copy(alpha = 0.55f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onClose,
          )
          .statusBarsPadding()
          .navigationBarsPadding()
          .padding(horizontal = 16.dp, vertical = 18.dp),
    ) {
      GlassSurface(
        cornerRadius = 28.dp,
        alphaOverride = 0.25f,
        shadowElevation = 24.dp,
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxWidth()
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = {},
            ),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .padding(20.dp),
        ) {
          // Header
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = stringResource(R.string.settings_title),
              style = MaterialTheme.typography.headlineMedium,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onClose,
              modifier = Modifier.size(48.dp).testTag("settings_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.close_cd),
                tint = Color.White,
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Prominent Switch to One UI Home Button
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(GlassAccentBlue.copy(alpha = 0.72f))
                .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .clickable(onClick = onSwitchToOneUi)
                .testTag("switch_one_ui_button")
                .padding(horizontal = 16.dp, vertical = 16.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(28.dp),
              )
              Spacer(modifier = Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.switch_to_one_ui),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.switch_to_one_ui_subtitle),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White.copy(alpha = 0.88f),
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          // Blur Strength Slider
          SettingSliderItem(
            title = stringResource(R.string.blur_strength_label),
            valueLabel = "${settings.blurStrength.roundToInt()} dp",
            value = settings.blurStrength,
            valueRange = 0f..32f,
            onValueChange = onBlurChange,
            testTag = "slider_blur_strength",
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Glass Transparency Slider
          SettingSliderItem(
            title = stringResource(R.string.glass_transparency_label),
            valueLabel = "${(settings.glassAlpha * 100).roundToInt()}%",
            value = settings.glassAlpha,
            valueRange = 0.08f..0.45f,
            onValueChange = onAlphaChange,
            testTag = "slider_glass_alpha",
          )

          Spacer(modifier = Modifier.height(12.dp))

          // Icon Size Slider
          SettingSliderItem(
            title = stringResource(R.string.icon_size_label),
            valueLabel = "${settings.iconSizeDp.roundToInt()} dp",
            value = settings.iconSizeDp,
            valueRange = 46f..70f,
            onValueChange = onIconSizeChange,
            testTag = "slider_icon_size",
          )

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
          Spacer(modifier = Modifier.height(12.dp))

          // Dark / Light Glass Tint Toggle
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Contrast,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(R.string.dark_glass_label),
              style = MaterialTheme.typography.bodyLarge,
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = settings.isDarkGlass,
              onCheckedChange = onDarkGlassChange,
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = GlassAccentBlue,
                ),
              modifier = Modifier.testTag("switch_dark_glass"),
            )
          }

          // Show / Hide Hidden Apps Toggle
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Visibility,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = stringResource(R.string.show_hidden_apps_label),
              style = MaterialTheme.typography.bodyLarge,
              modifier = Modifier.weight(1f),
            )
            Switch(
              checked = settings.showHiddenApps,
              onCheckedChange = onShowHiddenChange,
              colors =
                SwitchDefaults.colors(
                  checkedThumbColor = Color.White,
                  checkedTrackColor = GlassAccentBlue,
                ),
              modifier = Modifier.testTag("switch_show_hidden"),
            )
          }

          Spacer(modifier = Modifier.height(12.dp))
          HorizontalDivider(color = Color.White.copy(alpha = 0.16f))
          Spacer(modifier = Modifier.height(12.dp))

          // Zero-permission Photo Picker for Blur Backdrop (optional helper for Android 13+)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .clickable {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = null,
              tint = GlassAccentCyan,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.pick_backdrop_label),
                style = MaterialTheme.typography.bodyLarge,
              )
              Text(
                text = stringResource(R.string.pick_backdrop_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = GlassTextSecondary,
              )
            }
          }

          if (settings.customBackdropPath != null) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
              onClick = onClearBackdrop,
              modifier = Modifier.align(Alignment.End),
            ) {
              Text(
                text = stringResource(R.string.clear_backdrop_label),
                color = GlassAccentCyan,
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Reset All Category Overrides
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(GlassAccentDestructive.copy(alpha = 0.24f))
                .border(
                  1.dp,
                  GlassAccentDestructive.copy(alpha = 0.45f),
                  RoundedCornerShape(16.dp),
                )
                .clickable(onClick = onResetCategories)
                .testTag("reset_categories_button")
                .padding(vertical = 13.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.RestartAlt,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.reset_categories_label),
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SettingSliderItem(
  title: String,
  valueLabel: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(text = title, style = MaterialTheme.typography.bodyLarge)
      Text(
        text = valueLabel,
        style = MaterialTheme.typography.labelMedium,
        color = GlassTextSecondary,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      colors =
        SliderDefaults.colors(
          thumbColor = Color.White,
          activeTrackColor = GlassAccentBlue,
          inactiveTrackColor = Color.White.copy(alpha = 0.26f),
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
fun OneUiSwitchExplanationDialog(
  visible: Boolean,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  if (!visible) return
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Color(0xFF1E2433),
    titleContentColor = Color.White,
    textContentColor = Color(0xFFE5E7EB),
    title = {
      Text(
        text = stringResource(R.string.one_ui_dialog_title),
        style = MaterialTheme.typography.titleLarge,
      )
    },
    text = {
      Text(
        text = stringResource(R.string.one_ui_dialog_body),
        style = MaterialTheme.typography.bodyMedium,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = GlassAccentBlue),
      ) {
        Text(text = stringResource(R.string.continue_action), color = Color.White)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text(text = stringResource(R.string.cancel_action), color = GlassAccentCyan)
      }
    },
  )
}
