package com.atlify.runtime

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.IBinder
import android.os.PowerManager
import android.provider.Settings

/**
 * Helpers for reliable background operation on both MediaTek DuraSpeed (MuditaOS / Kompakt)
 * and standard Android battery optimization frameworks.
 */
object BackgroundRuntime {
    private val duraSpeedComponents = listOf(
        ComponentName("com.mediatek.duraspeed", "com.mediatek.duraspeed.MainActivity"),
        ComponentName("com.mediatek.duraspeed", "com.mediatek.duraspeed.view.RunningBoosterMainActivity"),
    )

    /** Returns an Intent targeting MediaTek DuraSpeed settings if installed on this device. */
    fun duraSpeedSettingsIntent(context: Context): Intent? {
        val pm = context.packageManager
        for (component in duraSpeedComponents) {
            val intent = Intent().setComponent(component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (pm.resolveActivity(intent, 0) != null) return intent
        }
        return null
    }

    /** True when MediaTek DuraSpeed is present on this device (e.g. Mudita Kompakt). */
    fun hasDuraSpeed(context: Context): Boolean = duraSpeedSettingsIntent(context) != null

    /** True when this app is exempted from standard Android Doze / battery optimizations. */
    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /** Returns an Intent to open standard Android battery optimization settings for this app. */
    fun batterySettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
}

/**
 * Base class for silent `IMPORTANCE_LOW` foreground services that keep Iroh sync or BLE phone
 * keys alive under MuditaOS MediaTek DuraSpeed without cluttering the status bar.
 */
abstract class SilentKeepAliveService : Service() {
    abstract val channelId: String
    abstract val channelName: String
    abstract val notificationId: Int
    abstract val notificationTitle: String
    abstract val smallIconRes: Int

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureSilentChannel()
        val notification = Notification.Builder(this, channelId)
            .setContentTitle(notificationTitle)
            .setSmallIcon(smallIconRes)
            .setOngoing(true)
            .build()
        startForeground(notificationId, notification)
        return START_STICKY
    }

    private fun ensureSilentChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(channelId) == null) {
            val ch = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_LOW).apply {
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                setSound(null, null)
            }
            nm.createNotificationChannel(ch)
        }
    }
}
