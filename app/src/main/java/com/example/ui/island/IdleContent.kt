package com.example.ui.island

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.IslandSettings
import com.example.ui.theme.IOS26PrismaticCyan

/** Apple iOS 26 Resting idle pill state with micro optical lens and low-power ambient indicator. */
@Composable
fun IdleContent(settings: IslandSettings) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            // Left micro optical sensor nodule
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0F131C))
                    .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            )
            // Right ambient glass photonic indicator
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(IOS26PrismaticCyan.copy(alpha = 0.45f))
                    .border(0.5.dp, IOS26PrismaticCyan.copy(alpha = 0.6f), CircleShape)
            )
        }
    }
}
