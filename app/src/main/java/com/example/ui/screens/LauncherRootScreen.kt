package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.GlassAppContextMenu
import com.example.ui.components.GlassSurface
import com.example.ui.components.PageDotsIndicator
import com.example.ui.theme.BackdropState
import com.example.ui.theme.GlassHomeTheme
import com.example.ui.theme.GlassVisualConfig
import com.example.viewmodel.AppLocation
import com.example.viewmodel.LauncherViewModel
import com.example.viewmodel.SwapSlot
import kotlin.math.absoluteValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LauncherRootScreen(viewModel: LauncherViewModel) {
  val settings by viewModel.settings.collectAsStateWithLifecycle()
  val allVisibleApps by viewModel.visibleApps.collectAsStateWithLifecycle()
  val homePagesApps by viewModel.homePagesApps.collectAsStateWithLifecycle()
  val dockApps by viewModel.dockAppsList.collectAsStateWithLifecycle()
  val suggestionsApps by viewModel.suggestionsApps.collectAsStateWithLifecycle()
  val recentlyAddedApps by viewModel.recentlyAddedApps.collectAsStateWithLifecycle()
  val categorizedGroups by viewModel.categorizedGroups.collectAsStateWithLifecycle()
  val wallpaperState by viewModel.wallpaperState.collectAsStateWithLifecycle()

  val isSearchOpen by viewModel.isSearchOpen.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
  val contextMenuTarget by viewModel.contextMenuTarget.collectAsStateWithLifecycle()
  val isRearrangeMode by viewModel.isRearrangeMode.collectAsStateWithLifecycle()
  val selectedSwapSource by viewModel.selectedSwapSource.collectAsStateWithLifecycle()
  val showOneUiTipDialog by viewModel.showOneUiTipDialog.collectAsStateWithLifecycle()
  val statusBannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

  val totalPages = homePagesApps.size + 1
  val appLibraryIndex = homePagesApps.size
  val pagerState = rememberPagerState(initialPage = 0, pageCount = { totalPages })
  val coroutineScope = rememberCoroutineScope()

  var rootWidthPx by remember { mutableIntStateOf(0) }
  var rootHeightPx by remember { mutableIntStateOf(0) }

  // Return to Page 1 (index 0) when Home button is pressed
  LaunchedEffect(Unit) {
    viewModel.homeButtonPressEvent.collect {
      if (pagerState.currentPage != 0) {
        pagerState.animateScrollToPage(0)
      }
    }
  }

  // Auto-dismiss transient status banner
  LaunchedEffect(statusBannerMessage) {
    if (statusBannerMessage != null) {
      delay(2200L)
      viewModel.dismissStatusBanner()
    }
  }

  // Back navigation handling (never exit launcher via Back)
  BackHandler(enabled = true) {
    when {
      showOneUiTipDialog -> viewModel.dismissOneUiTipDialog()
      contextMenuTarget != null -> viewModel.dismissContextMenu()
      isSettingsOpen -> viewModel.closeSettings()
      selectedCategory != null -> viewModel.closeCategory()
      isSearchOpen -> viewModel.closeSearch()
      isRearrangeMode -> viewModel.exitRearrangeMode()
      pagerState.currentPage != 0 -> {
        coroutineScope.launch { pagerState.animateScrollToPage(0) }
      }
    }
  }

  val scrollPosition = pagerState.currentPage + pagerState.currentPageOffsetFraction
  val parallaxOffsetPx = -scrollPosition * 28f

  val glassConfig =
    GlassVisualConfig(
      blurStrengthDp = settings.blurStrength,
      glassAlpha = settings.glassAlpha,
      isDarkGlass = settings.isDarkGlass,
      iconSizeDp = settings.iconSizeDp,
    )

  val backdropState =
    BackdropState(
      wallpaperState = wallpaperState,
      rootWidthPx = rootWidthPx,
      rootHeightPx = rootHeightPx,
      parallaxOffsetPx = parallaxOffsetPx,
    )

  val iconSize = settings.iconSizeDp.dp
  val showDock = pagerState.currentPage < appLibraryIndex
  val dockAlpha by
    animateFloatAsState(
      targetValue = if (showDock) 1f else 0f,
      animationSpec = spring(stiffness = 450f),
      label = "dock_alpha",
    )

  GlassHomeTheme(glassConfig = glassConfig, backdropState = backdropState) {
    Box(
      modifier =
        Modifier.fillMaxSize().onSizeChanged { size ->
          rootWidthPx = size.width
          rootHeightPx = size.height
        }
    ) {
      // Optional custom backdrop image if user picked one in Settings;
      // otherwise windowShowWallpaper=true renders the real system wallpaper behind this transparent root.
      if (settings.customBackdropPath != null && wallpaperState.wallpaperBitmap != null) {
        Image(
          bitmap = wallpaperState.wallpaperBitmap!!,
          contentDescription = null,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      // Subtle dark scrim only for readability when dark glass mode is active
      if (settings.isDarkGlass) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.14f)))
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
      ) {
        Spacer(modifier = Modifier.height(8.dp))

        HorizontalPager(
          state = pagerState,
          beyondViewportPageCount = 1,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { page ->
          val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
          val pageScale = 1f - (pageOffset.absoluteValue * 0.04f).coerceAtMost(0.06f)

          Box(
            modifier =
              Modifier.fillMaxSize().graphicsLayer {
                scaleX = pageScale
                scaleY = pageScale
              }
          ) {
            if (page < homePagesApps.size) {
              val pageApps = homePagesApps[page]
              HomePageScreen(
                pageIndex = page,
                isLastHomePage = page == homePagesApps.lastIndex,
                apps = pageApps,
                hiddenPackages = settings.hiddenApps,
                iconSize = iconSize,
                isRearranging = isRearrangeMode,
                selectedSwapSource = selectedSwapSource,
                onAppClick = { app, itemIndex ->
                  if (isRearrangeMode) {
                    viewModel.onRearrangeSlotTapped(SwapSlot.Home(page, itemIndex))
                  } else {
                    viewModel.launchApp(app)
                  }
                },
                onAppLongClick = { app, itemIndex ->
                  viewModel.openContextMenu(app, AppLocation.HomeGrid(page, itemIndex))
                },
                onRemoveApp = { itemIndex -> viewModel.removeFromHome(page, itemIndex) },
                onEmptyLongPress = { viewModel.openSettings() },
                onSwipeDownSearch = { viewModel.openSearch() },
                onExitRearrange = { viewModel.exitRearrangeMode() },
                onAddPage = { viewModel.addEmptyHomePage() },
              )
            } else {
              AppLibraryScreen(
                allVisibleApps = allVisibleApps,
                suggestionsApps = suggestionsApps,
                recentlyAddedApps = recentlyAddedApps,
                categorizedGroups = categorizedGroups,
                hiddenPackages = settings.hiddenApps,
                onAppClick = { app -> viewModel.launchApp(app) },
                onAppLongClick = { app ->
                  viewModel.openContextMenu(app, AppLocation.AppLibrary)
                },
                onCategoryClick = { category -> viewModel.openCategory(category) },
                onOpenSettings = { viewModel.openSettings() },
              )
            }
          }
        }

        // Page Dots Indicator (triple-tap opens Switch to One UI / Settings)
        PageDotsIndicator(
          pageCount = totalPages,
          currentPage = pagerState.currentPage,
          onSelectPage = { targetPage ->
            coroutineScope.launch { pagerState.animateScrollToPage(targetPage) }
          },
          onTripleTap = { viewModel.openSettings() },
          modifier = Modifier.padding(vertical = 8.dp),
        )

        // Glass Dock (visible on Home pages, smoothly hidden on App Library)
        if (showDock || dockAlpha > 0.02f) {
          Box(
            modifier =
              Modifier.graphicsLayer { alpha = dockAlpha }.padding(bottom = 10.dp),
          ) {
            GlassDockBar(
              dockApps = dockApps,
              hiddenPackages = settings.hiddenApps,
              iconSize = iconSize,
              isRearranging = isRearrangeMode,
              selectedSwapSource = selectedSwapSource,
              onAppClick = { app, dockIndex ->
                if (isRearrangeMode) {
                  viewModel.onRearrangeSlotTapped(SwapSlot.Dock(dockIndex))
                } else {
                  viewModel.launchApp(app)
                }
              },
              onAppLongClick = { app, dockIndex ->
                viewModel.openContextMenu(app, AppLocation.Dock(dockIndex))
              },
              onRemoveApp = { dockIndex -> viewModel.removeFromDock(dockIndex) },
            )
          }
        }
      }

      // Full-screen Category A-Z Modal
      val categoryApps =
        remember(selectedCategory, categorizedGroups) {
          categorizedGroups.firstOrNull { it.first == selectedCategory }?.second.orEmpty()
        }
      CategoryDetailOverlay(
        category = selectedCategory,
        apps = categoryApps,
        hiddenPackages = settings.hiddenApps,
        iconSize = iconSize,
        onClose = { viewModel.closeCategory() },
        onAppClick = { app -> viewModel.launchApp(app) },
        onAppLongClick = { app -> viewModel.openContextMenu(app, AppLocation.AppLibrary) },
      )

      // Swipe-down Search Overlay
      SearchOverlayScreen(
        visible = isSearchOpen,
        query = searchQuery,
        allVisibleApps = allVisibleApps,
        suggestions = suggestionsApps,
        hiddenPackages = settings.hiddenApps,
        iconSize = iconSize,
        onQueryChange = viewModel::updateSearchQuery,
        onDismiss = viewModel::closeSearch,
        onAppClick = viewModel::launchApp,
        onAppLongClick = { app -> viewModel.openContextMenu(app, AppLocation.AppLibrary) },
      )

      // Launcher Settings & One UI Switcher
      SettingsSheet(
        visible = isSettingsOpen,
        settings = settings,
        onClose = viewModel::closeSettings,
        onSwitchToOneUi = viewModel::onSwitchToOneUiClicked,
        onBlurChange = viewModel::setBlurStrength,
        onAlphaChange = viewModel::setGlassAlpha,
        onIconSizeChange = viewModel::setIconSizeDp,
        onDarkGlassChange = viewModel::setDarkGlass,
        onShowHiddenChange = viewModel::setShowHiddenApps,
        onResetCategories = viewModel::resetAllCategoryOverrides,
        onPickBackdropUri = viewModel::setCustomBackdropUri,
        onClearBackdrop = viewModel::clearCustomBackdrop,
      )

      // Long-Press Glass Context Menu
      GlassAppContextMenu(
        target = contextMenuTarget,
        isHidden = contextMenuTarget?.app?.packageName in settings.hiddenApps,
        isInDock = contextMenuTarget?.app?.componentKey in settings.dockApps,
        onDismiss = viewModel::dismissContextMenu,
        onMoveCategory = { category ->
          contextMenuTarget?.let { viewModel.moveAppToCategory(it.app, category) }
        },
        onOpenAppInfo = { contextMenuTarget?.let { viewModel.openAppInfo(it.app) } },
        onUninstall = { contextMenuTarget?.let { viewModel.uninstallApp(it.app) } },
        onToggleHide = { contextMenuTarget?.let { viewModel.toggleHideApp(it.app) } },
        onStartRearrange = {
          val initialSwap =
            when (val loc = contextMenuTarget?.location) {
              is AppLocation.HomeGrid -> SwapSlot.Home(loc.pageIndex, loc.itemIndex)
              is AppLocation.Dock -> SwapSlot.Dock(loc.dockIndex)
              else -> null
            }
          viewModel.enterRearrangeMode(initialSwap)
        },
        onAddToHome = { contextMenuTarget?.let { viewModel.addAppToHome(it.app) } },
        onRemoveFromHome = viewModel::removeFromHome,
        onPinToDock = { contextMenuTarget?.let { viewModel.pinToDock(it.app) } },
        onRemoveFromDock = viewModel::removeFromDock,
      )

      // One-time explanation dialog for One UI Home switching
      OneUiSwitchExplanationDialog(
        visible = showOneUiTipDialog,
        onConfirm = viewModel::confirmOneUiTipAndSwitch,
        onDismiss = viewModel::dismissOneUiTipDialog,
      )

      // Transient Glass Toast Banner
      AnimatedVisibility(
        visible = statusBannerMessage != null,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = Alignment.TopCenter.let { Modifier.align(it).statusBarsPadding().padding(top = 12.dp) },
      ) {
        statusBannerMessage?.let { msg ->
          GlassSurface(cornerRadius = 20.dp, shadowElevation = 10.dp) {
            Text(
              text = msg,
              style = MaterialTheme.typography.bodyMedium,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
          }
        }
      }
    }
  }
}
