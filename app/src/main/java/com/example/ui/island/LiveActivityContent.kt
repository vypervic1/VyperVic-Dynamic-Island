package com.example.ui.island

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.IslandStateManager
import com.example.model.IslandState
import com.example.model.LiveActivityType
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleOrange
import com.example.ui.theme.IOS26ElectricEmerald
import com.example.ui.theme.IOS26PrismaticCyan
import com.example.ui.theme.IOS26PrismaticMagenta

/** Apple iOS 26 Spatial Live Activities (Maps Turn-by-Turn, Deliveries, Sports, Flights). */
@Composable
fun LiveActivityContent(state: IslandState.LiveActivity) {
    when (state.type) {
        LiveActivityType.NAVIGATION -> NavigationActivity(state.data, state.expanded)
        LiveActivityType.DELIVERY -> DeliveryActivity(state.data)
        LiveActivityType.SPORTS -> SportsActivity(state.data)
        LiveActivityType.FLIGHT -> FlightActivity(state.data)
    }
}

@Composable
private fun NavigationActivity(data: Map<String, String>, expanded: Boolean) {
    var zoomLevel by remember { mutableFloatStateOf(1f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                IslandStateManager.instance.toggleLiveActivityExpand()
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // Top summary header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .shadow(6.dp, CircleShape, ambientColor = IOS26ElectricEmerald)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            listOf(IOS26ElectricEmerald, AppleGreen)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TurnRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = data["street"] ?: "Turn Right on Elm St",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = (-0.2).sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${data["distance"] ?: "250m"} · ETA ${data["eta"] ?: "4 mins"}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = IOS26ElectricEmerald,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(6.dp))

            if (!expanded) {
                Icon(
                    imageVector = Icons.Default.NearMe,
                    contentDescription = "Maps",
                    tint = IOS26PrismaticCyan,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                IconButton(
                    onClick = {
                        IslandStateManager.instance.toggleLiveActivityExpand()
                    },
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Collapse Map",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Floating Spatial Map Preview
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                // Interactive Vector Holographic Mini Map Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(98.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0C1320))
                        .border(
                            0.8.dp,
                            Brush.horizontalGradient(
                                listOf(
                                    IOS26PrismaticCyan.copy(alpha = 0.5f),
                                    Color.White.copy(alpha = 0.2f),
                                    IOS26PrismaticMagenta.copy(alpha = 0.4f)
                                )
                            ),
                            RoundedCornerShape(14.dp)
                        )
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Grid Road Network
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(0f, h * 0.32f),
                            end = Offset(w, h * 0.32f),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(0f, h * 0.68f),
                            end = Offset(w, h * 0.68f),
                            strokeWidth = 3f
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.12f),
                            start = Offset(w * 0.42f, 0f),
                            end = Offset(w * 0.42f, h),
                            strokeWidth = 3f
                        )

                        // Active Glowing Route Polyline
                        val routePath = Path().apply {
                            moveTo(w * 0.15f, h * 0.68f)
                            lineTo(w * 0.42f, h * 0.68f)
                            lineTo(w * 0.42f, h * 0.24f)
                            lineTo(w * 0.88f, h * 0.24f)
                        }
                        drawPath(
                            path = routePath,
                            brush = Brush.linearGradient(
                                listOf(IOS26PrismaticCyan, AppleBlue)
                            ),
                            style = Stroke(width = 6.5f * zoomLevel, cap = StrokeCap.Round)
                        )

                        // User Location Marker Beacon
                        drawCircle(
                            color = IOS26ElectricEmerald.copy(alpha = 0.35f),
                            radius = 12f,
                            center = Offset(w * 0.42f, h * 0.68f)
                        )
                        drawCircle(
                            color = IOS26ElectricEmerald,
                            radius = 6f,
                            center = Offset(w * 0.42f, h * 0.68f)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 2.5f,
                            center = Offset(w * 0.42f, h * 0.68f)
                        )
                    }

                    // Map Overlay Controls (Zoom & Speed Limit)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Speed limit pod
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, Color.Red, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "45",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = Color.Black
                                )
                            )
                        }

                        // Spatial zoom in / out pods
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        ) {
                            IconButton(
                                onClick = { zoomLevel = (zoomLevel - 0.2f).coerceAtLeast(0.6f) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                            IconButton(
                                onClick = { zoomLevel = (zoomLevel + 0.2f).coerceAtMost(1.8f) },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryActivity(data: Map<String, String>) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .shadow(4.dp, CircleShape, ambientColor = AppleOrange)
                .clip(CircleShape)
                .background(AppleOrange),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeliveryDining,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = data["restaurant"] ?: "Courier on the way",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = data["eta"] ?: "Arriving in 8 mins",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                color = AppleOrange,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SportsActivity(data: Map<String, String>) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(IOS26ElectricEmerald.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SportsSoccer,
                contentDescription = null,
                tint = IOS26ElectricEmerald,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${data["homeTeam"] ?: "ARS"} ${data["score"] ?: "2 - 1"} ${data["awayTeam"] ?: "CHE"} · ${data["time"] ?: "78'"}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
            color = Color.White
        )
    }
}

@Composable
private fun FlightActivity(data: Map<String, String>) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AppleBlue.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Flight,
                contentDescription = null,
                tint = IOS26PrismaticCyan,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${data["flight"] ?: "BA 249"} · On Time",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = "Gate ${data["gate"] ?: "B14"} · Departs ${data["time"] ?: "14:30"}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1
            )
        }
    }
}
