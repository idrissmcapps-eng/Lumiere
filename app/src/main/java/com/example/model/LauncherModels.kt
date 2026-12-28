package com.example.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class AppCategory(@StringRes val titleRes: Int) {
    SUGGESTIONS(R.string.cat_suggestions),
    RECENT(R.string.cat_recent),
    PRODUCTIVITY(R.string.cat_productivity),
    SOCIAL(R.string.cat_social),
    ENTERTAINMENT(R.string.cat_entertainment),
    CREATIVITY(R.string.cat_creativity),
    UTILITIES(R.string.cat_utilities),
    GAMES(R.string.cat_games),
    OTHER(R.string.cat_other),
}

@Immutable
data class AppItem(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val icon: ImageBitmap?,
    val firstInstallTime: Long,
    val isSystemApp: Boolean,
) {
    val id: String get() = packageName
}

@Immutable
data class AppFolder(
    val id: String,
    val title: String,
    val packages: List<String>,
)

sealed interface HomeGridEntry {
    val entryKey: String

    data class App(val item: AppItem) : HomeGridEntry {
        override val entryKey: String = "app:${item.packageName}"
    }

    data class Folder(
        val folder: AppFolder,
        val resolvedApps: List<AppItem>,
    ) : HomeGridEntry {
        override val entryKey: String = "folder:${folder.id}"
    }
}

enum class WallpaperOption(val id: String, @StringRes val labelRes: Int, val drawableRes: Int?) {
    AURORA("aurora", R.string.cc_wallpaper_aurora, R.drawable.img_wallpaper_aurora),
    DUNE("dune", R.string.cc_wallpaper_dune, R.drawable.img_wallpaper_dune),
    ABYSS("abyss", R.string.cc_wallpaper_abyss, R.drawable.img_wallpaper_abyss),
    CUSTOM("custom", R.string.cc_wallpaper_gallery, null);

    companion object {
        fun fromId(id: String): WallpaperOption =
            entries.firstOrNull { it.id == id } ?: AURORA
    }
}

enum class GlassMode(val id: String, @StringRes val labelRes: Int) {
    AUTO("auto", R.string.cc_glass_auto),
    LIGHT("light", R.string.cc_glass_light),
    DARK("dark", R.string.cc_glass_dark);

    companion object {
        fun fromId(id: String): GlassMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class IconSizeOption(val id: String, @StringRes val labelRes: Int, val sizeFactor: Float) {
    COMPACT("compact", R.string.cc_size_compact, 0.88f),
    STANDARD("standard", R.string.cc_size_standard, 1.0f),
    LARGE("large", R.string.cc_size_large, 1.12f);

    companion object {
        fun fromId(id: String): IconSizeOption =
            entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

@Immutable
data class LauncherPrefs(
    val wallpaper: WallpaperOption = WallpaperOption.AURORA,
    val customWallpaperPath: String? = null,
    val glassMode: GlassMode = GlassMode.AUTO,
    val iconSize: IconSizeOption = IconSizeOption.STANDARD,
    val showLabels: Boolean = true,
    val useAnalogClock: Boolean = false,
    val pinnedDockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val customOrder: List<String> = emptyList(),
    val recentLaunches: Map<String, Long> = emptyMap(),
    val folders: List<AppFolder> = emptyList(),
    val quickNote: String = "",
    val hasSeededDock: Boolean = false,
)

@Immutable
data class SystemTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiConnected: Boolean = false,
    val isOnline: Boolean = false,
    val ramUsedBytes: Long = 0L,
    val ramTotalBytes: Long = 0L,
    val storageFreeBytes: Long = 0L,
    val storageTotalBytes: Long = 0L,
    val mediaVolume: Int = 0,
    val mediaMaxVolume: Int = 15,
    val currentTimeMillis: Long = System.currentTimeMillis(),
) {
    val ramFraction: Float
        get() = if (ramTotalBytes > 0L) (ramUsedBytes.toFloat() / ramTotalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val storageUsedFraction: Float
        get() = if (storageTotalBytes > 0L) ((storageTotalBytes - storageFreeBytes).toFloat() / storageTotalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}

@Immutable
data class SystemShortcut(
    val id: String,
    val title: String,
    val subtitle: String,
    val action: String,
    val fallbackAction: String? = null,
)
