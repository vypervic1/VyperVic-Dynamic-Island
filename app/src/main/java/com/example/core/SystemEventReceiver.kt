package com.example.core

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import com.example.model.IslandState
import com.example.util.IslandLogger

/** Dynamic broadcast receiver capturing system power, audio, and Bluetooth events. */
class SystemEventReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        try {
            val stateManager = IslandStateManager.instance

            when (intent.action) {
                Intent.ACTION_POWER_CONNECTED -> {
                    val batteryIntent = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                    val percent = if (level >= 0 && scale > 0) (level * 100) / scale else 85
                    stateManager.pushAlert(IslandState.Alert.BatteryCharging(percent))
                }
                Intent.ACTION_BATTERY_CHANGED -> {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
                    val percent = if (level >= 0 && scale > 0) (level * 100) / scale else 100
                    if (plugged == 0 && percent <= 15) {
                        stateManager.pushAlert(IslandState.Alert.BatteryLow(percent))
                    }
                }
                AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                    val mode = intent.getIntExtra(AudioManager.EXTRA_RINGER_MODE, -1)
                    when (mode) {
                        AudioManager.RINGER_MODE_SILENT -> stateManager.pushAlert(IslandState.Alert.SilentModeOn)
                        AudioManager.RINGER_MODE_VIBRATE -> stateManager.pushAlert(IslandState.Alert.VibrateModeOn)
                        AudioManager.RINGER_MODE_NORMAL -> stateManager.pushAlert(IslandState.Alert.SilentModeOff)
                    }
                }
                BluetoothDevice.ACTION_ACL_CONNECTED -> {
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val deviceName = try {
                        device?.name ?: "Bluetooth Device"
                    } catch (_: SecurityException) {
                        "Bluetooth Device"
                    }
                    stateManager.pushAlert(IslandState.Alert.BluetoothConnected(deviceName))
                }
                BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                    val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                    val deviceName = try {
                        device?.name ?: "Bluetooth Device"
                    } catch (_: SecurityException) {
                        "Bluetooth Device"
                    }
                    stateManager.pushAlert(IslandState.Alert.BluetoothDisconnected(deviceName))
                }
            }
        } catch (e: Exception) {
            IslandLogger.e("SystemEventReceiver", "Error processing system broadcast", e)
        }
    }
}
