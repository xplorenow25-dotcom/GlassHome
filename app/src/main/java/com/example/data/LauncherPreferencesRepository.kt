package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppCategory
import com.example.model.LauncherSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "glass_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

  private object Keys {
    val BLUR_STRENGTH = floatPreferencesKey("blur_strength")
    val GLASS_ALPHA = floatPreferencesKey("glass_alpha")
    val ICON_SIZE_DP = floatPreferencesKey("icon_size_dp")
    val SHOW_HIDDEN_APPS = booleanPreferencesKey("show_hidden_apps")
    val IS_DARK_GLASS = booleanPreferencesKey("is_dark_glass")
    val HAS_SEEN_ONE_UI_TIP = booleanPreferencesKey("has_seen_one_ui_tip")
    val HAS_INITIALIZED_LAYOUT = booleanPreferencesKey("has_initialized_layout")
    val HOME_PAGES_RAW = stringPreferencesKey("home_pages_raw")
    val DOCK_APPS_RAW = stringPreferencesKey("dock_apps_raw")
    val HIDDEN_APPS = stringSetPreferencesKey("hidden_apps")
    val CATEGORY_OVERRIDES = stringSetPreferencesKey("category_overrides")
    val CUSTOM_BACKDROP_PATH = stringPreferencesKey("custom_backdrop_path")
  }

  val settingsFlow: Flow<LauncherSettings> =
    context.launcherDataStore.data.map { prefs ->
      val pagesRaw = prefs[Keys.HOME_PAGES_RAW]
      val pages =
        if (pagesRaw.isNullOrEmpty()) {
          emptyList()
        } else {
          pagesRaw.split(PAGE_SEPARATOR).map { pageStr ->
            if (pageStr.isEmpty()) emptyList() else pageStr.split(ITEM_SEPARATOR).filter { it.isNotBlank() }
          }
        }

      val dockRaw = prefs[Keys.DOCK_APPS_RAW]
      val dock =
        if (dockRaw.isNullOrEmpty()) {
          emptyList()
        } else {
          dockRaw.split(ITEM_SEPARATOR).filter { it.isNotBlank() }.take(4)
        }

      val overrides =
        (prefs[Keys.CATEGORY_OVERRIDES] ?: emptySet())
          .mapNotNull { entry ->
            val parts = entry.split(OVERRIDE_SEPARATOR, limit = 2)
            if (parts.size == 2) {
              val category = AppCategory.fromNameOrNull(parts[1])
              if (category != null) parts[0] to category else null
            } else {
              null
            }
          }
          .toMap()

      LauncherSettings(
        blurStrength = (prefs[Keys.BLUR_STRENGTH] ?: 20f).coerceIn(0f, 32f),
        glassAlpha = (prefs[Keys.GLASS_ALPHA] ?: 0.20f).coerceIn(0.08f, 0.45f),
        iconSizeDp = (prefs[Keys.ICON_SIZE_DP] ?: 56f).coerceIn(46f, 70f),
        showHiddenApps = prefs[Keys.SHOW_HIDDEN_APPS] ?: false,
        isDarkGlass = prefs[Keys.IS_DARK_GLASS] ?: false,
        hasSeenOneUiTip = prefs[Keys.HAS_SEEN_ONE_UI_TIP] ?: false,
        hasInitializedLayout = prefs[Keys.HAS_INITIALIZED_LAYOUT] ?: false,
        homePages = pages,
        dockApps = dock,
        hiddenApps = prefs[Keys.HIDDEN_APPS] ?: emptySet(),
        categoryOverrides = overrides,
        customBackdropPath = prefs[Keys.CUSTOM_BACKDROP_PATH]?.takeIf { it.isNotBlank() },
      )
    }

  suspend fun initializeDefaultLayout(pages: List<List<String>>, dock: List<String>) {
    context.launcherDataStore.edit { prefs ->
      if (prefs[Keys.HAS_INITIALIZED_LAYOUT] != true) {
        prefs[Keys.HAS_INITIALIZED_LAYOUT] = true
        prefs[Keys.HOME_PAGES_RAW] = encodePages(pages)
        prefs[Keys.DOCK_APPS_RAW] = dock.take(4).joinToString(ITEM_SEPARATOR)
      }
    }
  }

  suspend fun saveHomeLayout(pages: List<List<String>>, dock: List<String>) {
    context.launcherDataStore.edit { prefs ->
      prefs[Keys.HAS_INITIALIZED_LAYOUT] = true
      prefs[Keys.HOME_PAGES_RAW] = encodePages(pages)
      prefs[Keys.DOCK_APPS_RAW] = dock.take(4).joinToString(ITEM_SEPARATOR)
    }
  }

  suspend fun setBlurStrength(value: Float) {
    context.launcherDataStore.edit { it[Keys.BLUR_STRENGTH] = value.coerceIn(0f, 32f) }
  }

  suspend fun setGlassAlpha(value: Float) {
    context.launcherDataStore.edit { it[Keys.GLASS_ALPHA] = value.coerceIn(0.08f, 0.45f) }
  }

  suspend fun setIconSizeDp(value: Float) {
    context.launcherDataStore.edit { it[Keys.ICON_SIZE_DP] = value.coerceIn(46f, 70f) }
  }

  suspend fun setShowHiddenApps(show: Boolean) {
    context.launcherDataStore.edit { it[Keys.SHOW_HIDDEN_APPS] = show }
  }

  suspend fun setDarkGlass(dark: Boolean) {
    context.launcherDataStore.edit { it[Keys.IS_DARK_GLASS] = dark }
  }

  suspend fun markOneUiTipSeen() {
    context.launcherDataStore.edit { it[Keys.HAS_SEEN_ONE_UI_TIP] = true }
  }

  suspend fun setCategoryOverride(packageName: String, category: AppCategory) {
    context.launcherDataStore.edit { prefs ->
      val current = (prefs[Keys.CATEGORY_OVERRIDES] ?: emptySet()).toMutableSet()
      current.removeAll { it.startsWith("$packageName$OVERRIDE_SEPARATOR") }
      current.add("$packageName$OVERRIDE_SEPARATOR${category.name}")
      prefs[Keys.CATEGORY_OVERRIDES] = current
    }
  }

  suspend fun resetAllCategoryOverrides() {
    context.launcherDataStore.edit { prefs -> prefs.remove(Keys.CATEGORY_OVERRIDES) }
  }

  suspend fun setAppHidden(packageName: String, hidden: Boolean) {
    context.launcherDataStore.edit { prefs ->
      val current = (prefs[Keys.HIDDEN_APPS] ?: emptySet()).toMutableSet()
      if (hidden) current.add(packageName) else current.remove(packageName)
      prefs[Keys.HIDDEN_APPS] = current
    }
  }

  suspend fun setCustomBackdropPath(path: String?) {
    context.launcherDataStore.edit { prefs ->
      if (path.isNullOrBlank()) {
        prefs.remove(Keys.CUSTOM_BACKDROP_PATH)
      } else {
        prefs[Keys.CUSTOM_BACKDROP_PATH] = path
      }
    }
  }

  private fun encodePages(pages: List<List<String>>): String {
    return pages.joinToString(PAGE_SEPARATOR) { page -> page.joinToString(ITEM_SEPARATOR) }
  }

  companion object {
    private const val PAGE_SEPARATOR = "||"
    private const val ITEM_SEPARATOR = ","
    private const val OVERRIDE_SEPARATOR = "::"
  }
}
