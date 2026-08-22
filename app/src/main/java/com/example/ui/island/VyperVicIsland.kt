package com.example.ui.island

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.core.IslandStateManager
import com.example.model.GestureType
import com.example.model.IslandSettings
import com.example.model.IslandState
import com.example.model.LiveActivityType
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.AppleRed
import com.example.ui.theme.IOS26ElectricEmerald
import com.example.ui.theme.IOS26PrismaticCyan
import com.example.ui.theme.IOS26PrismaticMagenta
import com.example.ui.theme.IOS26PrismaticViolet

/**
 * Apple iOS 26 Spatial Prismatic Liquid Glass Dynamic Island.
 * Features:
 * - Photonic depth layering with continuous prismatic refraction sheen
 * - Dynamic sub-surface luminous halo reacting to context
 * - Fluid spring morphing geometry
 * - Decoupled circular media satellite island bar
 */
@Composable
fun VyperVicIsland(
    state: IslandState,
    settings: IslandSettings,
    onGestureAction: (GestureType) -> Unit,
    modifier: Modifier = Modifier,
    overrideMediaState: IslandState.MediaPlaying? = null
) {
    val liveMediaState by IslandStateManager.instance.mediaState.collectAsState()
    val mediaState = overrideMediaState ?: liveMediaState

    // Media Satellite Circle Visibility: when enabled and (media is playing OR always show is on)
    val showMediaCircle = settings.mediaCircleEnabled &&
            (mediaState != null || settings.mediaCircleAlwaysShow) &&
            !(state is IslandState.MediaPlaying && state.expanded)

    // Dynamic width target based on active main island state
    val targetWidth = when (state) {
        is IslandState.Idle -> settings.idleWidthDp
        is IslandState.NotificationPreview -> if (state.expanded) 336 else 165
        is IslandState.MediaPlaying -> if (state.expanded) 336 else 265
        is IslandState.IncomingCall -> 295
        is IslandState.ActiveCall -> 255
        is IslandState.DualPill -> 225
        is IslandState.TimerRunning -> 205
        is IslandState.VoiceRecording -> 215
        is IslandState.Alert -> 245
        is IslandState.LiveActivity -> if (state.type == LiveActivityType.NAVIGATION && state.expanded) 336 else 275
    }

    // Dynamic height target based on active main island state
    val targetHeight = when (state) {
        is IslandState.Idle -> settings.idleHeightDp
        is IslandState.NotificationPreview -> if (state.expanded) 148 else 40
        is IslandState.MediaPlaying -> if (state.expanded) 154 else 46
        is IslandState.IncomingCall -> 58
        is IslandState.ActiveCall -> 50
        is IslandState.DualPill -> 40
        is IslandState.TimerRunning -> 42
        is IslandState.VoiceRecording -> 42
        is IslandState.Alert -> 44
        is IslandState.LiveActivity -> if (state.type == LiveActivityType.NAVIGATION && state.expanded) 168 else 48
    }

    val animatedWidth by animateDpAsState(
        targetValue = targetWidth.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ios26_island_morph_width"
    )

    val animatedHeight by animateDpAsState(
        targetValue = targetHeight.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "ios26_island_morph_height"
    )

    val animatedAlpha by animateFloatAsState(
        targetValue = if (state is IslandState.Idle) settings.idleAlpha else settings.glassOpacity,
        animationSpec = tween(durationMillis = 280),
        label = "ios26_island_alpha"
    )

    val animatedCorner by animateDpAsState(
        targetValue = when {
            state is IslandState.NotificationPreview && state.expanded -> 28.dp
            state is IslandState.MediaPlaying && state.expanded -> 28.dp
            state is IslandState.LiveActivity && state.expanded -> 28.dp
            else -> settings.cornerRadiusDp.dp
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ios26_island_corner"
    )

    val islandShape = RoundedCornerShape(animatedCorner)

    // Contextual Ambient Photonic Glow Tint
    val ambientHaloColor = when (state) {
        is IslandState.MediaPlaying -> state.accentColor.copy(alpha = 0.22f)
        is IslandState.IncomingCall, is IslandState.ActiveCall -> AppleGreen.copy(alpha = 0.22f)
        is IslandState.LiveActivity -> AppleBlue.copy(alpha = 0.22f)
        is IslandState.TimerRunning -> AppleOrange.copy(alpha = 0.22f)
        is IslandState.Alert.BatteryCharging -> IOS26ElectricEmerald.copy(alpha = 0.25f)
        is IslandState.Alert.BatteryLow -> AppleRed.copy(alpha = 0.25f)
        is IslandState.VoiceRecording -> AppleRed.copy(alpha = 0.22f)
        else -> Color.Transparent
    }

    // iOS 26 Prismatic Shimmer Specular Animation
    val infiniteTransition = rememberInfiniteTransition(label = "ios26_shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )

    val glassSurfaceColor = Color(settings.bgColor).copy(alpha = settings.glassOpacity)
    val configuredBorderColor = Color(settings.borderColor)

    Row(
        modifier = modifier.wrapContentSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // Satellite Media Circle if positioned on LEFT
        if (settings.mediaCirclePosition == "LEFT") {
            AnimatedVisibility(
                visible = showMediaCircle,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut() + scaleOut(targetScale = 0.85f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MediaCircleSatellite(
                        mediaState = mediaState,
                        settings = settings
                    )
                    Spacer(Modifier.width(settings.mediaCircleSpacingDp.dp))
                }
            }
        }

        // Primary Dynamic Island Spatial Glass Pill
        Box(
            modifier = Modifier
                .width(animatedWidth)
                .height(animatedHeight)
                .alpha(animatedAlpha)
                .shadow(
                    elevation = (settings.shadowElevationDp + 4).dp,
                    shape = islandShape,
                    ambientColor = ambientHaloColor,
                    spotColor = Color.Black.copy(alpha = 0.85f)
                )
                // Sub-surface photonic aura halo
                .drawBehind {
                    if (ambientHaloColor != Color.Transparent) {
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(ambientHaloColor, Color.Transparent),
                                center = center,
                                radius = size.maxDimension * 0.75f
                            ),
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(animatedCorner.toPx(), animatedCorner.toPx())
                        )
                    }
                }
                .clip(islandShape)
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            glassSurfaceColor,
                            Color(0xF506080F)
                        )
                    )
                )
                // iOS 26 Prismatic Refraction Border with Shimmer Light Sweep
                .border(
                    width = settings.borderWidthDp.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            configuredBorderColor.copy(alpha = 0.7f),
                            IOS26PrismaticCyan.copy(alpha = 0.5f),
                            Color.White.copy(alpha = 0.4f),
                            IOS26PrismaticMagenta.copy(alpha = 0.45f),
                            configuredBorderColor.copy(alpha = 0.3f)
                        ),
                        start = Offset(animatedWidth.value * shimmerOffset, 0f),
                        end = Offset(animatedWidth.value * (shimmerOffset + 1f), animatedHeight.value)
                    ),
                    shape = islandShape
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onGestureAction(GestureType.TAP) },
                        onDoubleTap = { onGestureAction(GestureType.DOUBLE_TAP) },
                        onLongPress = { onGestureAction(GestureType.LONG_PRESS) }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = state,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.94f)) togetherWith
                            (fadeOut(animationSpec = tween(160)) + scaleOut(targetScale = 0.94f))
                },
                label = "ios26_island_content_transition"
            ) { currentState ->
                when (currentState) {
                    is IslandState.Idle -> IdleContent(settings)
                    is IslandState.MediaPlaying -> MediaContent(currentState)
                    is IslandState.IncomingCall -> CallContent(currentState)
                    is IslandState.ActiveCall -> ActiveCallContent(currentState)
                    is IslandState.NotificationPreview -> NotifContent(currentState)
                    is IslandState.DualPill -> DualPillContent(currentState)
                    is IslandState.TimerRunning -> TimerContent(currentState)
                    is IslandState.VoiceRecording -> VoiceRecordingContent(currentState)
                    is IslandState.Alert -> AlertContent(currentState)
                    is IslandState.LiveActivity -> LiveActivityContent(currentState)
                }
            }
        }

        // Satellite Media Circle if positioned on RIGHT (Default)
        if (settings.mediaCirclePosition != "LEFT") {
            AnimatedVisibility(
                visible = showMediaCircle,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut() + scaleOut(targetScale = 0.85f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(settings.mediaCircleSpacingDp.dp))
                    MediaCircleSatellite(
                        mediaState = mediaState,
                        settings = settings
                    )
                }
            }
        }
    }
}
