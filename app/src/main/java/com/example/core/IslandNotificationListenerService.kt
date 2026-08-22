package com.example.core

import android.app.Notification
import android.app.RemoteInput
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Icon
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.data.IslandSettingsRepository
import com.example.model.IslandState
import com.example.model.LiveActivityType
import com.example.util.IslandLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Background notification listener providing real-time notification interception, navigation tracking, and inline reply support. */
class IslandNotificationListenerService : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var repository: IslandSettingsRepository

    override fun onCreate() {
        super.onCreate()
        repository = IslandSettingsRepository(applicationContext)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        IslandLogger.d("NotifListener", "Notification listener connected; refreshing media observer")
        try {
            IslandAccessibilityService.instance?.refreshMediaObserver()
        } catch (e: Exception) {
            IslandLogger.e("NotifListener", "Error triggering media refresh on connect", e)
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        IslandLogger.d("NotifListener", "Notification listener disconnected")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val notification = sbn.notification ?: return
        val extras = notification.extras ?: return

        scope.launch {
            try {
                val settings = repository.settingsFlow.first()
                if (!settings.enabled) return@launch

                val packageName = sbn.packageName ?: ""
                // Exclude self-notifications to prevent loop
                if (packageName == applicationContext.packageName) return@launch

                // 1. Navigation Detection (Google Maps, Waze, Apple Maps, Petal Maps, etc.)
                val isNavCategory = notification.category == Notification.CATEGORY_NAVIGATION
                val isNavPackage = packageName.contains("maps", ignoreCase = true) ||
                        packageName.contains("waze", ignoreCase = true) ||
                        packageName.contains("navigation", ignoreCase = true)

                val subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString() ?: ""
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
                    ?: extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString()
                    ?: extras.getCharSequence(Notification.EXTRA_TITLE_BIG)?.toString()
                    ?: ""
                val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
                    ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
                    ?: ""

                val hasNavIndicators = subText.contains("min", ignoreCase = true) ||
                        subText.contains("eta", ignoreCase = true) ||
                        text.contains("eta", ignoreCase = true) ||
                        text.contains("toward", ignoreCase = true)

                if (isNavCategory || (isNavPackage && hasNavIndicators)) {
                    val street = if (title.isNotBlank()) title else "Turn instruction"
                    val distance = if (text.isNotBlank()) text else "En route"
                    val eta = if (subText.isNotBlank()) subText else "Navigating"

                    val navData = mapOf(
                        "street" to street,
                        "distance" to distance,
                        "eta" to eta,
                        "key" to (sbn.key ?: "${sbn.id}")
                    )
                    IslandStateManager.instance.setLiveActivity(
                        IslandState.LiveActivity(
                            type = LiveActivityType.NAVIGATION,
                            data = navData,
                            expanded = false
                        )
                    )
                    return@launch
                }

                // 2. Ignore non-navigation ongoing background/system service notifications
                if ((notification.flags and Notification.FLAG_ONGOING_EVENT) != 0) return@launch
                if (notification.category == Notification.CATEGORY_SERVICE) return@launch

                if (title.isBlank() && text.isBlank()) return@launch

                val pm = packageManager
                val appName = try {
                    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                } catch (_: Exception) {
                    packageName.substringAfterLast('.')
                }

                // Extract full-color natural icon (never inverted or negative)
                val appIcon: Bitmap? = extractNaturalNotificationIcon(notification, packageName)

                // Extract inline RemoteInput reply action if available
                var remoteInput: RemoteInput? = null
                var replyPendingIntent = notification.contentIntent

                notification.actions?.forEach { action ->
                    action.remoteInputs?.firstOrNull()?.let { input ->
                        remoteInput = input
                        replyPendingIntent = action.actionIntent
                    }
                }

                val preview = IslandState.NotificationPreview(
                    appName = appName,
                    appIcon = appIcon,
                    senderName = if (title.isNotBlank()) title else appName,
                    message = text,
                    notificationKey = sbn.key ?: "${sbn.id}",
                    replyAction = remoteInput,
                    replyPendingIntent = replyPendingIntent,
                    packageName = packageName,
                    expanded = false
                )

                // Post notification adhering to queue and overwrite rules
                IslandStateManager.instance.postNotification(preview)
            } catch (e: Exception) {
                IslandLogger.e("NotifListener", "Failed parsing notification", e)
            }
        }
    }

    /**
     * Extracts full-color, natural notification or app icon without any negative color inversion.
     */
    private fun extractNaturalNotificationIcon(notification: Notification, packageName: String): Bitmap? {
        return try {
            // First attempt to load large icon (full color sender/app avatar)
            val largeIcon: Icon? = notification.getLargeIcon()
            val drawable = largeIcon?.loadDrawable(this)
                ?: packageManager.getApplicationIcon(packageName)

            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                drawable.bitmap
            } else {
                val width = drawable.intrinsicWidth.coerceIn(48, 128)
                val height = drawable.intrinsicHeight.coerceIn(48, 128)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bitmap
            }
        } catch (_: Exception) {
            try {
                val smallIcon: Icon? = notification.smallIcon
                val drawable = smallIcon?.loadDrawable(this) ?: return null
                if (drawable is BitmapDrawable) {
                    drawable.bitmap
                } else {
                    val bitmap = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bitmap)
                    drawable.setBounds(0, 0, canvas.width, canvas.height)
                    drawable.draw(canvas)
                    bitmap
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        try {
            val key = sbn.key ?: "${sbn.id}"
            val packageName = sbn.packageName ?: ""

            // If navigation notification was removed, clear live activity
            if (packageName.contains("maps", ignoreCase = true) || packageName.contains("waze", ignoreCase = true)) {
                IslandStateManager.instance.setLiveActivity(null)
            }

            // Dismiss notification from island if removed from device notification bar
            IslandStateManager.instance.dismissNotification(key)
        } catch (e: Exception) {
            IslandLogger.e("NotifListener", "Error on notification removed", e)
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
