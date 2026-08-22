package com.example.ui.island

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.IslandState
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.IOS26ElectricEmerald
import com.example.ui.theme.IOS26PrismaticCyan
import com.example.ui.theme.IOS26RadiantCoral

/** Renders high-priority transient system alert notifications with fluid Apple iOS 26 spatial glass styling. */
@Composable
fun AlertContent(alert: IslandState.Alert) {
    when (alert) {
        is IslandState.Alert.BatteryCharging -> BatteryChargingAlert(level = alert.level)
        is IslandState.Alert.BatteryLow -> BatteryLowAlert(level = alert.level)
        is IslandState.Alert.SilentModeOn -> SimpleAlertRow(Icons.Default.VolumeOff, "Silent Mode", AppleRed)
        is IslandState.Alert.SilentModeOff -> SimpleAlertRow(Icons.Default.VolumeUp, "Sound On", IOS26PrismaticCyan)
        is IslandState.Alert.VibrateModeOn -> SimpleAlertRow(Icons.Default.Vibration, "Vibrate Mode", AppleOrange)
        is IslandState.Alert.BluetoothConnected -> SimpleAlertRow(Icons.Default.Bluetooth, alert.deviceName, AppleBlue)
        is IslandState.Alert.BluetoothDisconnected -> SimpleAlertRow(Icons.Default.BluetoothDisabled, "Disconnected", AppleRed)
        is IslandState.Alert.FaceIdAuthenticated -> SimpleAlertRow(Icons.Default.Lock, "Unlocked", IOS26ElectricEmerald)
    }
}

/** Fluid animated battery charging pill with lightning surge and spring scale entrance. */
@Composable
fun BatteryChargingAlert(level: Int) {
    val scaleAnim = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f))
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ios26_bolt_glow")
    val boltAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(450, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bolt_alpha"
    )

    val fillFactor = (level / 100f).coerceIn(0.06f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = fillFactor,
        animationSpec = tween(durationMillis = 800, easing = EaseOutBack),
        label = "battery_fill_anim"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .scale(scaleAnim.value)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Battery Cylinder Icon with Dynamic Photonic Level Fill
        Canvas(modifier = Modifier.size(width = 28.dp, height = 15.dp)) {
            // Outer Shell
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset.Zero,
                size = Size(size.width - 3f, size.height),
                cornerRadius = CornerRadius(4.5f),
                style = Stroke(width = 1.8f)
            )
            // Positive Terminal Nodule
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(size.width - 2f, size.height * 0.28f),
                size = Size(2f, size.height * 0.44f),
                cornerRadius = CornerRadius(1.2f)
            )
            // Liquid Green Gradient Fill
            val fillWidth = (size.width - 7f) * animatedFill
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(IOS26ElectricEmerald.copy(alpha = 0.9f), AppleGreen)
                ),
                topLeft = Offset(2.2f, 2.2f),
                size = Size(fillWidth, size.height - 4.4f),
                cornerRadius = CornerRadius(2.8f)
            )
        }

        Spacer(Modifier.width(8.dp))

        // Pulsing Lightning Glyph
        Icon(
            imageVector = Icons.Default.Bolt,
            contentDescription = null,
            tint = IOS26ElectricEmerald.copy(alpha = boltAlpha),
            modifier = Modifier.size(17.dp)
        )

        Spacer(Modifier.width(4.dp))

        Text(
            text = "Charging · $level%",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
    }
}

/** Warning banner for critically low battery level. */
@Composable
fun BatteryLowAlert(level: Int) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .shadow(4.dp, CircleShape, ambientColor = AppleRed)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        listOf(IOS26RadiantCoral, AppleRed)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.BatteryAlert,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Low Battery · $level%",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = IOS26RadiantCoral
        )
    }
}

/** Universal alert row with custom accent color, spatial glass capsule, and spring animation. */
@Composable
private fun SimpleAlertRow(
    icon: ImageVector,
    label: String,
    accentColor: Color
) {
    val scaleAnim = remember { Animatable(0.75f) }
    LaunchedEffect(Unit) {
        scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = 0.6f, stiffness = 450f))
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .scale(scaleAnim.value)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .shadow(4.dp, CircleShape, ambientColor = accentColor)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.25f))
                .border(0.8.dp, accentColor.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White
        )
    }
}
