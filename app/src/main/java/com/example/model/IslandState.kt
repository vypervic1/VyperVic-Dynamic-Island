package com.example.model

import android.app.PendingIntent
import android.app.RemoteInput
import android.graphics.Bitmap
import android.media.session.MediaSession
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.StateFlow

/** Sealed hierarchy representing the visual states of the Dynamic Island. */
sealed class IslandState {
    /** Default static resting state with minimal resource footprint. */
    object Idle : IslandState()

    /** Active media playback with track metadata and transport controls. */
    data class MediaPlaying(
        val trackTitle: String,
        val artist: String,
        val albumArt: Bitmap? = null,
        val accentColor: Color = Color(0xFF007AFF),
        val isPlaying: Boolean = true,
        val progress: Float = 0f,
        val duration: Long = 0L,
        val sessionToken: MediaSession.Token? = null,
        val isSpotify: Boolean = false,
        val expanded: Boolean = false
    ) : IslandState()

    /** Incoming phone call ringing state. */
    data class IncomingCall(
        val callerName: String,
        val callerNumber: String = "",
        val callerPhoto: Bitmap? = null
    ) : IslandState()

    /** Connected active telephone conversation state with live call duration and mute controls. */
    data class ActiveCall(
        val callerName: String,
        val durationSeconds: Long = 0L,
        val isMuted: Boolean = false,
        val callerNumber: String = ""
    ) : IslandState()

    /** Incoming notification icon/preview state with inline quick reply support. */
    data class NotificationPreview(
        val appName: String,
        val appIcon: Bitmap? = null,
        val senderName: String,
        val message: String,
        val notificationKey: String,
        val replyAction: RemoteInput? = null,
        val replyPendingIntent: PendingIntent? = null,
        val packageName: String = "",
        val expanded: Boolean = false
    ) : IslandState()

    /** Dual pill display accommodating concurrent media/calls or dual-app notification icons. */
    data class DualPill(
        val primary: IslandState,
        val secondary: IslandState,
        val expandedSide: String? = null
    ) : IslandState()

    /** Running countdown timer state. */
    data class TimerRunning(
        val label: String,
        val remainingSeconds: Long,
        val totalSeconds: Long
    ) : IslandState()

    /** Active microphone audio recording state. */
    data class VoiceRecording(
        val durationSeconds: Long,
        val amplitudeFlow: StateFlow<Float>? = null
    ) : IslandState()

    /** Transient system alerts that dismiss automatically. */
    sealed class Alert : IslandState() {
        /** Battery connected and charging status with animated liquid glow. */
        data class BatteryCharging(val level: Int) : Alert()

        /** Low battery warning alert. */
        data class BatteryLow(val level: Int) : Alert()

        /** Silent ringer mode activated. */
        object SilentModeOn : Alert()

        /** Normal ringer mode activated. */
        object SilentModeOff : Alert()

        /** Vibrate ringer mode activated. */
        object VibrateModeOn : Alert()

        /** Bluetooth accessory connected. */
        data class BluetoothConnected(val deviceName: String) : Alert()

        /** Bluetooth accessory disconnected. */
        data class BluetoothDisconnected(val deviceName: String) : Alert()

        /** Biometric / Face unlock confirmed. */
        object FaceIdAuthenticated : Alert()
    }

    /** Live activity tracking for ongoing background updates. */
    data class LiveActivity(
        val type: LiveActivityType,
        val data: Map<String, String>,
        val expanded: Boolean = false
    ) : IslandState()
}

/** Supported categories for live activity cards. */
enum class LiveActivityType {
    NAVIGATION,
    DELIVERY,
    SPORTS,
    FLIGHT
}

