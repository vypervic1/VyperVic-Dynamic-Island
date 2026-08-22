package com.example.model

import android.content.res.Resources

/** Configuration settings holding user visual preferences, cutout mapping, and gesture bindings. */
data class IslandSettings(
    // Dimensions & Cutout Notch Alignment (Samsung A06 & Generic Devices)
    val widthDp: Int = 120,
    val heightDp: Int = 34,
    val idleWidthDp: Int = 120,
    val idleHeightDp: Int = 34,
    val cornerRadiusDp: Int = 17,
    val xOffset: Int = 0,
    val yOffset: Int = 8,
    val notchSplitMode: Boolean = true,
    val cutoutWidthDp: Int = 36,
    val cameraPreset: String = "Samsung A06 Center Notch",

    // Apple iOS 16 Liquid Glass, Glassmorphism & Claymorphism Styling
    val glassThemePreset: String = "Obsidian Glass",
    val bgColor: Long = 0xEE050507L,
    val borderColor: Long = 0x40FFFFFFL,
    val accentColor: Long = 0xFF007AFFL,
    val borderWidthDp: Int = 1,
    val idleAlpha: Float = 0.95f,
    val glassOpacity: Float = 0.92f,
    val specularRimAlpha: Float = 0.35f,
    val clayShadowElevation: Float = 10f,
    val shadowElevationDp: Int = 10,

    // Gestures
    val gestureTap: GestureAction = GestureAction.NONE,
    val gestureDoubleTap: GestureAction = GestureAction.TOGGLE_FLASHLIGHT,
    val gestureLongPress: GestureAction = GestureAction.OPEN_CONTROL_CENTER,
    val hapticOnGesture: Boolean = true,

    // Circular Media Satellite Island
    val mediaCircleEnabled: Boolean = true,
    val mediaCircleAlwaysShow: Boolean = false,
    val mediaCircleSizeDp: Int = 36,
    val mediaCirclePosition: String = "RIGHT", // "RIGHT" or "LEFT"
    val mediaCircleSpacingDp: Int = 8,
    val mediaCircleShowMiniWave: Boolean = true,

    // Notifications & Call Behavior (Read all notifications, no filters)
    val autoDismissAlerts: Boolean = true,
    val autoDismissNotifMs: Long = 8000L,
    val swipeDismissEnabled: Boolean = true,

    // System
    val enabled: Boolean = true
) {
    /** Computed pixel width using system density. */
    val widthPx: Int
        get() = (widthDp * Resources.getSystem().displayMetrics.density).toInt()

    /** Computed pixel height using system density. */
    val heightPx: Int
        get() = (heightDp * Resources.getSystem().displayMetrics.density).toInt()
}

