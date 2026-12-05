package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.WallpaperRepository
import com.example.data.WallpaperVisualState
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.model.LauncherSettings
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppLocation {
  data class HomeGrid(val pageIndex: Int, val itemIndex: Int) : AppLocation

  data class Dock(val dockIndex: Int) : AppLocation

  data object AppLibrary : AppLibraryMarker, AppLocation
}

interface AppLibraryMarker

data class ContextMenuTarget(val app: InstalledApp, val location: AppLocation)

sealed interface SwapSlot {
  data class Home(val pageIndex: Int, val itemIndex: Int) : SwapSlot

  data class Dock(val dockIndex: Int) : SwapSlot
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

  private val prefsRepo = LauncherPreferencesRepository(application)
  private val appsRepo = InstalledAppsRepository(application)
  private val wallpaperRepo = WallpaperRepository(application)

  val settings: StateFlow<LauncherSettings> =
    prefsRepo.settingsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = LauncherSettings(),
    )

  private val _allApps = MutableStateFlow<List<InstalledApp>>(emptyList())
  val allApps: StateFlow<List<InstalledApp>> = _allApps.asStateFlow()

  private val _wallpaperState = MutableStateFlow(WallpaperVisualState())
  val wallpaperState: StateFlow<WallpaperVisualState> = _wallpaperState.asStateFlow()

  private val _recentLaunchedKeys = MutableStateFlow<List<String>>(emptyList())

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _isSearchOpen = MutableStateFlow(false)
  val isSearchOpen: StateFlow<Boolean> = _isSearchOpen.asStateFlow()

  private val _selectedCategory = MutableStateFlow<AppCategory?>(null)
  val selectedCategory: StateFlow<AppCategory?> = _selectedCategory.asStateFlow()

  private val _isSettingsOpen = MutableStateFlow(false)
  val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

  private val _contextMenuTarget = MutableStateFlow<ContextMenuTarget?>(null)
  val contextMenuTarget: StateFlow<ContextMenuTarget?> = _contextMenuTarget.asStateFlow()

  private val _isRearrangeMode = MutableStateFlow(false)
  val isRearrangeMode: StateFlow<Boolean> = _isRearrangeMode.asStateFlow()

  private val _selectedSwapSource = MutableStateFlow<SwapSlot?>(null)
  val selectedSwapSource: StateFlow<SwapSlot?> = _selectedSwapSource.asStateFlow()

  private val _showOneUiTipDialog = MutableStateFlow(false)
  val showOneUiTipDialog: StateFlow<Boolean> = _showOneUiTipDialog.asStateFlow()

  private val _statusBannerMessage = MutableStateFlow<String?>(null)
  val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

  private val _homeButtonPressEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 4)
  val homeButtonPressEvent: SharedFlow<Unit> = _homeButtonPressEvent.asSharedFlow()

  val visibleApps: StateFlow<List<InstalledApp>> =
    combine(_allApps, settings) { apps, cfg ->
        if (cfg.showHiddenApps) apps else apps.filterNot { it.packageName in cfg.hiddenApps }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val homePagesApps: StateFlow<List<List<InstalledApp>>> =
    combine(visibleApps, settings) { apps, cfg ->
        val byComponent = apps.associateBy { it.componentKey }
        val byPackage = apps.associateBy { it.packageName }
        val pages =
          cfg.homePages.map { keys ->
            keys.mapNotNull { key -> byComponent[key] ?: byPackage[key] }
          }
        if (pages.isEmpty()) listOf(emptyList()) else pages
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf(emptyList()))

  val dockAppsList: StateFlow<List<InstalledApp>> =
    combine(visibleApps, settings) { apps, cfg ->
        val byComponent = apps.associateBy { it.componentKey }
        val byPackage = apps.associateBy { it.packageName }
        cfg.dockApps.mapNotNull { key -> byComponent[key] ?: byPackage[key] }.take(4)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val suggestionsApps: StateFlow<List<InstalledApp>> =
    combine(visibleApps, _recentLaunchedKeys) { apps, recentKeys ->
        val byComponent = apps.associateBy { it.componentKey }
        val recent = recentKeys.mapNotNull { byComponent[it] }
        val preferredPackages =
          listOf(
            "com.whatsapp",
            "com.google.android.youtube",
            "com.android.chrome",
            "com.sec.android.app.sbrowser",
            "com.spotify.music",
            "com.instagram.android",
            "com.google.android.apps.maps",
            "com.google.android.gm",
          )
        val prioritized =
          preferredPackages.mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }
        (recent + prioritized + apps).distinctBy { it.componentKey }.take(4)
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val recentlyAddedApps: StateFlow<List<InstalledApp>> =
    visibleApps
      .combine(_allApps) { visible, _ ->
        val nonSystem =
          visible
            .filter { !it.isSystemApp && it.firstInstallTime > 0L }
            .sortedByDescending { it.firstInstallTime }
        if (nonSystem.size >= 4) {
          nonSystem.take(4)
        } else {
          (nonSystem + visible.sortedByDescending { it.firstInstallTime })
            .distinctBy { it.componentKey }
            .take(4)
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val categorizedGroups: StateFlow<List<Pair<AppCategory, List<InstalledApp>>>> =
    visibleApps
      .combine(settings) { apps, _ ->
        val grouped = apps.groupBy { it.category }
        AppCategory.entries.mapNotNull { category ->
          val list = grouped[category]?.sortedBy { it.label.lowercase() }.orEmpty()
          if (list.isNotEmpty()) category to list else null
        }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  init {
    viewModelScope.launch {
      combine(appsRepo.observePackageChanges(), prefsRepo.settingsFlow) { _, cfg -> cfg }
        .collect { cfg ->
          val loaded = appsRepo.loadInstalledApps(cfg.categoryOverrides)
          _allApps.value = loaded
          if (!cfg.hasInitializedLayout && loaded.isNotEmpty()) {
            seedInitialLayout(loaded)
          }
        }
    }

    viewModelScope.launch {
      prefsRepo.settingsFlow.collect { cfg ->
        _wallpaperState.value = wallpaperRepo.loadWallpaperState(cfg.customBackdropPath)
      }
    }
  }

  fun refreshWallpaper() {
    viewModelScope.launch {
      _wallpaperState.value = wallpaperRepo.loadWallpaperState(settings.value.customBackdropPath)
    }
  }

  private suspend fun seedInitialLayout(apps: List<InstalledApp>) {
    val dockPriority =
      listOf(
        "dialer",
        "phone",
        "messaging",
        "messages",
        "camera",
        "chrome",
        "sbrowser",
        "browser",
      )
    val dockCandidates = mutableListOf<InstalledApp>()
    for (keyword in dockPriority) {
      if (dockCandidates.size >= 4) break
      val match =
        apps.firstOrNull { app ->
          app !in dockCandidates &&
            (app.packageName.contains(keyword, ignoreCase = true) ||
              app.label.contains(keyword, ignoreCase = true))
        }
      if (match != null) dockCandidates.add(match)
    }
    for (app in apps) {
      if (dockCandidates.size >= 4) break
      if (app !in dockCandidates) dockCandidates.add(app)
    }

    val remaining = apps.filterNot { it in dockCandidates }
    val page1 = remaining.take(16).map { it.componentKey }
    val page2 = remaining.drop(16).take(16).map { it.componentKey }
    val pages = if (page2.isNotEmpty()) listOf(page1, page2) else listOf(page1)
    prefsRepo.initializeDefaultLayout(pages = pages, dock = dockCandidates.map { it.componentKey })
  }

  fun onHomeButtonPressed() {
    _isSearchOpen.value = false
    _searchQuery.value = ""
    _selectedCategory.value = null
    _isSettingsOpen.value = false
    _contextMenuTarget.value = null
    _isRearrangeMode.value = false
    _selectedSwapSource.value = null
    _homeButtonPressEvent.tryEmit(Unit)
  }

  fun launchApp(app: InstalledApp) {
    if (_isRearrangeMode.value) return
    val ok = appsRepo.launchApp(app)
    if (ok) {
      val updated = (listOf(app.componentKey) + _recentLaunchedKeys.value).distinct().take(8)
      _recentLaunchedKeys.value = updated
      _isSearchOpen.value = false
      _searchQuery.value = ""
    }
  }

  fun openSearch() {
    _contextMenuTarget.value = null
    _isSearchOpen.value = true
  }

  fun closeSearch() {
    _isSearchOpen.value = false
    _searchQuery.value = ""
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun openCategory(category: AppCategory) {
    _selectedCategory.value = category
  }

  fun closeCategory() {
    _selectedCategory.value = null
  }

  fun openSettings() {
    _contextMenuTarget.value = null
    _isRearrangeMode.value = false
    _selectedSwapSource.value = null
    _isSettingsOpen.value = true
  }

  fun closeSettings() {
    _isSettingsOpen.value = false
  }

  fun openContextMenu(app: InstalledApp, location: AppLocation) {
    _contextMenuTarget.value = ContextMenuTarget(app = app, location = location)
  }

  fun dismissContextMenu() {
    _contextMenuTarget.value = null
  }

  fun openAppInfo(app: InstalledApp) {
    _contextMenuTarget.value = null
    appsRepo.openAppInfo(app.packageName)
  }

  fun uninstallApp(app: InstalledApp) {
    _contextMenuTarget.value = null
    appsRepo.requestUninstall(app.packageName)
  }

  fun moveAppToCategory(app: InstalledApp, category: AppCategory) {
    viewModelScope.launch {
      prefsRepo.setCategoryOverride(app.packageName, category)
      _contextMenuTarget.value = null
    }
  }

  fun toggleHideApp(app: InstalledApp) {
    viewModelScope.launch {
      val currentlyHidden = app.packageName in settings.value.hiddenApps
      prefsRepo.setAppHidden(app.packageName, !currentlyHidden)
      _contextMenuTarget.value = null
    }
  }

  fun addAppToHome(app: InstalledApp) {
    viewModelScope.launch {
      val currentPages = settings.value.homePages.map { it.toMutableList() }.toMutableList()
      if (currentPages.isEmpty()) currentPages.add(mutableListOf())
      val alreadyPlaced = currentPages.any { it.contains(app.componentKey) }
      if (!alreadyPlaced) {
        val targetPage = currentPages.firstOrNull { it.size < MAX_APPS_PER_PAGE }
        if (targetPage != null) {
          targetPage.add(app.componentKey)
        } else {
          currentPages.add(mutableListOf(app.componentKey))
        }
        prefsRepo.saveHomeLayout(currentPages, settings.value.dockApps)
        showStatus("Added ${app.label} to Home")
      } else {
        showStatus("${app.label} is already on Home")
      }
      _contextMenuTarget.value = null
    }
  }

  fun removeFromHome(pageIndex: Int, itemIndex: Int) {
    viewModelScope.launch {
      val pages = settings.value.homePages.map { it.toMutableList() }.toMutableList()
      if (pageIndex in pages.indices && itemIndex in pages[pageIndex].indices) {
        pages[pageIndex].removeAt(itemIndex)
        val cleaned = pages.filterIndexed { idx, list -> idx == 0 || list.isNotEmpty() }
        prefsRepo.saveHomeLayout(cleaned, settings.value.dockApps)
      }
      _contextMenuTarget.value = null
      _selectedSwapSource.value = null
    }
  }

  fun pinToDock(app: InstalledApp) {
    viewModelScope.launch {
      val dock = settings.value.dockApps.toMutableList()
      if (!dock.contains(app.componentKey)) {
        if (dock.size >= 4) {
          dock[3] = app.componentKey
        } else {
          dock.add(app.componentKey)
        }
        prefsRepo.saveHomeLayout(settings.value.homePages, dock)
        showStatus("Pinned ${app.label} to Dock")
      }
      _contextMenuTarget.value = null
    }
  }

  fun removeFromDock(dockIndex: Int) {
    viewModelScope.launch {
      val dock = settings.value.dockApps.toMutableList()
      if (dockIndex in dock.indices) {
        dock.removeAt(dockIndex)
        prefsRepo.saveHomeLayout(settings.value.homePages, dock)
      }
      _contextMenuTarget.value = null
      _selectedSwapSource.value = null
    }
  }

  fun enterRearrangeMode(initialSelection: SwapSlot? = null) {
    _contextMenuTarget.value = null
    _isRearrangeMode.value = true
    _selectedSwapSource.value = initialSelection
  }

  fun exitRearrangeMode() {
    _isRearrangeMode.value = false
    _selectedSwapSource.value = null
  }

  fun onRearrangeSlotTapped(target: SwapSlot) {
    val source = _selectedSwapSource.value
    if (source == null) {
      _selectedSwapSource.value = target
      return
    }
    if (source == target) {
      _selectedSwapSource.value = null
      return
    }

    viewModelScope.launch {
      val pages = settings.value.homePages.map { it.toMutableList() }.toMutableList()
      val dock = settings.value.dockApps.toMutableList()

      val sourceKey = getSlotKey(source, pages, dock)
      val targetKey = getSlotKey(target, pages, dock)

      if (sourceKey != null && targetKey != null) {
        setSlotKey(source, targetKey, pages, dock)
        setSlotKey(target, sourceKey, pages, dock)
        prefsRepo.saveHomeLayout(pages, dock)
      }
      _selectedSwapSource.value = null
    }
  }

  private fun getSlotKey(
    slot: SwapSlot,
    pages: List<List<String>>,
    dock: List<String>,
  ): String? {
    return when (slot) {
      is SwapSlot.Home -> pages.getOrNull(slot.pageIndex)?.getOrNull(slot.itemIndex)
      is SwapSlot.Dock -> dock.getOrNull(slot.dockIndex)
    }
  }

  private fun setSlotKey(
    slot: SwapSlot,
    key: String,
    pages: MutableList<MutableList<String>>,
    dock: MutableList<String>,
  ) {
    when (slot) {
      is SwapSlot.Home -> {
        if (slot.pageIndex in pages.indices && slot.itemIndex in pages[slot.pageIndex].indices) {
          pages[slot.pageIndex][slot.itemIndex] = key
        }
      }
      is SwapSlot.Dock -> {
        if (slot.dockIndex in dock.indices) {
          dock[slot.dockIndex] = key
        }
      }
    }
  }

  fun addEmptyHomePage() {
    viewModelScope.launch {
      val pages = settings.value.homePages.toMutableList()
      if (pages.size < 6) {
        pages.add(emptyList())
        prefsRepo.saveHomeLayout(pages, settings.value.dockApps)
      }
    }
  }

  // Settings controls
  fun setBlurStrength(value: Float) {
    viewModelScope.launch { prefsRepo.setBlurStrength(value) }
  }

  fun setGlassAlpha(value: Float) {
    viewModelScope.launch { prefsRepo.setGlassAlpha(value) }
  }

  fun setIconSizeDp(value: Float) {
    viewModelScope.launch { prefsRepo.setIconSizeDp(value) }
  }

  fun setDarkGlass(dark: Boolean) {
    viewModelScope.launch { prefsRepo.setDarkGlass(dark) }
  }

  fun setShowHiddenApps(show: Boolean) {
    viewModelScope.launch { prefsRepo.setShowHiddenApps(show) }
  }

  fun resetAllCategoryOverrides() {
    viewModelScope.launch {
      prefsRepo.resetAllCategoryOverrides()
      showStatus("All category overrides reset")
    }
  }

  fun setCustomBackdropUri(uri: Uri) {
    viewModelScope.launch {
      val savedPath = wallpaperRepo.saveCustomBackdropFromUri(uri)
      if (savedPath != null) {
        prefsRepo.setCustomBackdropPath(savedPath)
        showStatus("Blur backdrop updated")
      }
    }
  }

  fun clearCustomBackdrop() {
    viewModelScope.launch {
      val currentPath = settings.value.customBackdropPath
      wallpaperRepo.clearCustomBackdrop(currentPath)
      prefsRepo.setCustomBackdropPath(null)
      showStatus("Using system wallpaper")
    }
  }

  fun onSwitchToOneUiClicked() {
    if (!settings.value.hasSeenOneUiTip) {
      _showOneUiTipDialog.value = true
    } else {
      executeSwitchToOneUi()
    }
  }

  fun confirmOneUiTipAndSwitch() {
    viewModelScope.launch {
      prefsRepo.markOneUiTipSeen()
      _showOneUiTipDialog.value = false
      executeSwitchToOneUi()
    }
  }

  fun dismissOneUiTipDialog() {
    _showOneUiTipDialog.value = false
  }

  private fun executeSwitchToOneUi() {
    appsRepo.switchToOneUiHomeAndOpenSettings()
  }

  fun dismissStatusBanner() {
    _statusBannerMessage.value = null
  }

  private fun showStatus(msg: String) {
    _statusBannerMessage.value = msg
  }

  companion object {
    const val MAX_APPS_PER_PAGE = 20
  }
}
