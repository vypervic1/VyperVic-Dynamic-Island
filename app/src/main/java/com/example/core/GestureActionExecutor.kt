package com.example.core

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.Build
import com.example.model.GestureAction
import com.example.util.IslandLogger

/** Executes system and hardware actions mapped to island interaction gestures. */
class GestureActionExecutor(private val context: Context) {

    private var isFlashlightOn = false

    /** Dispatches and executes the requested [GestureAction] with defensive error isolation. */
    fun execute(action: GestureAction) {
        try {
            when (action) {
                GestureAction.NONE -> {}
                GestureAction.TOGGLE_FLASHLIGHT -> toggleFlashlight()
                GestureAction.LOCK_SCREEN -> performAccessibilityAction(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
                GestureAction.SCREENSHOT -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        performAccessibilityAction(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT)
                    }
                }
                GestureAction.OPEN_CONTROL_CENTER -> performAccessibilityAction(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
                GestureAction.EXPAND_NOTIFICATIONS -> performAccessibilityAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
                GestureAction.CLEAR_NOTIFICATIONS -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        performAccessibilityAction(AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
                    }
                }
                GestureAction.TOGGLE_WIFI -> toggleWifi()
                GestureAction.TOGGLE_BLUETOOTH -> toggleBluetoothSettings()
                GestureAction.TOGGLE_SILENT -> toggleSilentMode()
                GestureAction.OPEN_CALCULATOR -> openCalculator()
            }
        } catch (e: Exception) {
            IslandLogger.e("GestureExecutor", "Failed to execute $action", e)
        }
    }

    private fun performAccessibilityAction(actionId: Int) {
        IslandAccessibilityService.instance?.performGlobalAction(actionId)
    }

    private fun toggleFlashlight() {
        try {
            val cameraManager = context.getSystemService(CameraManager::class.java) ?: return
            val cameraIdList = cameraManager.cameraIdList
            if (cameraIdList.isNotEmpty()) {
                val targetCameraId = cameraIdList[0]
                val newState = !isFlashlightOn
                cameraManager.setTorchMode(targetCameraId, newState)
                isFlashlightOn = newState
            }
        } catch (e: Exception) {
            IslandLogger.e("GestureExecutor", "Flashlight toggle failed", e)
        }
    }

    private fun toggleSilentMode() {
        try {
            val audioManager = context.getSystemService(AudioManager::class.java) ?: return
            val currentMode = audioManager.ringerMode
            val targetMode = if (currentMode == AudioManager.RINGER_MODE_NORMAL) {
                AudioManager.RINGER_MODE_VIBRATE
            } else {
                AudioManager.RINGER_MODE_NORMAL
            }
            audioManager.ringerMode = targetMode
        } catch (e: Exception) {
            IslandLogger.e("GestureExecutor", "Silent toggle failed", e)
        }
    }

    private fun toggleWifi() {
        try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            @Suppress("DEPRECATION")
            if (wifiManager != null) {
                wifiManager.isWifiEnabled = !wifiManager.isWifiEnabled
            }
        } catch (_: Exception) {
            // Deprecated on Android 10+; fall back to panel intent
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val panelIntent = Intent(android.provider.Settings.Panel.ACTION_WIFI).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(panelIntent)
                }
            } catch (_: Exception) {}
        }
    }

    private fun toggleBluetoothSettings() {
        try {
            val intent = Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    private fun openCalculator() {
        try {
            val intent = context.packageManager.getLaunchIntentForPackage("com.google.android.calculator")
                ?: context.packageManager.getLaunchIntentForPackage("com.android.calculator2")
                ?: Intent(Intent.ACTION_VIEW, Uri.parse("calculator://"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            IslandLogger.e("GestureExecutor", "Calculator app not found")
        }
    }
}
