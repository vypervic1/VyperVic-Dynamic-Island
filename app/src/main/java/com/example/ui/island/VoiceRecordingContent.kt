package com.example.ui.island

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IslandState
import com.example.ui.theme.AppleRed
import com.example.ui.theme.IOS26RadiantCoral

/** Active microphone recording pill display with recording duration and audio level animation. */
@Composable
fun VoiceRecordingContent(state: IslandState.VoiceRecording) {
    val minutes = state.durationSeconds / 60
    val seconds = state.durationSeconds % 60
    val formattedTime = "%02d:%02d".format(minutes, seconds)

    val infiniteTransition = rememberInfiniteTransition(label = "ios26_rec_pulse")
    val dotAlpha by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Red recording indicator with glowing pulse
        Box(
            modifier = Modifier
                .size(10.dp)
                .shadow(4.dp, CircleShape, ambientColor = AppleRed)
                .clip(CircleShape)
                .background(IOS26RadiantCoral.copy(alpha = dotAlpha))
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = "Rec · $formattedTime",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp
            ),
            color = Color.White
        )

        Spacer(Modifier.width(8.dp))

        AnimatedWaveform(
            color = IOS26RadiantCoral,
            isPlaying = true,
            barCount = 4,
            modifier = Modifier
                .width(20.dp)
                .height(14.dp)
        )
    }
}
