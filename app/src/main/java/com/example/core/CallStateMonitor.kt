package com.example.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.example.model.IslandState
import com.example.util.IslandLogger

/** Monitors system telephony call states with backward and forward Android API compatibility. */
class CallStateMonitor(
    private val context: Context,
    private val onStateChange: (IslandState?) -> Unit
) {
    private val telephonyManager = context.getSystemService(TelephonyManager::class.java)

    @RequiresApi(Build.VERSION_CODES.S)
    private var modernCallback: TelephonyCallback? = null
    private var legacyListener: PhoneStateListener? = null

    /** Registers call state listeners if permission is granted. */
    fun start() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            IslandLogger.d("CallStateMonitor", "READ_PHONE_STATE permission not granted. Telephony monitoring idle.")
            return
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val callback = object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                    override fun onCallStateChanged(state: Int) {
                        handleCallState(state)
                    }
                }
                modernCallback = callback
                telephonyManager?.registerTelephonyCallback(context.mainExecutor, callback)
            } else {
                @Suppress("DEPRECATION")
                val listener = object : PhoneStateListener() {
                    @Deprecated("Deprecated in Java")
                    override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                        handleCallState(state, phoneNumber)
                    }
                }
                legacyListener = listener
                @Suppress("DEPRECATION")
                telephonyManager?.listen(listener, PhoneStateListener.LISTEN_CALL_STATE)
            }
        } catch (e: SecurityException) {
            IslandLogger.d("CallStateMonitor", "READ_PHONE_STATE check bypassed or revoked: ${e.message}")
        } catch (e: Exception) {
            IslandLogger.e("CallStateMonitor", "Failed to start call monitor", e)
        }
    }

    private fun handleCallState(state: Int, phoneNumber: String? = null) {
        when (state) {
            TelephonyManager.CALL_STATE_RINGING -> {
                onStateChange(
                    IslandState.IncomingCall(
                        callerName = if (phoneNumber.isNullOrBlank()) "Incoming Call" else phoneNumber,
                        callerNumber = phoneNumber ?: ""
                    )
                )
            }
            TelephonyManager.CALL_STATE_OFFHOOK -> {
                onStateChange(
                    IslandState.ActiveCall(
                        callerName = "In Call",
                        durationSeconds = 0L
                    )
                )
            }
            TelephonyManager.CALL_STATE_IDLE -> {
                onStateChange(null)
            }
        }
    }

    /** Unregisters telephony listeners. */
    fun stop() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                modernCallback?.let { telephonyManager?.unregisterTelephonyCallback(it) }
                modernCallback = null
            } else {
                @Suppress("DEPRECATION")
                legacyListener?.let { telephonyManager?.listen(it, PhoneStateListener.LISTEN_NONE) }
                legacyListener = null
            }
        } catch (_: Exception) {}
    }
}
