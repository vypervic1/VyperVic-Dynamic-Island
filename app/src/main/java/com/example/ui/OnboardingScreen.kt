package com.example.ui

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.components.PermissionStatusRow
import com.example.ui.components.SectionHeader
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleCardGlassDark
import com.example.ui.theme.AppleGlassBorder
import com.example.util.PermissionUtils

/** Guided onboarding walkthrough for granting essential and optional system permissions. */
@Composable
fun OnboardingScreen(
    onContinueToSettings: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var overlayGranted by remember { mutableStateOf(PermissionUtils.isOverlayPermissionGranted(context)) }
    var accessibilityGranted by remember { mutableStateOf(PermissionUtils.isAccessibilityEnabled(context)) }
    var notifGranted by remember { mutableStateOf(PermissionUtils.isNotificationListenerEnabled(context)) }
    var batteryGranted by remember { mutableStateOf(PermissionUtils.isBatteryOptDisabled(context)) }

    var phoneStateGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_STATE
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val phoneStateLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        phoneStateGranted = isGranted
    }

    // Re-check permissions when returning from system settings panels
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                overlayGranted = PermissionUtils.isOverlayPermissionGranted(context)
                accessibilityGranted = PermissionUtils.isAccessibilityEnabled(context)
                notifGranted = PermissionUtils.isNotificationListenerEnabled(context)
                batteryGranted = PermissionUtils.isBatteryOptDisabled(context)
                phoneStateGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_PHONE_STATE
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // Hero Branding
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(AppleCardGlassDark)
                    .border(0.8.dp, AppleGlassBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ElectricBolt,
                    contentDescription = null,
                    tint = AppleBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = "VyperVic Island",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "iOS 16 Liquid Glass Overlay Engine",
                    style = MaterialTheme.typography.labelSmall,
                    color = AppleBlue
                )
            }
        }

        Text(
            text = "To draw the dynamic island pill on top of your apps and display notifications with instant media controls, please activate the following permissions:",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.75f),
            modifier = Modifier.padding(top = 4.dp)
        )

        SectionHeader("Core Overlay Permissions")

        PermissionStatusRow(
            title = "1. Draw Over Other Apps",
            description = "Allows the island pill to appear at the top of your screen.",
            isGranted = overlayGranted,
            onClick = {
                try {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    context.startActivity(intent)
                } catch (_: Exception) {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                }
            }
        )

        PermissionStatusRow(
            title = "2. Accessibility Service",
            description = "Powers the persistent overlay engine without being killed by task switcher.",
            isGranted = accessibilityGranted,
            onClick = {
                try {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: Exception) {}
            }
        )

        PermissionStatusRow(
            title = "3. Notification Access",
            description = "Enables message popups, app previews, and inline quick-reply.",
            isGranted = notifGranted,
            onClick = {
                try {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } catch (_: Exception) {}
            }
        )

        PermissionStatusRow(
            title = "4. Disable Battery Optimisation",
            description = "Prevents system background sleep kills and ensures zero wakeup lag.",
            isGranted = batteryGranted,
            onClick = {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                } catch (_: Exception) {
                    context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            }
        )

        SectionHeader("Optional Feature Permissions")

        PermissionStatusRow(
            title = "Phone & Call Detection",
            description = "Allows the island to display incoming call alerts and active call timers.",
            isGranted = phoneStateGranted,
            onClick = {
                phoneStateLauncher.launch(Manifest.permission.READ_PHONE_STATE)
            }
        )

        Spacer(Modifier.height(8.dp))

        // Action Buttons
        Button(
            onClick = onContinueToSettings,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppleBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Continue to Island Studio",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        Spacer(Modifier.height(16.dp))
    }
}

