package com.example.ui.island

import android.media.session.MediaController
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.IslandStateManager
import com.example.model.IslandSettings
import com.example.model.IslandState
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.IOS26ElectricEmerald
import com.example.ui.theme.IOS26PrismaticCyan
import com.example.ui.theme.IOS26PrismaticMagenta
import com.example.ui.theme.ios26PrismaticBorderBrush

/**
 * Apple iOS 26 Dedicated Circular Media Satellite Island.
 * Sits independently beside the main dynamic island and displays live media playback.
 * Tapping triggers the enlarged media player preview in the main Dynamic Island.
 */
@Composable
fun MediaCircleSatellite(
    mediaState: IslandState.MediaPlaying?,
    settings: IslandSettings,
    modifier: Modifier = Modifier
) {
    val isPlaying = mediaState?.isPlaying == true
    val accentColor = mediaState?.accentColor ?: AppleBlue
    val sizeDp = settings.mediaCircleSizeDp.dp

    // Spinning holographic vinyl animation while audio is actively playing
    val infiniteTransition = rememberInfiniteTransition(label = "ios26_satellite_vinyl")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_rot"
    )

    // Photonic rim pulse
    val rimPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rim_pulse"
    )

    Box(
        modifier = modifier
            .size(sizeDp)
            .shadow(
                elevation = 8.dp,
                shape = CircleShape,
                ambientColor = accentColor.copy(alpha = 0.4f),
                spotColor = Color.Black.copy(alpha = 0.85f)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    listOf(
                        Color(0xF00A0C14),
                        Color(0xFF020306)
                    )
                )
            )
            .border(
                width = settings.borderWidthDp.dp,
                brush = Brush.sweepGradient(
                    listOf(
                        accentColor.copy(alpha = rimPulse),
                        IOS26PrismaticCyan.copy(alpha = 0.6f),
                        Color.White.copy(alpha = 0.4f),
                        IOS26PrismaticMagenta.copy(alpha = 0.5f),
                        accentColor.copy(alpha = rimPulse)
                    )
                ),
                shape = CircleShape
            )
            .clickable {
                IslandStateManager.instance.toggleMediaExpandedInMain()
            },
        contentAlignment = Alignment.Center
    ) {
        if (mediaState?.albumArt != null) {
            Image(
                bitmap = mediaState.albumArt.asImageBitmap(),
                contentDescription = "Media Artwork",
                modifier = Modifier
                    .fillMaxSize()
                    .rotate(if (isPlaying) rotation else 0f),
                contentScale = ContentScale.Crop
            )
            // Center spatial holographic spindle nodule
            Box(
                modifier = Modifier
                    .size(sizeDp * 0.28f)
                    .clip(CircleShape)
                    .background(Color(0xFF030408))
                    .border(0.6.dp, IOS26PrismaticCyan.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(sizeDp * 0.1f)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        } else {
            // Animated multi-band mini waveform or music icon
            if (isPlaying && settings.mediaCircleShowMiniWave) {
                AnimatedWaveform(
                    color = accentColor,
                    isPlaying = true,
                    barCount = 4,
                    modifier = Modifier
                        .width(sizeDp * 0.48f)
                        .height(sizeDp * 0.36f)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = "Media Playing",
                    tint = accentColor,
                    modifier = Modifier.size(sizeDp * 0.48f)
                )
            }
        }
    }
}

/**
 * Apple iOS 26 Spatial Enlarged Media Master Player.
 * Features:
 * - Floating photonic album art thumbnail with ambient shadow
 * - Sleek SF Pro Spatial typography
 * - Multi-band photonic visualizer
 * - Glassmorphic seekbar with glowing thumb and timestamps
 * - Floating spatial transport control pods (Rewind, Prev, Play/Pause, Next, Forward, Spotify Like)
 * - Frosted collapse glass capsule
 */
@Composable
fun MediaContent(state: IslandState.MediaPlaying) {
    val context = LocalContext.current
    val controller = remember(state.sessionToken) {
        state.sessionToken?.let { token ->
            try {
                MediaController(context, token)
            } catch (_: Exception) {
                null
            }
        }
    }

    var liked by remember { mutableStateOf(false) }
    var sliderPos by remember(state.progress) { mutableFloatStateOf(state.progress) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Header: Floating Album Art + Track Info + Photonic Waveform + Collapse Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Floating spatial album artwork pod
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(6.dp, RoundedCornerShape(12.dp), ambientColor = state.accentColor.copy(alpha = 0.5f))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF141620))
                    .border(1.dp, ios26PrismaticBorderBrush(state.accentColor), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (state.albumArt != null) {
                    Image(
                        bitmap = state.albumArt.asImageBitmap(),
                        contentDescription = "Album Artwork",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = state.accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            // Track Title & Artist
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.trackTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        letterSpacing = (-0.2).sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (state.artist.isNotBlank()) state.artist else "Spatial Audio",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = Color.White.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.width(6.dp))

            // Live Photonic Waveform Visualizer
            AnimatedWaveform(
                color = state.accentColor,
                isPlaying = state.isPlaying,
                barCount = 5,
                modifier = Modifier
                    .width(22.dp)
                    .height(18.dp)
            )

            Spacer(Modifier.width(6.dp))

            // Frosted Spatial Collapse Glass Capsule
            IconButton(
                onClick = {
                    IslandStateManager.instance.collapseMediaInMain()
                },
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .border(0.6.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Collapse Media",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        // Middle: Interactive Track Scrub Slider & Spatial Timestamps
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = sliderPos,
                onValueChange = { pos ->
                    sliderPos = pos
                    try {
                        if (state.duration > 0) {
                            controller?.transportControls?.seekTo((pos * state.duration).toLong())
                        }
                    } catch (_: Exception) {}
                },
                colors = SliderDefaults.colors(
                    thumbColor = state.accentColor,
                    activeTrackColor = state.accentColor,
                    inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val currentSecs = ((sliderPos * state.duration).toLong() / 1000L).coerceAtLeast(0L)
                val totalSecs = (state.duration / 1000L).coerceAtLeast(0L)
                Text(
                    text = String.format("%d:%02d", currentSecs / 60, currentSecs % 60),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.55f)
                )
                Text(
                    text = if (totalSecs > 0) String.format("%d:%02d", totalSecs / 60, totalSecs % 60) else "--:--",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.55f)
                )
            }
        }

        // Bottom Controls: Rewind, Prev, Master Illuminated Play/Pause, Next, Forward, Spotify Like
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rewind 10s Pod
            IconButton(
                onClick = {
                    try {
                        val curr = controller?.playbackState?.position ?: 0L
                        controller?.transportControls?.seekTo((curr - 10000L).coerceAtLeast(0L))
                    } catch (_: Exception) {}
                },
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Icon(
                    imageVector = Icons.Default.FastRewind,
                    contentDescription = "Rewind 10s",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }

            // Previous Track Pod
            IconButton(
                onClick = {
                    try {
                        controller?.transportControls?.skipToPrevious()
                    } catch (_: Exception) {}
                },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous Track",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Master Spatial Illuminated Play / Pause Pod
            IconButton(
                onClick = {
                    try {
                        if (state.isPlaying) controller?.transportControls?.pause() else controller?.transportControls?.play()
                    } catch (_: Exception) {}
                },
                modifier = Modifier
                    .size(42.dp)
                    .shadow(8.dp, CircleShape, ambientColor = state.accentColor)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            listOf(
                                state.accentColor,
                                state.accentColor.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
            ) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Toggle Playback",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Next Track Pod
            IconButton(
                onClick = {
                    try {
                        controller?.transportControls?.skipToNext()
                    } catch (_: Exception) {}
                },
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next Track",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Fast Forward 10s Pod
            IconButton(
                onClick = {
                    try {
                        val curr = controller?.playbackState?.position ?: 0L
                        val maxDur = state.duration
                        val target = if (maxDur > 0) (curr + 10000L).coerceAtMost(maxDur) else curr + 10000L
                        controller?.transportControls?.seekTo(target)
                    } catch (_: Exception) {}
                },
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            ) {
                Icon(
                    imageVector = Icons.Default.FastForward,
                    contentDescription = "Fast Forward 10s",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(17.dp)
                )
            }

            // Optional Spotify Spatial Like Button
            if (state.isSpotify) {
                IconButton(
                    onClick = {
                        liked = !liked
                        try {
                            controller?.sendCommand("com.spotify.TOGGLE_LIKE", null, null)
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (liked) IOS26ElectricEmerald.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                ) {
                    Icon(
                        imageVector = if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Spotify Like",
                        tint = if (liked) IOS26ElectricEmerald else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/** Compact mini media view for dual-pill arrangements with iOS 26 styling. */
@Composable
fun MiniMediaContent(state: IslandState.MediaPlaying) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                IslandStateManager.instance.toggleMediaExpandedInMain()
            }
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF1C1E26)),
            contentAlignment = Alignment.Center
        ) {
            if (state.albumArt != null) {
                Image(
                    bitmap = state.albumArt.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = state.accentColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
        Spacer(Modifier.width(5.dp))
        Text(
            text = state.trackTitle,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        AnimatedWaveform(
            color = state.accentColor,
            isPlaying = state.isPlaying,
            barCount = 3,
            modifier = Modifier
                .width(14.dp)
                .height(10.dp)
        )
    }
}
