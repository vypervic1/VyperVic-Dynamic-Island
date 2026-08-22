package com.example.ui.island

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.IOS26PrismaticCyan
import kotlin.math.PI
import kotlin.math.sin

/** iOS 26 High-fidelity photonic audio visualizer waveform with gradient glow and fluid phase oscillation. */
@Composable
fun AnimatedWaveform(
    color: Color,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    barCount: Int = 4
) {
    val transition = rememberInfiniteTransition(label = "ios26_waveform")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = if (isPlaying) (2f * PI.toFloat()) else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing)
        ),
        label = "waveform_phase"
    )

    Canvas(modifier = modifier) {
        val totalSpacing = size.width * 0.35f
        val barWidth = (size.width - totalSpacing) / barCount
        val step = size.width / barCount

        for (i in 0 until barCount) {
            val waveHeightFactor = if (isPlaying) {
                (sin(phase + i * 0.95f) * 0.38f + 0.62f).coerceIn(0.2f, 1f)
            } else {
                0.22f
            }
            val barHeight = size.height * waveHeightFactor
            val topOffset = (size.height - barHeight) / 2f

            // Photonic vertical gradient
            val barBrush = Brush.verticalGradient(
                listOf(
                    IOS26PrismaticCyan.copy(alpha = 0.95f),
                    color,
                    color.copy(alpha = 0.7f)
                ),
                startY = topOffset,
                endY = topOffset + barHeight
            )

            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(x = i * step, y = topOffset),
                size = Size(width = barWidth, height = barHeight),
                cornerRadius = CornerRadius(x = barWidth / 2f, y = barWidth / 2f)
            )
        }
    }
}
