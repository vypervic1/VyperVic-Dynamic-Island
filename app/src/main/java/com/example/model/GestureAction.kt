package com.example.model

/** Defines the executable actions assignable to island touch gestures. */
enum class GestureAction(val displayName: String) {
    NONE("None"),
    SCREENSHOT("Take Screenshot"),
    TOGGLE_FLASHLIGHT("Toggle Flashlight"),
    LOCK_SCREEN("Lock Screen"),
    OPEN_CONTROL_CENTER("Open Quick Settings"),
    EXPAND_NOTIFICATIONS("Expand Notifications"),
    TOGGLE_WIFI("Toggle Wi-Fi"),
    TOGGLE_BLUETOOTH("Toggle Bluetooth"),
    TOGGLE_SILENT("Toggle Silent Mode"),
    OPEN_CALCULATOR("Open Calculator"),
    CLEAR_NOTIFICATIONS("Dismiss Notification Shade")
}
