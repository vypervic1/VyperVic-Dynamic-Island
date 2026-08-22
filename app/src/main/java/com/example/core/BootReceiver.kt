package com.example.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.util.IslandLogger

/** Handles device startup completion to reset state and ensure system integration readiness. */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        try {
            if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_LOCKED_BOOT_COMPLETED) {
                IslandLogger.d("BootReceiver", "Device boot completed, VyperVic services bound by system")
                IslandStateManager.instance.resetAll()
            }
        } catch (e: Exception) {
            IslandLogger.e("BootReceiver", "Error during boot handling", e)
        }
    }
}
