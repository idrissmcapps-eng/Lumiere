package com.example.data

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.AppCategory
import com.example.model.AppItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale

class InstalledAppsRepository(private val context: Context) {

    private val iconCache = LruCache<String, ImageBitmap>(180)
    private val frenchCollator: Collator = Collator.getInstance(Locale.FRENCH).apply {
        strength = Collator.PRIMARY
    }

    suspend fun loadInstalledApps(): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val selfPackage = context.packageName
        val seen = HashSet<String>()
        val items = ArrayList<AppItem>(resolved.size)

        for (info in resolved) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName ?: continue
            if (pkg == selfPackage || !seen.add(pkg)) continue

            val appInfo = activityInfo.applicationInfo
            val label = info.loadLabel(pm)?.toString()?.trim().takeUnless { it.isNullOrBlank() } ?: pkg
            val firstInstall = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0L)).firstInstallTime
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0).firstInstallTime
                }
            } catch (_: Exception) {
                0L
            }

            val icon = iconCache.get(pkg) ?: run {
                val drawable = try {
                    info.loadIcon(pm)
                } catch (_: Exception) {
                    null
                }
                drawable?.toCrispImageBitmap(192)?.also { iconCache.put(pkg, it) }
            }

            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val category = classifyApp(appInfo, pkg, label)

            items.add(
                AppItem(
                    packageName = pkg,
                    activityName = activityInfo.name,
                    label = label,
                    category = category,
                    icon = icon,
                    firstInstallTime = firstInstall,
                    isSystemApp = isSystem,
                )
            )
        }

        items.sortWith { a, b -> frenchCollator.compare(a.label, b.label) }
        items
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                val pkg = intent?.data?.schemeSpecificPart
                if (pkg != null) {
                    iconCache.remove(pkg)
                }
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }

    fun launchApp(item: AppItem): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(item.packageName, item.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            val fallback = context.packageManager.getLaunchIntentForPackage(item.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(fallback)
                true
            } else {
                false
            }
        }
    }

    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun requestUninstall(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    fun openSystemAction(primaryAction: String, fallbackAction: String? = null) {
        try {
            val intent = Intent(primaryAction).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            if (fallbackAction != null) {
                try {
                    val fb = Intent(fallbackAction).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(fb)
                } catch (_: Exception) {
                }
            }
        }
    }

    fun openWebSearch(query: String) {
        try {
            val searchIntent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra("query", query)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(searchIntent)
        } catch (_: Exception) {
            try {
                val url = Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}")
                val browserIntent = Intent(Intent.ACTION_VIEW, url).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
            } catch (_: Exception) {
            }
        }
    }

    fun openDefaultHomeSettings() {
        openSystemAction(Settings.ACTION_HOME_SETTINGS, Settings.ACTION_SETTINGS)
    }

    private fun classifyApp(appInfo: ApplicationInfo, pkg: String, label: String): AppCategory {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO -> return AppCategory.ENTERTAINMENT
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.CREATIVITY
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY,
                ApplicationInfo.CATEGORY_NEWS -> return AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS -> return AppCategory.UTILITIES
            }
        }

        val hay = "${pkg.lowercase(Locale.ROOT)} ${label.lowercase(Locale.ROOT)}"
        return when {
            hay.anyOf("mail", "gmail", "calendar", "agenda", "note", "docs", "sheet", "slide", "drive", "keep", "office", "notion", "todo", "pdf", "files", "fichier", "browser", "chrome", "firefox", "edge") ->
                AppCategory.PRODUCTIVITY
            hay.anyOf("chat", "messag", "phone", "téléphone", "dialer", "contact", "whatsapp", "telegram", "signal", "slack", "discord", "social", "meet", "zoom", "insta", "faceb") ->
                AppCategory.SOCIAL
            hay.anyOf("camera", "appareil", "photo", "gallery", "galerie", "snapseed", "lightroom", "draw", "sketch", "design", "edit", "studio", "canvas") ->
                AppCategory.CREATIVITY
            hay.anyOf("music", "musique", "spotify", "youtube", "video", "vidéo", "tv", "netflix", "podcast", "play", "media", "radio", "vlc", "prime") ->
                AppCategory.ENTERTAINMENT
            hay.anyOf("game", "jeu", "chess", "puzzle", "arcade", "minecraft", "roblox", "clash") ->
                AppCategory.GAMES
            hay.anyOf("clock", "horloge", "alarm", "calc", "map", "carte", "weather", "météo", "setting", "paramètre", "réglage", "recorder", "dictaphone", "compass", "translator", "traduction", "store", "vending", "wallet", "security") ->
                AppCategory.UTILITIES
            else -> AppCategory.OTHER
        }
    }

    private fun String.anyOf(vararg keywords: String): Boolean =
        keywords.any { this.contains(it) }

    private fun Drawable.toCrispImageBitmap(sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bitmap.asImageBitmap()
    }
}
