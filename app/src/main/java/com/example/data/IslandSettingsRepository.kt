package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GestureAction
import com.example.model.IslandSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "island_settings_store")

/** Repository providing non-blocking reactive access and updates to persisted user settings. */
class IslandSettingsRepository(private val context: Context) {

    /** Observable flow of user preferences mapped to [IslandSettings] with change deduplication. */
    val settingsFlow: Flow<IslandSettings> = context.dataStore.data
        .map { preferences ->
            IslandSettings(
                widthDp = preferences[IslandSettingsKeys.WIDTH_DP] ?: 120,
                heightDp = preferences[IslandSettingsKeys.HEIGHT_DP] ?: 34,
                idleWidthDp = preferences[IslandSettingsKeys.IDLE_WIDTH_DP] ?: 120,
                idleHeightDp = preferences[IslandSettingsKeys.IDLE_HEIGHT_DP] ?: 34,
                cornerRadiusDp = preferences[IslandSettingsKeys.CORNER_RADIUS] ?: 17,
                xOffset = preferences[IslandSettingsKeys.X_OFFSET] ?: 0,
                yOffset = preferences[IslandSettingsKeys.Y_OFFSET] ?: 8,
                notchSplitMode = preferences[IslandSettingsKeys.NOTCH_SPLIT] ?: true,
                cutoutWidthDp = preferences[IslandSettingsKeys.CUTOUT_WIDTH] ?: 36,
                cameraPreset = preferences[IslandSettingsKeys.CAMERA_PRESET] ?: "Samsung A06 Center Notch",
                glassThemePreset = preferences[IslandSettingsKeys.GLASS_PRESET] ?: "Obsidian Glass",
                bgColor = preferences[IslandSettingsKeys.BG_COLOR] ?: 0xEE050507L,
                borderColor = preferences[IslandSettingsKeys.BORDER_COLOR] ?: 0x40FFFFFFL,
                accentColor = preferences[IslandSettingsKeys.ACCENT_COLOR] ?: 0xFF007AFFL,
                borderWidthDp = preferences[IslandSettingsKeys.BORDER_WIDTH] ?: 1,
                idleAlpha = preferences[IslandSettingsKeys.ALPHA] ?: 0.95f,
                glassOpacity = preferences[IslandSettingsKeys.GLASS_OPACITY] ?: 0.92f,
                specularRimAlpha = preferences[IslandSettingsKeys.SPECULAR_ALPHA] ?: 0.35f,
                clayShadowElevation = preferences[IslandSettingsKeys.CLAY_ELEVATION] ?: 10f,
                gestureTap = parseGesture(preferences[IslandSettingsKeys.GESTURE_TAP], GestureAction.NONE),
                gestureDoubleTap = parseGesture(preferences[IslandSettingsKeys.GESTURE_DOUBLE], GestureAction.TOGGLE_FLASHLIGHT),
                gestureLongPress = parseGesture(preferences[IslandSettingsKeys.GESTURE_LONG], GestureAction.OPEN_CONTROL_CENTER),
                autoDismissAlerts = preferences[IslandSettingsKeys.AUTO_DISMISS_ALERTS] ?: true,
                autoDismissNotifMs = preferences[IslandSettingsKeys.AUTO_DISMISS_NOTIF_MS] ?: 8000L,
                swipeDismissEnabled = preferences[IslandSettingsKeys.SWIPE_DISMISS_ENABLED] ?: true,
                enabled = preferences[IslandSettingsKeys.ENABLED] ?: true,
                hapticOnGesture = preferences[IslandSettingsKeys.HAPTIC_ENABLED] ?: true,
                mediaCircleEnabled = preferences[IslandSettingsKeys.MEDIA_CIRCLE_ENABLED] ?: true,
                mediaCircleAlwaysShow = preferences[IslandSettingsKeys.MEDIA_CIRCLE_ALWAYS_SHOW] ?: false,
                mediaCircleSizeDp = preferences[IslandSettingsKeys.MEDIA_CIRCLE_SIZE_DP] ?: 36,
                mediaCirclePosition = preferences[IslandSettingsKeys.MEDIA_CIRCLE_POSITION] ?: "RIGHT",
                mediaCircleSpacingDp = preferences[IslandSettingsKeys.MEDIA_CIRCLE_SPACING_DP] ?: 8,
                mediaCircleShowMiniWave = preferences[IslandSettingsKeys.MEDIA_CIRCLE_SHOW_MINI_WAVE] ?: true
            )
        }
        .distinctUntilChanged()

    /** Persists updated [IslandSettings] into DataStore asynchronously. */
    suspend fun updateSettings(settings: IslandSettings) {
        context.dataStore.edit { preferences ->
            preferences[IslandSettingsKeys.WIDTH_DP] = settings.widthDp
            preferences[IslandSettingsKeys.HEIGHT_DP] = settings.heightDp
            preferences[IslandSettingsKeys.IDLE_WIDTH_DP] = settings.idleWidthDp
            preferences[IslandSettingsKeys.IDLE_HEIGHT_DP] = settings.idleHeightDp
            preferences[IslandSettingsKeys.CORNER_RADIUS] = settings.cornerRadiusDp
            preferences[IslandSettingsKeys.X_OFFSET] = settings.xOffset
            preferences[IslandSettingsKeys.Y_OFFSET] = settings.yOffset
            preferences[IslandSettingsKeys.NOTCH_SPLIT] = settings.notchSplitMode
            preferences[IslandSettingsKeys.CUTOUT_WIDTH] = settings.cutoutWidthDp
            preferences[IslandSettingsKeys.CAMERA_PRESET] = settings.cameraPreset
            preferences[IslandSettingsKeys.GLASS_PRESET] = settings.glassThemePreset
            preferences[IslandSettingsKeys.BG_COLOR] = settings.bgColor
            preferences[IslandSettingsKeys.BORDER_COLOR] = settings.borderColor
            preferences[IslandSettingsKeys.ACCENT_COLOR] = settings.accentColor
            preferences[IslandSettingsKeys.BORDER_WIDTH] = settings.borderWidthDp
            preferences[IslandSettingsKeys.ALPHA] = settings.idleAlpha
            preferences[IslandSettingsKeys.GLASS_OPACITY] = settings.glassOpacity
            preferences[IslandSettingsKeys.SPECULAR_ALPHA] = settings.specularRimAlpha
            preferences[IslandSettingsKeys.CLAY_ELEVATION] = settings.clayShadowElevation
            preferences[IslandSettingsKeys.GESTURE_TAP] = settings.gestureTap.name
            preferences[IslandSettingsKeys.GESTURE_DOUBLE] = settings.gestureDoubleTap.name
            preferences[IslandSettingsKeys.GESTURE_LONG] = settings.gestureLongPress.name
            preferences[IslandSettingsKeys.AUTO_DISMISS_ALERTS] = settings.autoDismissAlerts
            preferences[IslandSettingsKeys.AUTO_DISMISS_NOTIF_MS] = settings.autoDismissNotifMs
            preferences[IslandSettingsKeys.SWIPE_DISMISS_ENABLED] = settings.swipeDismissEnabled
            preferences[IslandSettingsKeys.ENABLED] = settings.enabled
            preferences[IslandSettingsKeys.HAPTIC_ENABLED] = settings.hapticOnGesture
            preferences[IslandSettingsKeys.MEDIA_CIRCLE_ENABLED] = settings.mediaCircleEnabled
            preferences[IslandSettingsKeys.MEDIA_CIRCLE_ALWAYS_SHOW] = settings.mediaCircleAlwaysShow
            preferences[IslandSettingsKeys.MEDIA_CIRCLE_SIZE_DP] = settings.mediaCircleSizeDp
            preferences[IslandSettingsKeys.MEDIA_CIRCLE_POSITION] = settings.mediaCirclePosition
            preferences[IslandSettingsKeys.MEDIA_CIRCLE_SPACING_DP] = settings.mediaCircleSpacingDp
            preferences[IslandSettingsKeys.MEDIA_CIRCLE_SHOW_MINI_WAVE] = settings.mediaCircleShowMiniWave
        }
    }

    private fun parseGesture(name: String?, default: GestureAction): GestureAction {
        if (name == null) return default
        return try {
            GestureAction.valueOf(name)
        } catch (_: Exception) {
            default
        }
    }
}

