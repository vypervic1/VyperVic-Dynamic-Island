package com.example.ui.island

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.IslandState
import com.example.ui.theme.AppleCardGlassDark
import com.example.ui.theme.AppleGlassBorder

/**
 * Apple iOS 26 Dual spatial pill layout accommodating two concurrent notification icons (or calls).
 * Left = newest notification (Slot 0)
 * Right = older notification (Slot 1)
 * Tapping either icon enlarges that specific notification.
 */
@Composable
fun DualPillContent(state: IslandState.DualPill) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Pill: Newest Notification
        Box(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(AppleCardGlassDark)
                .border(0.8.dp, AppleGlassBorder, RoundedCornerShape(17.dp)),
            contentAlignment = Alignment.Center
        ) {
            when (val primary = state.primary) {
                is IslandState.NotificationPreview -> MiniNotifContent(primary)
                is IslandState.MediaPlaying -> MiniMediaContent(primary)
                is IslandState.ActiveCall -> MiniCallContent(primary)
                else -> {}
            }
        }

        Spacer(Modifier.width(8.dp))

        // Right Pill: Older Notification
        Box(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(AppleCardGlassDark)
                .border(0.8.dp, AppleGlassBorder, RoundedCornerShape(17.dp)),
            contentAlignment = Alignment.Center
        ) {
            when (val secondary = state.secondary) {
                is IslandState.NotificationPreview -> MiniNotifContent(secondary)
                is IslandState.MediaPlaying -> MiniMediaContent(secondary)
                is IslandState.ActiveCall -> MiniCallContent(secondary)
                else -> {}
            }
        }
    }
}
