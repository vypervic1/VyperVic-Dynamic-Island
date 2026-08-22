package com.example.core

import android.accessibilityservice.AccessibilityService
import android.bluetooth.BluetoothDevice
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.view.accessibility.AccessibilityEvent
import com.example.data.IslandSettingsRepository
import com.example.model.IslandSettings
import com.example.util.IslandLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Primary system-bound accessibility service engine controlling overlay lifecycle and sensor triggers. */
class IslandAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: IslandAccessibilityService? = null
            private set
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var settingsRepository: IslandSettingsRepository
    private val settingsState = MutableStateFlow(IslandSettings())

    private var windowManager: IslandWindowManager? = null
    private var mediaObserver: MediaObserver? = null
    private var callStateMonitor: CallStateMonitor? = null
    private val systemEventReceiver = SystemEventReceiver()

    override fun onCreate() {
        super.onCreate()
        instance = this
        settingsRepository = IslandSettingsRepository(applicationContext)

        // Observe persistent settings updates
        serviceScope.launch {
            settingsRepository.settingsFlow.collect { settings ->
                settingsState.value = settings
                if (settings.enabled) {
                    windowManager?.updateLayout(settings)
                } else {
                    windowManager?.detach()
                }
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        IslandLogger.d("AccessibilityService", "Island service connected to system")

        // Initialize Window Manager
        windowManager = IslandWindowManager(
            context = this,
            scope = serviceScope,
            stateFlow = IslandStateManager.instance.state,
            settingsFlow = settingsState.asStateFlow()
        )
        windowManager?.attach()

        // Initialize Media Observer
        mediaObserver = MediaObserver(this)
        mediaObserver?.start()

        // Initialize Call State Monitor
        callStateMonitor = CallStateMonitor(this) { callState ->
            IslandStateManager.instance.setCall(callState)
        }
        callStateMonitor?.start()

        // Register dynamic system event receiver (Doze safe)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }
        try {
            registerReceiver(systemEventReceiver, filter)
        } catch (e: Exception) {
            IslandLogger.e("AccessibilityService", "Error registering dynamic receiver", e)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Event processing handled via system callbacks for ultra-low battery footprint
    }

    override fun onInterrupt() {
        IslandLogger.d("AccessibilityService", "Accessibility interrupted")
    }

    /** Refreshes media session observation when notification permissions are updated. */
    fun refreshMediaObserver() {
        mediaObserver?.refresh()
    }

    override fun onDestroy() {
        try {
            unregisterReceiver(systemEventReceiver)
        } catch (_: Exception) {}

        mediaObserver?.stop()
        mediaObserver = null

        callStateMonitor?.stop()
        callStateMonitor = null

        windowManager?.detach()
        windowManager = null

        serviceScope.cancel()
        instance = null
        super.onDestroy()
    }
}
