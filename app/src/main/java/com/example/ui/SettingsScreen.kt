package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.IslandStateManager
import com.example.model.IslandSettings
import com.example.model.IslandState
import com.example.model.LiveActivityType
import com.example.ui.components.ColorPicker
import com.example.ui.components.GestureSelector
import com.example.ui.components.LabeledSlider
import com.example.ui.components.SectionHeader
import com.example.ui.components.ToggleSetting
import com.example.ui.island.VyperVicIsland
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleCardGlassDark
import com.example.ui.theme.AppleGlassBorder

/** Subpage route definitions for clean modular navigation. */
enum class SettingsSubpage(val title: String, val icon: ImageVector, val subtitle: String) {
    MEDIA_CIRCLE("Media Circle Satellite", Icons.Default.MusicNote, "Circular media island bar, size & position"),
    CAMERA_ALIGNMENT("Camera & Notch", Icons.Default.CameraAlt, "Samsung A06 cutout split & offset"),
    APPEARANCE("Appearance & Glass", Icons.Default.ColorLens, "Liquid glass opacity, borders & shadow"),
    GESTURES("Gesture Actions", Icons.Default.Gesture, "Tap, double tap & long press shortcuts"),
    DIMENSIONS("Pill Geometry", Icons.Default.AspectRatio, "Resting width, height & corner radius"),
    BEHAVIORS("Alerts & System", Icons.Default.NotificationsActive, "Auto-dismiss timer & alert toggles")
}

/** Comprehensive control center and live design studio for tailoring VyperVic Island. */
@Composable
fun SettingsScreen(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit,
    onOpenPermissions: () -> Unit
) {
    var currentSubpage by remember { mutableStateOf<SettingsSubpage?>(null) }

    AnimatedContent(
        targetState = currentSubpage,
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
            } else {
                (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            }
        },
        label = "settings_subpage_transition"
    ) { subpage ->
        if (subpage == null) {
            MainSettingsHome(
                settings = settings,
                onSettingsChanged = onSettingsChanged,
                onOpenPermissions = onOpenPermissions,
                onNavigateToSubpage = { currentSubpage = it }
            )
        } else {
            SubpageContainer(
                title = subpage.title,
                onBack = { currentSubpage = null }
            ) {
                when (subpage) {
                    SettingsSubpage.MEDIA_CIRCLE -> MediaCircleSubpage(settings, onSettingsChanged)
                    SettingsSubpage.CAMERA_ALIGNMENT -> CameraAlignmentSubpage(settings, onSettingsChanged)
                    SettingsSubpage.APPEARANCE -> AppearanceSubpage(settings, onSettingsChanged)
                    SettingsSubpage.GESTURES -> GesturesSubpage(settings, onSettingsChanged)
                    SettingsSubpage.DIMENSIONS -> DimensionsSubpage(settings, onSettingsChanged)
                    SettingsSubpage.BEHAVIORS -> BehaviorsSubpage(settings, onSettingsChanged)
                }
            }
        }
    }
}

/** Primary home page containing only the master overlay switch, live studio preview, and subpage menu links. */
@Composable
private fun MainSettingsHome(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit,
    onOpenPermissions: () -> Unit,
    onNavigateToSubpage: (SettingsSubpage) -> Unit
) {
    var previewState by remember {
        mutableStateOf<IslandState>(
            IslandState.MediaPlaying(
                trackTitle = "Midnight Glass",
                artist = "VyperVic",
                accentColor = AppleBlue,
                isPlaying = true,
                progress = 0.52f,
                duration = 210000L,
                isSpotify = true
            )
        )
    }

    val scenarioList = listOf(
        "Media" to IslandState.MediaPlaying(
            trackTitle = "Liquid Wave",
            artist = "VyperVic",
            accentColor = AppleBlue,
            isPlaying = true,
            progress = 0.45f,
            duration = 190000L,
            isSpotify = true
        ),
        "Notification" to IslandState.NotificationPreview(
            appName = "WhatsApp",
            senderName = "Alex Vance",
            message = "Hey! Is the update ready?",
            notificationKey = "test_notif_1",
            packageName = "com.whatsapp"
        ),
        "Call" to IslandState.IncomingCall(
            callerName = "Sarah Connor",
            callerNumber = "+1 (555) 019-2834"
        ),
        "Charging" to IslandState.Alert.BatteryCharging(level = 88),
        "Timer" to IslandState.TimerRunning(
            label = "Focus Session",
            remainingSeconds = 845L,
            totalSeconds = 1500L
        ),
        "Navigation" to IslandState.LiveActivity(
            type = LiveActivityType.NAVIGATION,
            data = mapOf(
                "street" to "Turn Left on Apple Way",
                "distance" to "120m",
                "eta" to "3 mins"
            )
        ),
        "Dual Pill" to IslandState.DualPill(
            primary = IslandState.NotificationPreview(
                appName = "WhatsApp",
                senderName = "Dev Group",
                message = "New patch",
                notificationKey = "test_dual_1",
                packageName = "com.whatsapp"
            ),
            secondary = IslandState.NotificationPreview(
                appName = "Telegram",
                senderName = "Release Bot",
                message = "Deployed",
                notificationKey = "test_dual_2",
                packageName = "org.telegram.messenger"
            )
        ),
        "Idle" to IslandState.Idle
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "VyperVic Island",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "iOS 26 Spatial & Prismatic Edition",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = AppleBlue
                    )
                }

                IconButton(
                    onClick = onOpenPermissions,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(AppleCardGlassDark)
                        .border(0.8.dp, AppleGlassBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Permissions Status",
                        tint = AppleBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Master Overlay Enabled Toggle
        item {
            ToggleSetting(
                title = "Overlay System Active",
                subtitle = "Display dynamic island over all Android apps",
                checked = settings.enabled,
                onCheckedChange = { onSettingsChanged(settings.copy(enabled = it)) }
            )
        }

        // Live Interactive Island Preview Card
        item {
            SectionHeader("Live Studio Preview")
            Card(
                colors = CardDefaults.cardColors(containerColor = AppleCardGlassDark),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.8.dp, AppleGlassBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Preview Canvas Stage
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF08080A))
                            .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        VyperVicIsland(
                            state = previewState,
                            settings = settings,
                            onGestureAction = {}
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Scenario Selector Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(scenarioList) { (name, state) ->
                            val isSelected = previewState::class == state::class
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) AppleBlue else Color.White.copy(alpha = 0.08f))
                                    .clickable { previewState = state }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Push scenario to live overlay button
                    Button(
                        onClick = {
                            when (val s = previewState) {
                                is IslandState.Alert -> IslandStateManager.instance.pushAlert(s)
                                is IslandState.MediaPlaying -> IslandStateManager.instance.setMedia(s)
                                is IslandState.NotificationPreview -> IslandStateManager.instance.setNotif(s)
                                is IslandState.IncomingCall, is IslandState.ActiveCall -> IslandStateManager.instance.setCall(s)
                                is IslandState.TimerRunning -> IslandStateManager.instance.setTimer(s)
                                is IslandState.LiveActivity -> IslandStateManager.instance.setLiveActivity(s)
                                is IslandState.Idle -> IslandStateManager.instance.resetAll()
                                else -> {}
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppleBlue.copy(alpha = 0.2f),
                            contentColor = AppleBlue
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, AppleBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Test Scenario on Screen Overlay",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }

        // Subpages Navigation Menu
        item { SectionHeader("Settings & Customization") }

        items(SettingsSubpage.values().toList()) { subpage ->
            SubpageMenuCard(subpage = subpage, onClick = { onNavigateToSubpage(subpage) })
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}

/** Interactive menu card linking to a dedicated subpage. */
@Composable
private fun SubpageMenuCard(
    subpage: SettingsSubpage,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppleCardGlassDark)
            .border(0.8.dp, AppleGlassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AppleBlue.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = subpage.icon,
                contentDescription = null,
                tint = AppleBlue,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = subpage.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Text(
                text = subpage.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.55f)
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = "Open",
            tint = Color.White.copy(alpha = 0.35f),
            modifier = Modifier.size(14.dp)
        )
    }
}

/** Standard wrapper for subpage view with iOS-style top back navigation bar. */
@Composable
private fun SubpageContainer(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF000000))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(AppleCardGlassDark)
                    .border(0.8.dp, AppleGlassBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { content() }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

/** Subpage: Dedicated Circular Media Satellite Island Customization. */
@Composable
private fun MediaCircleSubpage(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ToggleSetting(
            title = "Enable Media Circle Island",
            subtitle = "Show dedicated circular satellite island bar beside dynamic island",
            checked = settings.mediaCircleEnabled,
            onCheckedChange = { onSettingsChanged(settings.copy(mediaCircleEnabled = it)) }
        )

        ToggleSetting(
            title = "Always Show Circle Island",
            subtitle = "Keep circular island visible even when no media is actively playing",
            checked = settings.mediaCircleAlwaysShow,
            onCheckedChange = { onSettingsChanged(settings.copy(mediaCircleAlwaysShow = it)) }
        )

        ToggleSetting(
            title = "Live Mini Waveform",
            subtitle = "Show animated audio equalizer glyph when track is playing without art",
            checked = settings.mediaCircleShowMiniWave,
            onCheckedChange = { onSettingsChanged(settings.copy(mediaCircleShowMiniWave = it)) }
        )

        LabeledSlider(
            label = "Circle Diameter Size",
            value = settings.mediaCircleSizeDp.toFloat(),
            range = 28f..48f,
            onValueChange = { onSettingsChanged(settings.copy(mediaCircleSizeDp = it.toInt())) }
        )

        LabeledSlider(
            label = "Spacing Between Islands",
            value = settings.mediaCircleSpacingDp.toFloat(),
            range = 4f..20f,
            onValueChange = { onSettingsChanged(settings.copy(mediaCircleSpacingDp = it.toInt())) }
        )

        // Position Picker: LEFT vs RIGHT
        Card(
            colors = CardDefaults.cardColors(containerColor = AppleCardGlassDark),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(0.8.dp, AppleGlassBorder, RoundedCornerShape(16.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Circle Island Position",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val isRight = settings.mediaCirclePosition != "LEFT"
                    Button(
                        onClick = { onSettingsChanged(settings.copy(mediaCirclePosition = "LEFT")) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isRight) AppleBlue else Color.White.copy(alpha = 0.08f)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Left Side", color = Color.White)
                    }
                    Button(
                        onClick = { onSettingsChanged(settings.copy(mediaCirclePosition = "RIGHT")) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRight) AppleBlue else Color.White.copy(alpha = 0.08f)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Right Side", color = Color.White)
                    }
                }
            }
        }
    }
}

/** Subpage 1: Camera and Screen Cutout Calibration (specifically solving Samsung A06 cutout). */
@Composable
private fun CameraAlignmentSubpage(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ToggleSetting(
            title = "Center Camera Avoidance",
            subtitle = "Prevent middle-top camera cutout (e.g. Samsung A06) from obscuring island content",
            checked = settings.notchSplitMode,
            onCheckedChange = { onSettingsChanged(settings.copy(notchSplitMode = it)) }
        )

        LabeledSlider(
            label = "Camera Cutout Width",
            value = settings.cutoutWidthDp.toFloat(),
            range = 0f..60f,
            onValueChange = { onSettingsChanged(settings.copy(cutoutWidthDp = it.toInt())) }
        )

        LabeledSlider(
            label = "Horizontal Position (X Offset)",
            value = settings.xOffset.toFloat(),
            range = -150f..150f,
            onValueChange = { onSettingsChanged(settings.copy(xOffset = it.toInt())) }
        )

        LabeledSlider(
            label = "Vertical Position (Y Offset)",
            value = settings.yOffset.toFloat(),
            range = 0f..80f,
            onValueChange = { onSettingsChanged(settings.copy(yOffset = it.toInt())) }
        )
    }
}

/** Subpage 2: Appearance, Glassmorphism, Specular Borders & Colors. */
@Composable
private fun AppearanceSubpage(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LabeledSlider(
            label = "Liquid Glass Opacity",
            value = settings.glassOpacity,
            range = 0.5f..1f,
            isFloat = true,
            onValueChange = { onSettingsChanged(settings.copy(glassOpacity = it)) }
        )

        LabeledSlider(
            label = "Resting Alpha (Idle)",
            value = settings.idleAlpha,
            range = 0.2f..1f,
            isFloat = true,
            onValueChange = { onSettingsChanged(settings.copy(idleAlpha = it)) }
        )

        LabeledSlider(
            label = "Specular Border Width",
            value = settings.borderWidthDp.toFloat(),
            range = 0f..4f,
            onValueChange = { onSettingsChanged(settings.copy(borderWidthDp = it.toInt())) }
        )

        LabeledSlider(
            label = "Glass Drop Shadow Elevation",
            value = settings.shadowElevationDp.toFloat(),
            range = 0f..20f,
            onValueChange = { onSettingsChanged(settings.copy(shadowElevationDp = it.toInt())) }
        )

        ColorPicker(
            label = "Liquid Glass Tint Color",
            selectedColorLong = settings.bgColor,
            onColorSelected = { onSettingsChanged(settings.copy(bgColor = it)) }
        )

        ColorPicker(
            label = "Border Accent Color",
            selectedColorLong = settings.borderColor,
            onColorSelected = { onSettingsChanged(settings.copy(borderColor = it)) }
        )
    }
}

/** Subpage 3: Gesture Shortcuts & Haptics. */
@Composable
private fun GesturesSubpage(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        GestureSelector(
            label = "Single Tap Action",
            selectedAction = settings.gestureTap,
            onActionSelected = { onSettingsChanged(settings.copy(gestureTap = it)) }
        )

        GestureSelector(
            label = "Double Tap Action",
            selectedAction = settings.gestureDoubleTap,
            onActionSelected = { onSettingsChanged(settings.copy(gestureDoubleTap = it)) }
        )

        GestureSelector(
            label = "Long Press Action",
            selectedAction = settings.gestureLongPress,
            onActionSelected = { onSettingsChanged(settings.copy(gestureLongPress = it)) }
        )

        ToggleSetting(
            title = "Haptic Vibration",
            subtitle = "Tactile feedback when interacting with dynamic island",
            checked = settings.hapticOnGesture,
            onCheckedChange = { onSettingsChanged(settings.copy(hapticOnGesture = it)) }
        )
    }
}

/** Subpage 4: Dimensions and Corner Rounding. */
@Composable
private fun DimensionsSubpage(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LabeledSlider(
            label = "Idle Resting Width",
            value = settings.idleWidthDp.toFloat(),
            range = 80f..280f,
            onValueChange = { onSettingsChanged(settings.copy(idleWidthDp = it.toInt(), widthDp = it.toInt())) }
        )

        LabeledSlider(
            label = "Idle Resting Height",
            value = settings.idleHeightDp.toFloat(),
            range = 24f..56f,
            onValueChange = { onSettingsChanged(settings.copy(idleHeightDp = it.toInt(), heightDp = it.toInt())) }
        )

        LabeledSlider(
            label = "Corner Curvature Radius",
            value = settings.cornerRadiusDp.toFloat(),
            range = 8f..32f,
            onValueChange = { onSettingsChanged(settings.copy(cornerRadiusDp = it.toInt())) }
        )
    }
}

/** Subpage 5: System Behaviors & Auto-dismiss timers. */
@Composable
private fun BehaviorsSubpage(
    settings: IslandSettings,
    onSettingsChanged: (IslandSettings) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ToggleSetting(
            title = "Auto-Dismiss Transient Alerts",
            subtitle = "Automatically dismiss battery and ring mode alerts after 3 seconds",
            checked = settings.autoDismissAlerts,
            onCheckedChange = { onSettingsChanged(settings.copy(autoDismissAlerts = it)) }
        )
    }
}
