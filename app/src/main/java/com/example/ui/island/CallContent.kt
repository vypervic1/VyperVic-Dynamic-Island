package com.example.ui.island

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.IslandStateManager
import com.example.model.IslandState
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.IOS26ElectricEmerald
import com.example.ui.theme.IOS26RadiantCoral

/** Formats elapsed seconds into mm:ss or hh:mm:ss. */
private fun formatDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}

/** Apple iOS 26 Spatial CallKit Incoming telephone ringing glass presentation. */
@Composable
fun CallContent(state: IslandState.IncomingCall) {
    val infiniteTransition = rememberInfiniteTransition(label = "ios26_call_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Pulsing Spatial Green Phone Avatar Pod
        Box(
            modifier = Modifier
                .size(36.dp)
                .shadow(8.dp, CircleShape, ambientColor = IOS26ElectricEmerald)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        listOf(
                            IOS26ElectricEmerald.copy(alpha = pulseAlpha),
                            AppleGreen
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        // Caller Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = state.callerName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(IOS26ElectricEmerald)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (state.callerNumber.isNotBlank()) state.callerNumber else "Incoming Spatial Call",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                    color = IOS26ElectricEmerald,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        // Decline Button Pod (Spatial Crimson)
        IconButton(
            onClick = {
                IslandStateManager.instance.setCall(null)
            },
            modifier = Modifier
                .size(34.dp)
                .shadow(6.dp, CircleShape, ambientColor = AppleRed)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        listOf(IOS26RadiantCoral, AppleRed)
                    )
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.CallEnd,
                contentDescription = "Decline Call",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        // Accept Button Pod (Spatial Emerald)
        IconButton(
            onClick = {
                IslandStateManager.instance.setCall(
                    IslandState.ActiveCall(
                        callerName = state.callerName,
                        durationSeconds = 0L,
                        isMuted = false,
                        callerNumber = state.callerNumber
                    )
                )
            },
            modifier = Modifier
                .size(34.dp)
                .shadow(6.dp, CircleShape, ambientColor = AppleGreen)
                .clip(CircleShape)
                .background(
                    brush = Brush.radialGradient(
                        listOf(IOS26ElectricEmerald, AppleGreen)
                    )
                )
                .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Accept Call",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/** Connected ongoing spatial telephone call display with real-time duration and mute control. */
@Composable
fun ActiveCallContent(state: IslandState.ActiveCall) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Glowing Call Pill Pod
        Box(
            modifier = Modifier
                .size(32.dp)
                .shadow(6.dp, CircleShape, ambientColor = IOS26ElectricEmerald)
                .clip(CircleShape)
                .background(IOS26ElectricEmerald)
                .border(0.8.dp, Color.White.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        // Caller name and live monospace timer count
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = state.callerName,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    letterSpacing = (-0.2).sp
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDuration(state.durationSeconds),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    ),
                    color = IOS26ElectricEmerald
                )
                if (state.isMuted) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "• Muted",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = AppleOrange
                    )
                }
            }
        }

        // Mute Microphone Toggle Pod
        IconButton(
            onClick = {
                IslandStateManager.instance.toggleCallMute(context)
            },
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (state.isMuted) AppleOrange else Color.White.copy(alpha = 0.12f))
                .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
        ) {
            Icon(
                imageVector = if (state.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                contentDescription = if (state.isMuted) "Unmute Mic" else "Mute Mic",
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        // End Call Pod
        IconButton(
            onClick = {
                IslandStateManager.instance.setCall(null)
            },
            modifier = Modifier
                .size(32.dp)
                .shadow(4.dp, CircleShape, ambientColor = AppleRed)
                .clip(CircleShape)
                .background(AppleRed)
        ) {
            Icon(
                imageVector = Icons.Default.CallEnd,
                contentDescription = "End Call",
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

/** Compact call pill for dual layouts. */
@Composable
fun MiniCallContent(state: IslandState.ActiveCall) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Call,
            contentDescription = null,
            tint = IOS26ElectricEmerald,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = formatDuration(state.durationSeconds),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace),
            color = IOS26ElectricEmerald,
            maxLines = 1
        )
    }
}
