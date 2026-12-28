package com.example.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppFolder
import com.example.model.GlassMode
import com.example.model.IconSizeOption
import com.example.model.LauncherPrefs
import com.example.model.WallpaperOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lumiere_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val WALLPAPER = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val GLASS_MODE = stringPreferencesKey("glass_mode")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val USE_ANALOG_CLOCK = booleanPreferencesKey("use_analog_clock")
        val PINNED_DOCK = stringPreferencesKey("pinned_dock_json")
        val HIDDEN_PACKAGES = stringPreferencesKey("hidden_packages_json")
        val CUSTOM_ORDER = stringPreferencesKey("custom_order_json")
        val RECENT_LAUNCHES = stringPreferencesKey("recent_launches_json")
        val FOLDERS = stringPreferencesKey("folders_json")
        val QUICK_NOTE = stringPreferencesKey("quick_note")
        val HAS_SEEDED_DOCK = booleanPreferencesKey("has_seeded_dock")
    }

    val prefsFlow: Flow<LauncherPrefs> = context.launcherDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { p ->
            LauncherPrefs(
                wallpaper = WallpaperOption.fromId(p[Keys.WALLPAPER] ?: WallpaperOption.AURORA.id),
                customWallpaperPath = p[Keys.CUSTOM_WALLPAPER_PATH],
                glassMode = GlassMode.fromId(p[Keys.GLASS_MODE] ?: GlassMode.AUTO.id),
                iconSize = IconSizeOption.fromId(p[Keys.ICON_SIZE] ?: IconSizeOption.STANDARD.id),
                showLabels = p[Keys.SHOW_LABELS] ?: true,
                useAnalogClock = p[Keys.USE_ANALOG_CLOCK] ?: false,
                pinnedDockPackages = decodeStringList(p[Keys.PINNED_DOCK]),
                hiddenPackages = decodeStringList(p[Keys.HIDDEN_PACKAGES]).toSet(),
                customOrder = decodeStringList(p[Keys.CUSTOM_ORDER]),
                recentLaunches = decodeLongMap(p[Keys.RECENT_LAUNCHES]),
                folders = decodeFolders(p[Keys.FOLDERS]),
                quickNote = p[Keys.QUICK_NOTE] ?: "",
                hasSeededDock = p[Keys.HAS_SEEDED_DOCK] ?: false,
            )
        }

    suspend fun setWallpaper(option: WallpaperOption) {
        context.launcherDataStore.edit { it[Keys.WALLPAPER] = option.id }
    }

    suspend fun importCustomWallpaper(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val destFile = File(context.filesDir, "custom_wallpaper.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext false

            context.launcherDataStore.edit {
                it[Keys.CUSTOM_WALLPAPER_PATH] = destFile.absolutePath
                it[Keys.WALLPAPER] = WallpaperOption.CUSTOM.id
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun setGlassMode(mode: GlassMode) {
        context.launcherDataStore.edit { it[Keys.GLASS_MODE] = mode.id }
    }

    suspend fun setIconSize(size: IconSizeOption) {
        context.launcherDataStore.edit { it[Keys.ICON_SIZE] = size.id }
    }

    suspend fun setShowLabels(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_LABELS] = show }
    }

    suspend fun setUseAnalogClock(analog: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_ANALOG_CLOCK] = analog }
    }

    suspend fun setQuickNote(note: String) {
        context.launcherDataStore.edit { it[Keys.QUICK_NOTE] = note }
    }

    suspend fun seedDockIfNeeded(packages: List<String>) {
        context.launcherDataStore.edit { p ->
            if (p[Keys.HAS_SEEDED_DOCK] != true && packages.isNotEmpty()) {
                p[Keys.PINNED_DOCK] = encodeStringList(packages.take(5))
                p[Keys.HAS_SEEDED_DOCK] = true
            }
        }
    }

    suspend fun setPinnedDock(packages: List<String>) {
        context.launcherDataStore.edit { p ->
            p[Keys.PINNED_DOCK] = encodeStringList(packages.distinct().take(6))
            p[Keys.HAS_SEEDED_DOCK] = true
        }
    }

    suspend fun setHiddenPackages(hidden: Set<String>) {
        context.launcherDataStore.edit { p ->
            p[Keys.HIDDEN_PACKAGES] = encodeStringList(hidden.toList())
        }
    }

    suspend fun setCustomOrder(order: List<String>) {
        context.launcherDataStore.edit { p ->
            p[Keys.CUSTOM_ORDER] = encodeStringList(order.distinct())
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        context.launcherDataStore.edit { p ->
            val current = decodeLongMap(p[Keys.RECENT_LAUNCHES]).toMutableMap()
            current[packageName] = System.currentTimeMillis()
            val trimmed = current.entries
                .sortedByDescending { it.value }
                .take(24)
                .associate { it.key to it.value }
            p[Keys.RECENT_LAUNCHES] = encodeLongMap(trimmed)
        }
    }

    suspend fun setFolders(folders: List<AppFolder>) {
        context.launcherDataStore.edit { p ->
            p[Keys.FOLDERS] = encodeFolders(folders)
        }
    }

    private fun encodeStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun decodeStringList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val value = arr.optString(i)
                    if (value.isNotBlank()) add(value)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeLongMap(map: Map<String, Long>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeLongMap(raw: String?): Map<String, Long> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, obj.optLong(k, 0L))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun encodeFolders(folders: List<AppFolder>): String {
        val arr = JSONArray()
        folders.forEach { folder ->
            val obj = JSONObject()
            obj.put("id", folder.id)
            obj.put("title", folder.title)
            val pkgs = JSONArray()
            folder.packages.forEach { pkgs.put(it) }
            obj.put("packages", pkgs)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeFolders(raw: String?): List<AppFolder> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    val title = obj.optString("title")
                    val pkgsArr = obj.optJSONArray("packages") ?: JSONArray()
                    val pkgs = buildList(pkgsArr.length()) {
                        for (j in 0 until pkgsArr.length()) {
                            val pkg = pkgsArr.optString(j)
                            if (pkg.isNotBlank()) add(pkg)
                        }
                    }
                    if (id.isNotBlank() && pkgs.isNotEmpty()) {
                        add(AppFolder(id = id, title = title.ifBlank { "Dossier" }, packages = pkgs))
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
