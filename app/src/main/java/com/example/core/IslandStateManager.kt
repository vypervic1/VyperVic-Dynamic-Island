package com.example.core

import android.content.Context
import android.media.AudioManager
import com.example.model.IslandState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Thread-safe centralized state coordinator enforcing strict event priority, dual notification slot mapping, satellite media, and call timers. */
class IslandStateManager private constructor() {

    companion object {
        @Volatile
        private var INSTANCE: IslandStateManager? = null

        /** Retrieves or initializes the singleton state manager. */
        val instance: IslandStateManager
            get() = INSTANCE ?: synchronized(this) {
                INSTANCE ?: IslandStateManager().also { INSTANCE = it }
            }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    private val _state = MutableStateFlow<IslandState>(IslandState.Idle)
    /** Observable state stream consumed by the overlay WindowManager and Settings preview. */
    val state: StateFlow<IslandState> = _state.asStateFlow()

    private val _mediaState = MutableStateFlow<IslandState.MediaPlaying?>(null)
    /** Observable flow dedicated to the Circular Media Satellite Island. */
    val mediaState: StateFlow<IslandState.MediaPlaying?> = _mediaState.asStateFlow()

    private var isMediaExpandedInMain: Boolean = false

    private var callState: IslandState? = null
    private var alertState: IslandState.Alert? = null
    private var timerState: IslandState.TimerRunning? = null
    private var liveState: IslandState.LiveActivity? = null
    private var voiceState: IslandState.VoiceRecording? = null

    // Dual notification storage: Left = newest, Right = older
    private var leftNotif: IslandState.NotificationPreview? = null
    private var rightNotif: IslandState.NotificationPreview? = null
    private var expandedNotifKey: String? = null

    // Active call ticker
    private var callTickerJob: Job? = null
    private var callDurationSeconds: Long = 0L
    private var isCallMuted: Boolean = false

    private var alertDismissJob: Job? = null

    private suspend fun recomputeLocked() {
        val currentMedia = _mediaState.value

        val next = when {
            // Priority 1: Incoming or Active Phone Call
            callState != null -> callState!!

            // Priority 2: High-priority system alert (charging, sound switch)
            alertState != null -> alertState!!

            // Priority 3: Running system countdown timer
            timerState != null -> timerState!!

            // Priority 4: Enlarged Media Player preview in main island
            isMediaExpandedInMain && currentMedia != null -> currentMedia.copy(expanded = true)

            // Priority 5: Enlarged Notification / Message Preview
            expandedNotifKey != null -> {
                val expandedNotif = if (leftNotif?.notificationKey == expandedNotifKey) {
                    leftNotif?.copy(expanded = true)
                } else if (rightNotif?.notificationKey == expandedNotifKey) {
                    rightNotif?.copy(expanded = true)
                } else null
                expandedNotif ?: IslandState.Idle
            }

            // Priority 6: Live Activity (e.g. Navigation)
            liveState != null -> liveState!!

            // Priority 7: Voice recording
            voiceState != null -> voiceState!!

            // Priority 8: Collapsed Notification Icons (dual or single)
            leftNotif != null && rightNotif != null -> {
                IslandState.DualPill(primary = leftNotif!!, secondary = rightNotif!!)
            }
            leftNotif != null -> leftNotif!!

            // Default: Idle resting state
            else -> IslandState.Idle
        }
        _state.value = next
    }

    /**
     * Posts an incoming notification respecting strict queueing rules:
     * 1. If notification from the same app exists, it overwrites that notification in place.
     * 2. If 2 notifications from different apps exist, the oldest (Right) is dropped, Left moves to Right, and new is placed on Left.
     * 3. If 1 notification exists on Left, it moves to Right, and new is placed on Left.
     * 4. Notifications do NOT auto-dismiss on timer (they persist until dismissed/swiped/overwritten).
     */
    fun postNotification(notif: IslandState.NotificationPreview) {
        scope.launch {
            mutex.withLock {
                val pkg = notif.packageName
                val app = notif.appName

                val isLeftSameApp = leftNotif != null && (leftNotif?.packageName == pkg || leftNotif?.appName == app)
                val isRightSameApp = rightNotif != null && (rightNotif?.packageName == pkg || rightNotif?.appName == app)

                when {
                    isLeftSameApp -> {
                        // Overwrite left notification in-place
                        leftNotif = notif
                    }
                    isRightSameApp -> {
                        // Overwrite right notification in-place
                        rightNotif = notif
                    }
                    leftNotif == null -> {
                        // Island was empty: place at Left
                        leftNotif = notif
                    }
                    rightNotif == null -> {
                        // 1 notification already on Left: shift Left -> Right, put new on Left
                        rightNotif = leftNotif
                        leftNotif = notif
                    }
                    else -> {
                        // 2 notifications already present: drop oldest (Right), move Left -> Right, put new on Left
                        rightNotif = leftNotif
                        leftNotif = notif
                    }
                }

                // If the notification currently expanded was updated, keep expanded key sync
                if (expandedNotifKey != null && (isLeftSameApp || isRightSameApp)) {
                    expandedNotifKey = notif.notificationKey
                }

                recomputeLocked()
            }
        }
    }

    /** Toggles or sets the expanded preview for a specific notification. */
    fun toggleNotificationExpand(notificationKey: String?) {
        scope.launch {
            mutex.withLock {
                isMediaExpandedInMain = false
                if (expandedNotifKey == notificationKey || notificationKey == null) {
                    expandedNotifKey = null
                } else {
                    expandedNotifKey = notificationKey
                }
                recomputeLocked()
            }
        }
    }

    /** Collapses any expanded preview back to collapsed icon mode. */
    fun collapseNotification() {
        scope.launch {
            mutex.withLock {
                expandedNotifKey = null
                recomputeLocked()
            }
        }
    }

    /**
     * Dismisses a notification by key.
     * Rule 5: If two notifications exist and one is removed, the remaining one is shifted to the Left side.
     */
    fun dismissNotification(key: String) {
        scope.launch {
            mutex.withLock {
                if (leftNotif?.notificationKey == key) {
                    // Left removed: shift Right to Left
                    leftNotif = rightNotif
                    rightNotif = null
                } else if (rightNotif?.notificationKey == key) {
                    // Right removed: Left remains on Left
                    rightNotif = null
                }
                if (expandedNotifKey == key) {
                    expandedNotifKey = null
                }
                recomputeLocked()
            }
        }
    }

    /** Dismisses all active notifications. */
    fun clearAllNotifications() {
        scope.launch {
            mutex.withLock {
                leftNotif = null
                rightNotif = null
                expandedNotifKey = null
                recomputeLocked()
            }
        }
    }

    /** Updates active media state for the Circular Media Satellite Island. */
    fun setMedia(s: IslandState.MediaPlaying?) {
        scope.launch {
            mutex.withLock {
                _mediaState.value = s
                if (s == null) {
                    isMediaExpandedInMain = false
                }
                recomputeLocked()
            }
        }
    }

    /** Toggles or expands the media player preview inside the main Dynamic Island. */
    fun toggleMediaExpandedInMain() {
        scope.launch {
            mutex.withLock {
                if (_mediaState.value != null) {
                    isMediaExpandedInMain = !isMediaExpandedInMain
                    if (isMediaExpandedInMain) {
                        expandedNotifKey = null
                    }
                    recomputeLocked()
                }
            }
        }
    }

    /** Collapses media preview in main island. */
    fun collapseMediaInMain() {
        scope.launch {
            mutex.withLock {
                if (isMediaExpandedInMain) {
                    isMediaExpandedInMain = false
                    recomputeLocked()
                }
            }
        }
    }

    /** Updates active call state (incoming, active or disconnected), running live call timer ticker. */
    fun setCall(s: IslandState?) {
        scope.launch {
            mutex.withLock {
                callTickerJob?.cancel()
                callTickerJob = null

                if (s is IslandState.ActiveCall) {
                    callDurationSeconds = s.durationSeconds
                    isCallMuted = s.isMuted
                    callState = s

                    callTickerJob = scope.launch {
                        while (true) {
                            delay(1000L)
                            mutex.withLock {
                                if (callState is IslandState.ActiveCall) {
                                    callDurationSeconds++
                                    callState = (callState as IslandState.ActiveCall).copy(
                                        durationSeconds = callDurationSeconds,
                                        isMuted = isCallMuted
                                    )
                                    recomputeLocked()
                                }
                            }
                        }
                    }
                } else {
                    callDurationSeconds = 0L
                    isCallMuted = false
                    callState = s
                }
                recomputeLocked()
            }
        }
    }

    /** Toggles the call microphone mute state. */
    fun toggleCallMute(context: Context) {
        scope.launch {
            mutex.withLock {
                isCallMuted = !isCallMuted
                try {
                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    audioManager?.isMicrophoneMute = isCallMuted
                } catch (_: Exception) {}

                if (callState is IslandState.ActiveCall) {
                    callState = (callState as IslandState.ActiveCall).copy(isMuted = isCallMuted)
                    recomputeLocked()
                }
            }
        }
    }

    /** Legacy setNotif support redirecting to [postNotification]. */
    fun setNotif(s: IslandState.NotificationPreview?, autoDismissMs: Long = 0L) {
        if (s == null) {
            clearAllNotifications()
        } else {
            postNotification(s)
        }
    }

    /** Updates running timer state. */
    fun setTimer(s: IslandState.TimerRunning?) {
        scope.launch {
            mutex.withLock {
                timerState = s
                recomputeLocked()
            }
        }
    }

    /** Updates live activity tracking state (e.g. Navigation). */
    fun setLiveActivity(s: IslandState.LiveActivity?) {
        scope.launch {
            mutex.withLock {
                liveState = s
                recomputeLocked()
            }
        }
    }

    /** Toggles live activity expansion. */
    fun toggleLiveActivityExpand() {
        scope.launch {
            mutex.withLock {
                if (liveState != null) {
                    liveState = liveState?.copy(expanded = !(liveState?.expanded ?: false))
                    recomputeLocked()
                }
            }
        }
    }

    /** Updates active voice recording state. */
    fun setVoiceRecording(s: IslandState.VoiceRecording?) {
        scope.launch {
            mutex.withLock {
                voiceState = s
                recomputeLocked()
            }
        }
    }

    /** Pushes a high-priority system alert with automatic 3-second teardown (only battery & sound alerts). */
    fun pushAlert(alert: IslandState.Alert) {
        scope.launch {
            mutex.withLock {
                alertDismissJob?.cancel()
                alertState = alert
                recomputeLocked()

                alertDismissJob = scope.launch {
                    delay(3000L)
                    mutex.withLock {
                        if (alertState == alert) {
                            alertState = null
                            recomputeLocked()
                        }
                    }
                }
            }
        }
    }

    /** Resets all active states back to Idle. */
    fun resetAll() {
        scope.launch {
            mutex.withLock {
                alertDismissJob?.cancel()
                callTickerJob?.cancel()
                callState = null
                alertState = null
                timerState = null
                _mediaState.value = null
                isMediaExpandedInMain = false
                leftNotif = null
                rightNotif = null
                expandedNotifKey = null
                liveState = null
                voiceState = null
                recomputeLocked()
            }
        }
    }
}
