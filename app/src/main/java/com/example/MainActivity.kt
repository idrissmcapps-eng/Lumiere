package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.HomeGridEntry
import com.example.ui.ActiveOverlay
import com.example.ui.LauncherViewModel
import com.example.ui.components.AppContextMenuOverlay
import com.example.ui.components.AppLibraryOverlay
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.CreateFolderOverlay
import com.example.ui.components.FolderPickerOverlay
import com.example.ui.components.HomeScreen
import com.example.ui.components.OpenFolderOverlay
import com.example.ui.components.SpotlightOverlay
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.LumiereTheme

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
        )

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val brightnessEvent by viewModel.brightnessEvents.collectAsStateWithLifecycle()

            LaunchedEffect(brightnessEvent) {
                brightnessEvent?.let { value ->
                    val lp = window.attributes
                    lp.screenBrightness = value.coerceIn(0.08f, 1f)
                    window.attributes = lp
                }
            }

            // Stay resilient as a home launcher when back is pressed in edit mode
            BackHandler(enabled = state.isEditMode && state.activeOverlay == ActiveOverlay.None) {
                viewModel.setEditMode(false)
            }

            LumiereTheme(darkGlass = state.isDarkGlassEffective) {
                LumiereLauncherRoot(
                    state = state,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTelemetryNow()
    }
}

@Composable
private fun LumiereLauncherRoot(
    state: com.example.ui.LauncherUiState,
    viewModel: LauncherViewModel,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed wallpaper layer
        WallpaperBackdrop(
            wallpaper = state.prefs.wallpaper,
            customWallpaperPath = state.prefs.customWallpaperPath,
        )

        // Adaptive Tablet Home Screen + Widgets + Floating Dock
        HomeScreen(
            state = state,
            onAppClick = viewModel::launchApp,
            onAppLongClick = { app ->
                viewModel.showOverlay(ActiveOverlay.AppContextMenu(app = app))
            },
            onFolderClick = { folderId ->
                viewModel.showOverlay(ActiveOverlay.OpenFolder(folderId))
            },
            onToggleEditMode = viewModel::setEditMode,
            onOpenSpotlight = { viewModel.showOverlay(ActiveOverlay.Spotlight) },
            onOpenControlCenter = { viewModel.showOverlay(ActiveOverlay.ControlCenter) },
            onOpenAppLibrary = { viewModel.showOverlay(ActiveOverlay.AppLibrary) },
            onToggleClockStyle = {
                viewModel.setUseAnalogClock(!state.prefs.useAnalogClock)
            },
            onOpenSystemSettings = viewModel::openSystemSettings,
            onQuickNoteChange = viewModel::updateQuickNote,
            onHideEntry = { entry ->
                when (entry) {
                    is HomeGridEntry.App -> viewModel.hideFromHome(entry.item.packageName)
                    is HomeGridEntry.Folder -> viewModel.deleteFolder(entry.folder.id)
                }
            },
            onMoveEntry = viewModel::moveHomeEntry,
        )

        // App Library overlay
        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.AppLibrary,
            enter = fadeIn() + scaleIn(initialScale = 0.96f),
            exit = fadeOut() + scaleOut(targetScale = 0.96f),
        ) {
            AppLibraryOverlay(
                state = state,
                onQueryChange = viewModel::updateLibraryQuery,
                onToggleViewMode = viewModel::toggleLibraryViewMode,
                onExpandCategory = viewModel::expandLibraryCategory,
                onAppClick = viewModel::launchApp,
                onAppLongClick = { app ->
                    viewModel.showOverlay(ActiveOverlay.AppContextMenu(app = app))
                },
                onDismiss = viewModel::dismissOverlay,
            )
        }

        // Spotlight Search overlay
        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.Spotlight,
            enter = fadeIn() + slideInVertically { -it / 8 },
            exit = fadeOut() + slideOutVertically { -it / 8 },
        ) {
            SpotlightOverlay(
                state = state,
                shortcuts = viewModel.systemShortcuts,
                onQueryChange = viewModel::updateSpotlightQuery,
                onAppClick = viewModel::launchApp,
                onShortcutClick = viewModel::openSystemShortcut,
                onWebSearch = viewModel::openWebSearch,
                onDismiss = viewModel::dismissOverlay,
            )
        }

        // Control Center overlay
        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.ControlCenter,
            enter = fadeIn() + slideInVertically { -it / 10 },
            exit = fadeOut() + slideOutVertically { -it / 10 },
        ) {
            ControlCenterOverlay(
                state = state,
                onWifiClick = viewModel::openWifiPanel,
                onBluetoothClick = viewModel::openBluetoothSettings,
                onAirplaneClick = viewModel::openAirplaneSettings,
                onMobileDataClick = viewModel::openMobileDataSettings,
                onBrightnessChange = viewModel::setWindowBrightness,
                onVolumeChange = viewModel::setMediaVolume,
                onSelectWallpaper = viewModel::selectWallpaper,
                onPickCustomWallpaper = viewModel::importCustomWallpaper,
                onSelectGlassMode = viewModel::setGlassMode,
                onSelectIconSize = viewModel::setIconSize,
                onToggleLabels = viewModel::setShowLabels,
                onToggleAnalogClock = viewModel::setUseAnalogClock,
                onStartEditMode = { viewModel.setEditMode(true) },
                onRestoreHidden = viewModel::restoreAllHiddenApps,
                onSetDefaultHome = viewModel::openDefaultHomeSettings,
                onOpenSystemSettings = viewModel::openSystemSettings,
                onDismiss = viewModel::dismissOverlay,
            )
        }

        // Open Folder overlay
        val openFolderId = (state.activeOverlay as? ActiveOverlay.OpenFolder)?.folderId
        val openFolder = state.prefs.folders.firstOrNull { it.id == openFolderId }
        if (openFolder != null) {
            val resolvedApps = openFolder.packages.mapNotNull { pkg ->
                state.allApps.firstOrNull { it.packageName == pkg }
            }
            OpenFolderOverlay(
                folder = openFolder,
                apps = resolvedApps,
                onRename = { newTitle -> viewModel.renameFolder(openFolder.id, newTitle) },
                onDeleteFolder = { viewModel.deleteFolder(openFolder.id) },
                onAppClick = viewModel::launchApp,
                onAppLongClick = { app ->
                    viewModel.showOverlay(
                        ActiveOverlay.AppContextMenu(app = app, folderId = openFolder.id)
                    )
                },
                onDismiss = viewModel::dismissOverlay,
            )
        }

        // App Context Menu overlay
        val ctxOverlay = state.activeOverlay as? ActiveOverlay.AppContextMenu
        if (ctxOverlay != null) {
            val app = ctxOverlay.app
            val isPinned = app.packageName in state.prefs.pinnedDockPackages
            val isHidden = app.packageName in state.prefs.hiddenPackages
            AppContextMenuOverlay(
                app = app,
                isPinnedToDock = isPinned,
                isHiddenFromHome = isHidden,
                inFolderId = ctxOverlay.folderId,
                onOpen = { viewModel.launchApp(app) },
                onTogglePinDock = { viewModel.togglePinToDock(app.packageName) },
                onAddToFolder = {
                    if (state.prefs.folders.isEmpty()) {
                        viewModel.showOverlay(ActiveOverlay.CreateFolderDialog(seedApp = app))
                    } else {
                        viewModel.showOverlay(ActiveOverlay.FolderPicker(app = app))
                    }
                },
                onRemoveFromFolder = {
                    ctxOverlay.folderId?.let { viewModel.removeAppFromFolder(it, app.packageName) }
                },
                onToggleHomeVisibility = {
                    if (isHidden) viewModel.showOnHome(app.packageName)
                    else viewModel.hideFromHome(app.packageName)
                },
                onAppInfo = { viewModel.openAppInfo(app.packageName) },
                onUninstall = { viewModel.requestUninstall(app.packageName) },
                onDismiss = viewModel::dismissOverlay,
            )
        }

        // Folder Picker overlay
        val pickerOverlay = state.activeOverlay as? ActiveOverlay.FolderPicker
        if (pickerOverlay != null) {
            FolderPickerOverlay(
                app = pickerOverlay.app,
                folders = state.prefs.folders,
                onPickFolder = { folderId ->
                    viewModel.addAppToFolder(folderId, pickerOverlay.app.packageName)
                },
                onCreateNew = {
                    viewModel.showOverlay(ActiveOverlay.CreateFolderDialog(seedApp = pickerOverlay.app))
                },
                onDismiss = viewModel::dismissOverlay,
            )
        }

        // Create Folder overlay
        val createOverlay = state.activeOverlay as? ActiveOverlay.CreateFolderDialog
        if (createOverlay != null) {
            CreateFolderOverlay(
                seedApp = createOverlay.seedApp,
                onCreate = { title -> viewModel.createFolder(title, createOverlay.seedApp) },
                onDismiss = viewModel::dismissOverlay,
            )
        }
    }
}
