package com.example.ui.island

import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.IslandStateManager
import com.example.model.IslandState
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.IOS26PrismaticCyan
import com.example.ui.theme.IOS26PrismaticMagenta
import com.example.util.IslandLogger
import kotlin.math.roundToInt

/**
 * Apple iOS 26 Spatial Notification presentation.
 * Defaults to displaying only the natural app icon in the dynamic island.
 * Tapping enlarges to the rich spatial glass preview with a collapse button, quick-reply capsule, and swipe dismissal.
 */
@Composable
fun NotifContent(state: IslandState.NotificationPreview) {
    if (!state.expanded) {
        // Collapsed Island Mode: App Icon on the left
        CollapsedNotifIcon(state)
    } else {
        // Enlarged Island Mode: Spatial Glass Preview with reply & collapse button
        ExpandedNotifPreview(state)
    }
}

/** Collapsed Icon Island showing the app icon on the left in natural full color. */
@Composable
fun CollapsedNotifIcon(state: IslandState.NotificationPreview) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                IslandStateManager.instance.toggleNotificationExpand(state.notificationKey)
            }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        if (state.appIcon != null) {
            Image(
                bitmap = state.appIcon.asImageBitmap(),
                contentDescription = state.appName,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .border(0.8.dp, Color.White.copy(alpha = 0.4f), CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AppleBlue.copy(alpha = 0.25f))
                    .border(0.8.dp, AppleBlue.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = AppleBlue,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Text(
            text = state.appName,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.95f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Enlarged spatial liquid glass preview card with interactive reply, collapse button, and swipe dismissal. */
@Composable
fun ExpandedNotifPreview(state: IslandState.NotificationPreview) {
    var replyText by remember { mutableStateOf("") }
    var offsetX by remember { mutableFloatStateOf(0f) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(offsetX.roundToInt(), 0) }
            .pointerInput(state.notificationKey) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(offsetX) > 90f) {
                            IslandStateManager.instance.dismissNotification(state.notificationKey)
                        }
                        offsetX = 0f
                    },
                    onDragCancel = { offsetX = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        offsetX += dragAmount
                    }
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row: App Icon + Sender + App Badge + Collapse button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (state.appIcon != null) {
                    Image(
                        bitmap = state.appIcon.asImageBitmap(),
                        contentDescription = state.appName,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(AppleBlue.copy(alpha = 0.3f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = AppleBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.width(9.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.senderName,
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
                        text = state.appName,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                        color = Color.White.copy(alpha = 0.6f),
                        maxLines = 1
                    )
                }

                // Dedicated Spatial Glass Collapse Button
                IconButton(
                    onClick = {
                        IslandStateManager.instance.collapseNotification()
                    },
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Collapse",
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Message Body with high contrast and readable typography
            Text(
                text = state.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = Color.White.copy(alpha = 0.95f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(vertical = 3.dp)
            )

            // Spatial Quick Reply Field (if available)
            if (state.replyAction != null && state.replyPendingIntent != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .border(
                            0.6.dp,
                            Brush.horizontalGradient(
                                listOf(
                                    IOS26PrismaticCyan.copy(alpha = 0.35f),
                                    Color.White.copy(alpha = 0.15f),
                                    IOS26PrismaticMagenta.copy(alpha = 0.25f)
                                )
                            ),
                            RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        modifier = Modifier.weight(1f),
                        textStyle = LocalTextStyle.current.copy(
                            color = Color.White,
                            fontSize = 12.sp
                        ),
                        cursorBrush = SolidColor(AppleBlue),
                        decorationBox = { innerTextField ->
                            if (replyText.isEmpty()) {
                                Text(
                                    text = "Reply to ${state.senderName}...",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = Color.White.copy(alpha = 0.45f)
                                )
                            }
                            innerTextField()
                        }
                    )

                    IconButton(
                        onClick = {
                            if (replyText.isNotBlank()) {
                                sendInlineReply(context, state, replyText)
                                replyText = ""
                                IslandStateManager.instance.dismissNotification(state.notificationKey)
                            }
                        },
                        modifier = Modifier
                            .size(24.dp)
                            .shadow(4.dp, CircleShape, ambientColor = AppleBlue)
                            .clip(CircleShape)
                            .background(AppleBlue)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send Reply",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Dispatches the inline reply via PendingIntent. */
private fun sendInlineReply(
    context: Context,
    state: IslandState.NotificationPreview,
    text: String
) {
    try {
        val replyAction = state.replyAction ?: return
        val pendingIntent = state.replyPendingIntent ?: return

        val intent = Intent()
        val bundle = Bundle()
        bundle.putCharSequence(replyAction.resultKey, text)
        RemoteInput.addResultsToIntent(arrayOf(replyAction), intent, bundle)

        pendingIntent.send(context, 0, intent)
    } catch (e: Exception) {
        IslandLogger.e("NotifContent", "Failed sending quick reply", e)
    }
}

/** Micro notification icon pod for dual-pill arrangements with iOS 26 styling. */
@Composable
fun MiniNotifContent(state: IslandState.NotificationPreview) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                IslandStateManager.instance.toggleNotificationExpand(state.notificationKey)
            },
        contentAlignment = Alignment.Center
    ) {
        if (state.appIcon != null) {
            Image(
                bitmap = state.appIcon.asImageBitmap(),
                contentDescription = state.appName,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
            )
        } else {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = AppleBlue,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
