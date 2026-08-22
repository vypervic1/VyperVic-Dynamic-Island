package com.example.data

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/** Preference key identifiers for persisting island configurations in DataStore. */
object IslandSettingsKeys {
    val WIDTH_DP = intPreferencesKey("width_dp")
    val HEIGHT_DP = intPreferencesKey("height_dp")
    val IDLE_WIDTH_DP = intPreferencesKey("idle_width_dp")
    val IDLE_HEIGHT_DP = intPreferencesKey("idle_height_dp")
    val CORNER_RADIUS = intPreferencesKey("corner_radius")
    val ALPHA = floatPreferencesKey("alpha")
    val BG_COLOR = longPreferencesKey("bg_color")
    val BORDER_COLOR = longPreferencesKey("border_color")
    val ACCENT_COLOR = longPreferencesKey("accent_color")
    val BORDER_WIDTH = intPreferencesKey("border_width")
    val X_OFFSET = intPreferencesKey("x_offset")
    val Y_OFFSET = intPreferencesKey("y_offset")
    val NOTCH_SPLIT = booleanPreferencesKey("notch_split")
    val CUTOUT_WIDTH = intPreferencesKey("cutout_width")
    val CAMERA_PRESET = stringPreferencesKey("camera_preset")
    val GLASS_PRESET = stringPreferencesKey("glass_preset")
    val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
    val SPECULAR_ALPHA = floatPreferencesKey("specular_alpha")
    val CLAY_ELEVATION = floatPreferencesKey("clay_elevation")
    val ENABLED = booleanPreferencesKey("enabled")
    val GESTURE_TAP = stringPreferencesKey("gesture_tap")
    val GESTURE_DOUBLE = stringPreferencesKey("gesture_double_tap")
    val GESTURE_LONG = stringPreferencesKey("gesture_long_press")
    val AUTO_DISMISS_ALERTS = booleanPreferencesKey("auto_dismiss_alerts")
    val AUTO_DISMISS_NOTIF_MS = longPreferencesKey("auto_dismiss_notif_ms")
    val SWIPE_DISMISS_ENABLED = booleanPreferencesKey("swipe_dismiss_enabled")
    val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
    val MEDIA_CIRCLE_ENABLED = booleanPreferencesKey("media_circle_enabled")
    val MEDIA_CIRCLE_ALWAYS_SHOW = booleanPreferencesKey("media_circle_always_show")
    val MEDIA_CIRCLE_SIZE_DP = intPreferencesKey("media_circle_size_dp")
    val MEDIA_CIRCLE_POSITION = stringPreferencesKey("media_circle_position")
    val MEDIA_CIRCLE_SPACING_DP = intPreferencesKey("media_circle_spacing_dp")
    val MEDIA_CIRCLE_SHOW_MINI_WAVE = booleanPreferencesKey("media_circle_show_mini_wave")
}

