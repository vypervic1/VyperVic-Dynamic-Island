package com.example.util

import android.content.ComponentName
import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.example.core.IslandAccessibilityService
import com.example.core.IslandNotificationListenerService

/** Central utility functions for querying system permissions and accessibility bindings. */
object PermissionUtils {

    /** Checks if the accessibility service is active. */
    fun isAccessibilityEnabled(context: Context): Boolean {
        if (IslandAccessibilityService.instance != null) return true
        val service = "${context.packageName}/${IslandAccessibilityService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(service)
    }

    /** Checks if the notification listener service is enabled by the user in system settings. */
    fun isNotificationListenerEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
        val componentName = ComponentName(context, IslandNotificationListenerService::class.java).flattenToString()
        return flat.contains(componentName)
    }

    /** Checks if battery optimization is disabled. */
    fun isBatteryOptDisabled(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = context.getSystemService(PowerManager::class.java)
            pm?.isIgnoringBatteryOptimizations(context.packageName) == true
        } else {
            true
        }
    }

    /** Checks if overlay drawing permission is granted. */
    fun isOverlayPermissionGranted(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }
}
