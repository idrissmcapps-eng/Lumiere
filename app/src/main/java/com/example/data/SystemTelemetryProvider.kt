package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.example.model.SystemTelemetry
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class SystemTelemetryProvider(private val context: Context) {

    fun snapshot(): SystemTelemetry {
        val (batteryPercent, isCharging) = readBattery()
        val (isWifi, isOnline) = readConnectivity()
        val (ramUsed, ramTotal) = readMemory()
        val (storageFree, storageTotal) = readStorage()
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val volume = audio?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
        val maxVolume = audio?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15

        return SystemTelemetry(
            batteryPercent = batteryPercent,
            isCharging = isCharging,
            isWifiConnected = isWifi,
            isOnline = isOnline,
            ramUsedBytes = ramUsed,
            ramTotalBytes = ramTotal,
            storageFreeBytes = storageFree,
            storageTotalBytes = storageTotal,
            mediaVolume = volume,
            mediaMaxVolume = maxVolume,
            currentTimeMillis = System.currentTimeMillis(),
        )
    }

    fun setMediaVolume(value: Int) {
        try {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, value.coerceIn(0, max), 0)
        } catch (_: Exception) {
        }
    }

    private fun readBattery(): Pair<Int, Boolean> {
        return try {
            val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            pct to charging
        } catch (_: Exception) {
            100 to false
        }
    }

    private fun readConnectivity(): Pair<Boolean, Boolean> {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false to false
            val active = cm.activeNetwork ?: return false to false
            val caps = cm.getNetworkCapabilities(active) ?: return false to false
            val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
            val isOnline = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            isWifi to isOnline
        } catch (_: Exception) {
            false to false
        }
    }

    private fun readMemory(): Pair<Long, Long> {
        return try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return 0L to 0L
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            val total = info.totalMem
            val used = (total - info.availMem).coerceAtLeast(0L)
            used to total
        } catch (_: Exception) {
            0L to 0L
        }
    }

    private fun readStorage(): Pair<Long, Long> {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val free = stat.availableBlocksLong * stat.blockSizeLong
            val total = stat.blockCountLong * stat.blockSizeLong
            free to total
        } catch (_: Exception) {
            0L to 0L
        }
    }

    companion object {
        fun formatBytesFr(bytes: Long): String {
            if (bytes <= 0L) return "0 Go"
            val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
            val formatter = DecimalFormat("0.0", DecimalFormatSymbols(Locale.FRANCE))
            return if (gb >= 1.0) {
                "${formatter.format(gb)} Go"
            } else {
                val mb = bytes.toDouble() / (1024.0 * 1024.0)
                "${mb.toInt()} Mo"
            }
        }
    }
}
