package com.example.core

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import com.example.model.IslandState
import com.example.util.BitmapUtils
import com.example.util.IslandLogger
import com.example.util.PermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Event-driven observer managing active Android MediaSessions with zero polling. */
class MediaObserver(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var currentController: MediaController? = null
    private var activeCallback: MediaController.Callback? = null
    private var isListenerRegistered = false

    private val sessionListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        scope.launch {
            handleSessionsChanged(controllers)
        }
    }

    /** Begins listening for system media session changes. */
    fun start() {
        if (isListenerRegistered) return
        if (!PermissionUtils.isNotificationListenerEnabled(context)) {
            IslandLogger.d("MediaObserver", "Notification listener permission not yet enabled; deferring media session listener registration")
            return
        }

        try {
            val mediaSessionManager = context.getSystemService(MediaSessionManager::class.java) ?: return
            val componentName = ComponentName(context, IslandNotificationListenerService::class.java)
            mediaSessionManager.addOnActiveSessionsChangedListener(sessionListener, componentName)
            isListenerRegistered = true

            // Initial evaluation of active sessions
            val sessions = mediaSessionManager.getActiveSessions(componentName)
            handleSessionsChanged(sessions)
        } catch (e: SecurityException) {
            isListenerRegistered = false
            IslandLogger.d("MediaObserver", "Media session access security notice: Notification listener not granted")
        } catch (e: Exception) {
            isListenerRegistered = false
            IslandLogger.e("MediaObserver", "Error starting media observer", e)
        }
    }

    /** Refreshes media observer state after notification permission is granted. */
    fun refresh() {
        start()
    }

    private fun handleSessionsChanged(controllers: List<MediaController>?) {
        try {
            val playingController = controllers?.firstOrNull { 
                val s = it.playbackState?.state
                s == PlaybackState.STATE_PLAYING || s == PlaybackState.STATE_FAST_FORWARDING || s == PlaybackState.STATE_REWINDING
            }

            if (playingController == null) {
                detachCurrentController()
                IslandStateManager.instance.setMedia(null)
                return
            }

            if (currentController?.sessionToken != playingController.sessionToken) {
                detachCurrentController()
                attachController(playingController)
            } else {
                updateMediaState(playingController)
            }
        } catch (e: Exception) {
            IslandLogger.e("MediaObserver", "Failed processing session change", e)
        }
    }

    private fun attachController(controller: MediaController) {
        currentController = controller
        val callback = object : MediaController.Callback() {
            override fun onPlaybackStateChanged(state: PlaybackState?) {
                if (state == null || state.state != PlaybackState.STATE_PLAYING) {
                    IslandStateManager.instance.setMedia(null)
                } else {
                    updateMediaState(controller)
                }
            }

            override fun onMetadataChanged(metadata: MediaMetadata?) {
                updateMediaState(controller)
            }

            override fun onSessionDestroyed() {
                detachCurrentController()
                IslandStateManager.instance.setMedia(null)
            }
        }
        activeCallback = callback
        controller.registerCallback(callback)
        updateMediaState(controller)
    }

    private fun detachCurrentController() {
        try {
            activeCallback?.let { currentController?.unregisterCallback(it) }
        } catch (_: Exception) {}
        currentController = null
        activeCallback = null
    }

    private fun updateMediaState(controller: MediaController) {
        scope.launch {
            try {
                val metadata = controller.metadata
                val playbackState = controller.playbackState

                val isPlaying = playbackState?.state == PlaybackState.STATE_PLAYING
                if (!isPlaying || (metadata == null && playbackState == null)) {
                    IslandStateManager.instance.setMedia(null)
                    return@launch
                }

                val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
                    ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                    ?: "Audio Playing"
                val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                    ?: ""

                val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
                val currentPosition = playbackState?.position ?: 0L
                val progress = if (duration > 0) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

                val albumArt: Bitmap? = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                    ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                val trackKey = "$title-$artist"
                val accentColor = BitmapUtils.extractAccentColor(trackKey, albumArt)
                val isSpotify = controller.packageName.contains("spotify", ignoreCase = true)

                IslandStateManager.instance.setMedia(
                    IslandState.MediaPlaying(
                        trackTitle = title,
                        artist = artist,
                        albumArt = albumArt,
                        accentColor = accentColor,
                        isPlaying = true,
                        progress = progress,
                        duration = duration,
                        sessionToken = controller.sessionToken,
                        isSpotify = isSpotify
                    )
                )
            } catch (e: Exception) {
                IslandLogger.e("MediaObserver", "Error updating media state", e)
            }
        }
    }

    /** Cleans up listeners and background jobs. */
    fun stop() {
        try {
            val mediaSessionManager = context.getSystemService(MediaSessionManager::class.java)
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionListener)
            detachCurrentController()
        } catch (_: Exception) {}
        scope.cancel()
    }
}
