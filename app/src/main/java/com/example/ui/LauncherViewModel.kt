package com.example.ui

import android.app.Application
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.SystemTelemetryProvider
import com.example.domain.SafeMathEvaluator
import com.example.model.AppCategory
import com.example.model.AppFolder
import com.example.model.AppItem
import com.example.model.GlassMode
import com.example.model.HomeGridEntry
import com.example.model.IconSizeOption
import com.example.model.LauncherPrefs
import com.example.model.SystemShortcut
import com.example.model.SystemTelemetry
import com.example.model.WallpaperOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object Spotlight : ActiveOverlay
    data object ControlCenter : ActiveOverlay
    data object AppLibrary : ActiveOverlay
    data class OpenFolder(val folderId: String) : ActiveOverlay
    data class AppContextMenu(val app: AppItem, val folderId: String? = null) : ActiveOverlay
    data class FolderPicker(val app: AppItem) : ActiveOverlay
    data class CreateFolderDialog(val seedApp: AppItem?) : ActiveOverlay
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppItem> = emptyList(),
    val homeEntries: List<HomeGridEntry> = emptyList(),
    val dockPinnedApps: List<AppItem> = emptyList(),
    val dockRecentApps: List<AppItem> = emptyList(),
    val categorizedApps: Map<AppCategory, List<AppItem>> = emptyMap(),
    val prefs: LauncherPrefs = LauncherPrefs(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val isEditMode: Boolean = false,
    val activeOverlay: ActiveOverlay = ActiveOverlay.None,
    val spotlightQuery: String = "",
    val libraryQuery: String = "",
    val libraryListView: Boolean = false,
    val expandedLibraryCategory: AppCategory? = null,
    val windowBrightness: Float = 0.72f,
) {
    val spotlightApps: List<AppItem>
        get() {
            val q = spotlightQuery.trim()
            if (q.isEmpty()) {
                val recentIds = prefs.recentLaunches.entries
                    .sortedByDescending { it.value }
                    .map { it.key }
                val recent = recentIds.mapNotNull { id -> allApps.firstOrNull { it.packageName == id } }
                return (recent + allApps).distinctBy { it.packageName }.take(8)
            }
            return allApps.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.packageName.contains(q, ignoreCase = true)
            }.take(12)
        }

    val spotlightCalculation: String?
        get() = SafeMathEvaluator.evaluate(spotlightQuery)

    val isDarkGlassEffective: Boolean
        get() = when (prefs.glassMode) {
            GlassMode.DARK -> true
            GlassMode.LIGHT -> false
            GlassMode.AUTO -> prefs.wallpaper == WallpaperOption.ABYSS
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application.applicationContext)
    private val prefsRepo = LauncherPreferencesRepository(application.applicationContext)
    private val telemetryProvider = SystemTelemetryProvider(application.applicationContext)

    private val _allApps = MutableStateFlow<List<AppItem>>(emptyList())
    private val _isLoading = MutableStateFlow(true)
    private val _telemetry = MutableStateFlow(telemetryProvider.snapshot())
    private val _isEditMode = MutableStateFlow(false)
    private val _activeOverlay = MutableStateFlow<ActiveOverlay>(ActiveOverlay.None)
    private val _spotlightQuery = MutableStateFlow("")
    private val _libraryQuery = MutableStateFlow("")
    private val _libraryListView = MutableStateFlow(false)
    private val _expandedLibraryCategory = MutableStateFlow<AppCategory?>(null)
    private val _windowBrightness = MutableStateFlow(0.72f)

    val systemShortcuts: List<SystemShortcut> = buildSystemShortcuts()

    private val overlayBundle = combine(
        _isEditMode,
        _activeOverlay,
        _spotlightQuery,
        _libraryQuery,
        _libraryListView,
    ) { edit, overlay, spotQ, libQ, libList ->
        OverlaySnapshot(edit, overlay, spotQ, libQ, libList)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        _allApps,
        prefsRepo.prefsFlow,
        _telemetry,
        overlayBundle,
        combine(_isLoading, _expandedLibraryCategory, _windowBrightness) { loading, expCat, bright ->
            Triple(loading, expCat, bright)
        },
    ) { apps, prefs, telemetry, ov, misc ->
        val appByPkg = apps.associateBy { it.packageName }
        val pinned = prefs.pinnedDockPackages.mapNotNull { appByPkg[it] }
        val pinnedSet = pinned.map { it.packageName }.toSet()

        val recent = prefs.recentLaunches.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .filter { it !in pinnedSet }
            .mapNotNull { appByPkg[it] }
            .take(2)

        val folderedSet = prefs.folders.flatMap { it.packages }.toSet()
        val entriesMap = LinkedHashMap<String, HomeGridEntry>()

        for (folder in prefs.folders) {
            val resolved = folder.packages.mapNotNull { appByPkg[it] }
            if (resolved.isNotEmpty()) {
                val entry = HomeGridEntry.Folder(folder, resolved)
                entriesMap[entry.entryKey] = entry
            }
        }

        for (app in apps) {
            if (app.packageName !in pinnedSet &&
                app.packageName !in prefs.hiddenPackages &&
                app.packageName !in folderedSet
            ) {
                val entry = HomeGridEntry.App(app)
                entriesMap[entry.entryKey] = entry
            }
        }

        val orderedEntries = ArrayList<HomeGridEntry>(entriesMap.size)
        for (key in prefs.customOrder) {
            entriesMap.remove(key)?.let { orderedEntries.add(it) }
        }
        orderedEntries.addAll(entriesMap.values)

        val categorized = buildCategories(apps, prefs)

        LauncherUiState(
            isLoading = misc.first,
            allApps = apps,
            homeEntries = orderedEntries,
            dockPinnedApps = pinned,
            dockRecentApps = recent,
            categorizedApps = categorized,
            prefs = prefs,
            telemetry = telemetry,
            isEditMode = ov.edit,
            activeOverlay = ov.overlay,
            spotlightQuery = ov.spotQ,
            libraryQuery = ov.libQ,
            libraryListView = ov.libList,
            expandedLibraryCategory = misc.second,
            windowBrightness = misc.third,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = LauncherUiState(),
    )

    private val _brightnessEvents = MutableStateFlow<Float?>(null)
    val brightnessEvents: StateFlow<Float?> = _brightnessEvents.asStateFlow()

    init {
        refreshApps()
        observePackageChanges()
        startTelemetryTicker()
    }

    private fun refreshApps() {
        viewModelScope.launch {
            val loaded = appsRepo.loadInstalledApps()
            _allApps.value = loaded
            _isLoading.value = false
            prefsRepo.seedDockIfNeeded(pickDefaultDockApps(loaded))
        }
    }

    private fun observePackageChanges() {
        viewModelScope.launch {
            appsRepo.observePackageChanges().collect {
                refreshApps()
            }
        }
    }

    private fun startTelemetryTicker() {
        viewModelScope.launch {
            while (isActive) {
                _telemetry.value = telemetryProvider.snapshot()
                delay(5_000L)
            }
        }
    }

    fun refreshTelemetryNow() {
        _telemetry.value = telemetryProvider.snapshot()
    }

    private fun pickDefaultDockApps(apps: List<AppItem>): List<String> {
        val preferredKeywords = listOf(
            "chrome", "browser", "dialer", "phone", "messaging", "messages",
            "camera", "photos", "gallery", "mail", "gmail", "settings", "store", "vending"
        )
        val picked = LinkedHashSet<String>()
        for (kw in preferredKeywords) {
            if (picked.size >= 5) break
            apps.firstOrNull {
                it.packageName.contains(kw, ignoreCase = true) ||
                    it.label.contains(kw, ignoreCase = true)
            }?.let { picked.add(it.packageName) }
        }
        if (picked.size < 5) {
            apps.forEach {
                if (picked.size < 5) picked.add(it.packageName)
            }
        }
        return picked.toList()
    }

    private fun buildCategories(apps: List<AppItem>, prefs: LauncherPrefs): Map<AppCategory, List<AppItem>> {
        val result = LinkedHashMap<AppCategory, List<AppItem>>()
        val appByPkg = apps.associateBy { it.packageName }

        val suggestions = prefs.recentLaunches.entries
            .sortedByDescending { it.value }
            .mapNotNull { appByPkg[it.key] }
            .take(4)
            .ifEmpty { apps.take(4) }
        if (suggestions.isNotEmpty()) {
            result[AppCategory.SUGGESTIONS] = suggestions
        }

        val recents = apps.sortedByDescending { it.firstInstallTime }.take(4)
        if (recents.isNotEmpty()) {
            result[AppCategory.RECENT] = recents
        }

        val categoryOrder = listOf(
            AppCategory.PRODUCTIVITY,
            AppCategory.SOCIAL,
            AppCategory.CREATIVITY,
            AppCategory.ENTERTAINMENT,
            AppCategory.UTILITIES,
            AppCategory.GAMES,
            AppCategory.OTHER,
        )
        for (cat in categoryOrder) {
            val matched = apps.filter { it.category == cat }
            if (matched.isNotEmpty()) {
                result[cat] = matched
            }
        }
        return result
    }

    private fun buildSystemShortcuts(): List<SystemShortcut> {
        val ctx = getApplication<Application>()
        return listOf(
            SystemShortcut(
                id = "wifi",
                title = ctx.getString(R.string.cc_wifi),
                subtitle = ctx.getString(R.string.cc_system_settings),
                action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    Settings.Panel.ACTION_INTERNET_CONNECTIVITY
                } else {
                    Settings.ACTION_WIFI_SETTINGS
                },
                fallbackAction = Settings.ACTION_WIFI_SETTINGS,
            ),
            SystemShortcut(
                id = "bluetooth",
                title = ctx.getString(R.string.cc_bluetooth),
                subtitle = ctx.getString(R.string.cc_system_settings),
                action = Settings.ACTION_BLUETOOTH_SETTINGS,
                fallbackAction = Settings.ACTION_SETTINGS,
            ),
            SystemShortcut(
                id = "display",
                title = ctx.getString(R.string.cc_display_settings),
                subtitle = ctx.getString(R.string.cc_brightness),
                action = Settings.ACTION_DISPLAY_SETTINGS,
                fallbackAction = Settings.ACTION_SETTINGS,
            ),
            SystemShortcut(
                id = "sound",
                title = ctx.getString(R.string.cc_sound_settings),
                subtitle = ctx.getString(R.string.cc_volume),
                action = Settings.ACTION_SOUND_SETTINGS,
                fallbackAction = Settings.ACTION_SETTINGS,
            ),
            SystemShortcut(
                id = "battery",
                title = ctx.getString(R.string.cc_battery_settings),
                subtitle = ctx.getString(R.string.widget_battery),
                action = Settings.ACTION_BATTERY_SAVER_SETTINGS,
                fallbackAction = Settings.ACTION_SETTINGS,
            ),
            SystemShortcut(
                id = "storage",
                title = ctx.getString(R.string.cc_storage_settings),
                subtitle = ctx.getString(R.string.widget_storage),
                action = Settings.ACTION_INTERNAL_STORAGE_SETTINGS,
                fallbackAction = Settings.ACTION_SETTINGS,
            ),
        )
    }

    // --- Actions ---

    fun launchApp(app: AppItem) {
        _activeOverlay.value = ActiveOverlay.None
        _spotlightQuery.value = ""
        viewModelScope.launch {
            prefsRepo.recordAppLaunch(app.packageName)
        }
        appsRepo.launchApp(app)
    }

    fun openAppInfo(packageName: String) {
        _activeOverlay.value = ActiveOverlay.None
        appsRepo.openAppInfo(packageName)
    }

    fun requestUninstall(packageName: String) {
        _activeOverlay.value = ActiveOverlay.None
        appsRepo.requestUninstall(packageName)
    }

    fun openSystemShortcut(shortcut: SystemShortcut) {
        appsRepo.openSystemAction(shortcut.action, shortcut.fallbackAction)
    }

    fun openWifiPanel() {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        appsRepo.openSystemAction(action, Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() = appsRepo.openSystemAction(Settings.ACTION_BLUETOOTH_SETTINGS, Settings.ACTION_SETTINGS)
    fun openAirplaneSettings() = appsRepo.openSystemAction(Settings.ACTION_AIRPLANE_MODE_SETTINGS, Settings.ACTION_SETTINGS)
    fun openMobileDataSettings() = appsRepo.openSystemAction(Settings.ACTION_DATA_ROAMING_SETTINGS, Settings.ACTION_WIRELESS_SETTINGS)
    fun openSystemSettings() = appsRepo.openSystemAction(Settings.ACTION_SETTINGS)
    fun openDefaultHomeSettings() = appsRepo.openDefaultHomeSettings()

    fun openWebSearch(query: String) {
        if (query.isBlank()) return
        _activeOverlay.value = ActiveOverlay.None
        _spotlightQuery.value = ""
        appsRepo.openWebSearch(query.trim())
    }

    fun setEditMode(enabled: Boolean) {
        _isEditMode.value = enabled
        if (enabled) _activeOverlay.value = ActiveOverlay.None
    }

    fun showOverlay(overlay: ActiveOverlay) {
        if (overlay == ActiveOverlay.ControlCenter) {
            refreshTelemetryNow()
        }
        if (overlay != ActiveOverlay.AppLibrary) {
            _expandedLibraryCategory.value = null
        }
        _activeOverlay.value = overlay
    }

    fun dismissOverlay() {
        if (_activeOverlay.value == ActiveOverlay.Spotlight) {
            _spotlightQuery.value = ""
        }
        if (_activeOverlay.value == ActiveOverlay.AppLibrary) {
            _expandedLibraryCategory.value = null
            _libraryQuery.value = ""
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    fun updateSpotlightQuery(query: String) {
        _spotlightQuery.value = query
    }

    fun updateLibraryQuery(query: String) {
        _libraryQuery.value = query
    }

    fun toggleLibraryViewMode() {
        _libraryListView.value = !_libraryListView.value
    }

    fun expandLibraryCategory(category: AppCategory?) {
        _expandedLibraryCategory.value = category
    }

    // --- Customization & Persistence ---

    fun selectWallpaper(option: WallpaperOption) {
        viewModelScope.launch { prefsRepo.setWallpaper(option) }
    }

    fun importCustomWallpaper(uri: Uri) {
        viewModelScope.launch { prefsRepo.importCustomWallpaper(uri) }
    }

    fun setGlassMode(mode: GlassMode) {
        viewModelScope.launch { prefsRepo.setGlassMode(mode) }
    }

    fun setIconSize(size: IconSizeOption) {
        viewModelScope.launch { prefsRepo.setIconSize(size) }
    }

    fun setShowLabels(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLabels(show) }
    }

    fun setUseAnalogClock(analog: Boolean) {
        viewModelScope.launch { prefsRepo.setUseAnalogClock(analog) }
    }

    fun updateQuickNote(note: String) {
        viewModelScope.launch { prefsRepo.setQuickNote(note) }
    }

    fun setMediaVolume(value: Int) {
        telemetryProvider.setMediaVolume(value)
        _telemetry.value = _telemetry.value.copy(mediaVolume = value)
    }

    fun setWindowBrightness(value: Float) {
        val clamped = value.coerceIn(0.08f, 1f)
        _windowBrightness.value = clamped
        _brightnessEvents.value = clamped
    }

    fun togglePinToDock(packageName: String) {
        viewModelScope.launch {
            val current = uiState.value.prefs.pinnedDockPackages.toMutableList()
            if (packageName in current) {
                current.remove(packageName)
            } else {
                if (current.size >= 6) current.removeAt(current.lastIndex)
                current.add(packageName)
            }
            prefsRepo.setPinnedDock(current)
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    fun hideFromHome(packageName: String) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            prefsRepo.setHiddenPackages(prefs.hiddenPackages + packageName)
            // Also remove from any folder
            val updatedFolders = prefs.folders.mapNotNull { folder ->
                val remaining = folder.packages - packageName
                if (remaining.isEmpty()) null else folder.copy(packages = remaining)
            }
            if (updatedFolders != prefs.folders) {
                prefsRepo.setFolders(updatedFolders)
            }
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    fun showOnHome(packageName: String) {
        viewModelScope.launch {
            val current = uiState.value.prefs.hiddenPackages
            prefsRepo.setHiddenPackages(current - packageName)
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    fun restoreAllHiddenApps() {
        viewModelScope.launch {
            prefsRepo.setHiddenPackages(emptySet())
        }
    }

    fun moveHomeEntry(entryKey: String, delta: Int) {
        viewModelScope.launch {
            val currentKeys = uiState.value.homeEntries.map { it.entryKey }.toMutableList()
            val idx = currentKeys.indexOf(entryKey)
            if (idx < 0) return@launch
            val target = (idx + delta).coerceIn(0, currentKeys.lastIndex)
            if (target == idx) return@launch
            val item = currentKeys.removeAt(idx)
            currentKeys.add(target, item)
            prefsRepo.setCustomOrder(currentKeys)
        }
    }

    // --- Folders ---

    fun createFolder(title: String, seedApp: AppItem?) {
        val cleanTitle = title.trim().ifBlank { getApplication<Application>().getString(R.string.folder_default_name) }
        val pkgList = seedApp?.let { listOf(it.packageName) } ?: emptyList()
        if (pkgList.isEmpty()) {
            _activeOverlay.value = ActiveOverlay.None
            return
        }
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            // Remove seed from other folders or hidden
            val stripped = prefs.folders.mapNotNull { f ->
                val rem = f.packages.filter { it !in pkgList }
                if (rem.isEmpty()) null else f.copy(packages = rem)
            }
            val newFolder = AppFolder(
                id = UUID.randomUUID().toString(),
                title = cleanTitle,
                packages = pkgList,
            )
            prefsRepo.setFolders(stripped + newFolder)
            prefsRepo.setHiddenPackages(prefs.hiddenPackages - pkgList.toSet())
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    fun addAppToFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            val updated = prefs.folders.map { folder ->
                val without = folder.packages - packageName
                if (folder.id == folderId) folder.copy(packages = without + packageName)
                else folder.copy(packages = without)
            }.filter { it.packages.isNotEmpty() }
            prefsRepo.setFolders(updated)
            prefsRepo.setHiddenPackages(prefs.hiddenPackages - packageName)
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            val updated = prefs.folders.mapNotNull { folder ->
                if (folder.id == folderId) {
                    val remaining = folder.packages - packageName
                    if (remaining.isEmpty()) null else folder.copy(packages = remaining)
                } else folder
            }
            prefsRepo.setFolders(updated)
            val stillOpen = updated.any { it.id == folderId }
            if (!stillOpen) {
                _activeOverlay.value = ActiveOverlay.None
            } else {
                _activeOverlay.value = ActiveOverlay.OpenFolder(folderId)
            }
        }
    }

    fun renameFolder(folderId: String, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val updated = uiState.value.prefs.folders.map {
                if (it.id == folderId) it.copy(title = clean) else it
            }
            prefsRepo.setFolders(updated)
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val updated = uiState.value.prefs.folders.filterNot { it.id == folderId }
            prefsRepo.setFolders(updated)
        }
        _activeOverlay.value = ActiveOverlay.None
    }

    private data class OverlaySnapshot(
        val edit: Boolean,
        val overlay: ActiveOverlay,
        val spotQ: String,
        val libQ: String,
        val libList: Boolean,
    )
}
