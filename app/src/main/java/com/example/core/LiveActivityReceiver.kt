package com.example.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.model.IslandState
import com.example.model.LiveActivityType
import com.example.util.IslandLogger

/** Receives external and mock broadcasts to display ongoing Live Activities on the island. */
class LiveActivityReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        try {
            val typeString = intent.getStringExtra("type") ?: "NAVIGATION"
            val type = try {
                LiveActivityType.valueOf(typeString.uppercase())
            } catch (_: Exception) {
                LiveActivityType.NAVIGATION
            }

            val extras = intent.extras
            val dataMap = mutableMapOf<String, String>()
            if (extras != null) {
                for (key in extras.keySet()) {
                    extras.getString(key)?.let { dataMap[key] = it }
                }
            }

            IslandStateManager.instance.setLiveActivity(
                IslandState.LiveActivity(type = type, data = dataMap)
            )
        } catch (e: Exception) {
            IslandLogger.e("LiveActivityReceiver", "Error processing live activity broadcast", e)
        }
    }
}
