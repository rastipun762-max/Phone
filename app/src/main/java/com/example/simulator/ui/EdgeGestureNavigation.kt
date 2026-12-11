package com.example.simulator.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.VirtualAppDescriptor
import com.example.simulator.model.VirtualAppId
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.ProEduSky
import kotlin.math.abs
import kotlin.math.roundToInt

enum class GestureSwitchDirection {
    TO_OLDER_RECENT,
    TO_NEWER_RECENT
}

enum class BottomSwipeOutcome {
    CANCEL,
    HOME,
    RECENTS,
    OPEN_DRAWER
}

enum class ActiveEdgeSide {
    LEFT,
    RIGHT
}

object EdgeGesturePolicy {
    fun resolveHorizontalSwitchTarget(
        activeAppId: VirtualAppId?,
        recentApps: List<VirtualAppId>,
        direction: GestureSwitchDirection
    ): VirtualAppId? {
        if (recentApps.isEmpty()) return null
        return when (direction) {
            GestureSwitchDirection.TO_OLDER_RECENT -> {
                if (activeAppId == null) {
                    recentApps.firstOrNull()
                } else {
                    val index = recentApps.indexOf(activeAppId)
                    if (index == -1) {
                        recentApps.firstOrNull()
                    } else if (index + 1 < recentApps.size) {
                        recentApps[index + 1]
                    } else {
                        null
                    }
                }
            }

            GestureSwitchDirection.TO_NEWER_RECENT -> {
                if (activeAppId == null) {
                    null
                } else {
                    val index = recentApps.indexOf(activeAppId)
                    if (index > 0) {
                        recentApps[index - 1]
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun resolveBottomSwipeOutcome(
        dragUpPx: Float,
        velocityY: Float,
        heldInRecentsZone: Boolean,
        hasForegroundLayer: Boolean,
        hasRecentApps: Boolean,
        homeThresholdPx: Float,
        recentsThresholdPx: Float,
        flingVelocityThreshold: Float
    ): BottomSwipeOutcome {
        val upward = dragUpPx.coerceAtLeast(0f)
        if (!hasForegroundLayer) {
            return when {
                heldInRecentsZone && hasRecentApps && upward >= recentsThresholdPx -> BottomSwipeOutcome.RECENTS
                upward >= recentsThresholdPx || velocityY <= -flingVelocityThreshold -> BottomSwipeOutcome.OPEN_DRAWER
                else -> BottomSwipeOutcome.CANCEL
            }
        }
        return when {
            heldInRecentsZone && upward >= recentsThresholdPx -> BottomSwipeOutcome.RECENTS
            upward >= homeThresholdPx || velocityY <= -flingVelocityThreshold -> BottomSwipeOutcome.HOME
            upward >= recentsThresholdPx -> BottomSwipeOutcome.RECENTS
            else -> BottomSwipeOutcome.CANCEL
        }
    }
}

@Composable
fun EdgeBackIndicatorBubble(
    side: ActiveEdgeSide,
    progress: Float,
    isReady: Boolean,
    verticalBiasPx: Float,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val bubbleScale by animateFloatAsState(
        targetValue = if (isReady) 1.08f else 0.85f + 0.15f * clamped,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "edge_back_scale"
    )
    val pillWidth = (18f + 30f * clamped).dp
    val cornerShape = if (side == ActiveEdgeSide.LEFT) {
        RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp)
    } else {
        RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp)
    }

    Box(
        modifier = modifier
            .offset { IntOffset(0, verticalBiasPx.roundToInt()) }
            .alpha((clamped * 1.4f).coerceIn(0f, 1f))
            .scale(bubbleScale)
            .testTag("edge_back_indicator_${side.name.lowercase()}")
    ) {
        Surface(
            color = if (isReady) MaterialTheme.colorScheme.primary else BezelInnerObsidian.copy(alpha = 0.88f),
            contentColor = if (isReady) MaterialTheme.colorScheme.onPrimary else Color.White,
            shape = cornerShape,
            shadowElevation = 8.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (isReady) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f)
            ),
            modifier = Modifier
                .width(pillWidth)
                .height(54.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back gesture",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AdjacentRecentPreviewCard(
    targetAppId: VirtualAppId?,
    fromLeftSide: Boolean,
    dragProgress: Float,
    viewportWidthPx: Float,
    isDarkDisplay: Boolean,
    modifier: Modifier = Modifier
) {
    val progress = dragProgress.coerceIn(0f, 1f)
    if (progress <= 0.01f) return

    val descriptor: VirtualAppDescriptor? = targetAppId?.let { AppCatalog.byId(it) }
    val slideOffsetPx = if (fromLeftSide) {
        -viewportWidthPx * (1f - progress) * 0.92f
    } else {
        viewportWidthPx * (1f - progress) * 0.92f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = slideOffsetPx
                val s = 0.92f + 0.08f * progress
                scaleX = s
                scaleY = s
                alpha = (0.35f + 0.65f * progress).coerceIn(0f, 1f)
            }
            .padding(6.dp)
            .shadow(14.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isDarkDisplay) Color(0xFF141923) else Color(0xFFF6F8FC)
            )
            .testTag("adjacent_recent_preview_card"),
        contentAlignment = Alignment.Center
    ) {
        if (descriptor != null) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    descriptor.accentColor,
                                    descriptor.accentColor.copy(alpha = 0.78f)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = descriptor.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = descriptor.name,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = descriptor.category.label,
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = descriptor.accentColor.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = descriptor.icon,
                                contentDescription = descriptor.name,
                                tint = descriptor.accentColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = descriptor.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isDarkDisplay) Color.White else Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = descriptor.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isDarkDisplay) Color.White.copy(alpha = 0.7f) else Color(0xFF4B5563),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = ProEduSky.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ProEduSky.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (progress >= 0.35f) "Release to switch" else "Keep dragging to switch",
                            color = ProEduSky,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = ProEduSky.copy(alpha = 0.7f),
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = "Edge of Recent Apps",
                    color = if (isDarkDisplay) Color.White else Color(0xFF111827),
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Swipe up to view all or launch apps from Home",
                    color = if (isDarkDisplay) Color.White.copy(alpha = 0.65f) else Color(0xFF4B5563),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun BottomGestureHintPill(
    visible: Boolean,
    outcome: BottomSwipeOutcome,
    horizontalTargetAppId: VirtualAppId?,
    isHorizontalMode: Boolean,
    isHorizontalReady: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.88f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        val (icon, label, tint) = when {
            isHorizontalMode && horizontalTargetAppId != null -> {
                val app = AppCatalog.byId(horizontalTargetAppId)
                Triple(
                    app.icon,
                    if (isHorizontalReady) "Switch to ${app.name}" else "Drag to ${app.name}",
                    app.accentColor
                )
            }
            isHorizontalMode -> {
                Triple(Icons.Rounded.SwapHoriz, "No more recent apps", Color(0xFF94A3B8))
            }
            outcome == BottomSwipeOutcome.RECENTS -> {
                Triple(Icons.Rounded.ViewCarousel, "Release for Recent Apps", ProEduSky)
            }
            outcome == BottomSwipeOutcome.HOME -> {
                Triple(Icons.Rounded.Home, "Release to Go Home", Color(0xFF10B981))
            }
            outcome == BottomSwipeOutcome.OPEN_DRAWER -> {
                Triple(Icons.Rounded.Apps, "Release for Apps Drawer", ProEduSky)
            }
            else -> {
                Triple(Icons.Rounded.Home, "Swipe up for Home • Hold for Recents", Color.White)
            }
        }

        Surface(
            color = BezelInnerObsidian.copy(alpha = 0.92f),
            shape = CircleShape,
            border = BorderStroke(1.dp, tint.copy(alpha = 0.5f)),
            shadowElevation = 8.dp,
            modifier = Modifier.testTag("bottom_gesture_hint_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

fun dragDistanceToScale(upwardProgress: Float): Float =
    1f - (0.24f * upwardProgress.coerceIn(0f, 1f))

fun dragDistanceToCornerDp(upwardProgress: Float): Float =
    28f * upwardProgress.coerceIn(0f, 1f)

fun horizontalDragToProgress(dragXPx: Float, containerWidthPx: Float): Float {
    val safeWidth = containerWidthPx.coerceAtLeast(1f)
    return (abs(dragXPx) / (safeWidth * 0.55f)).coerceIn(0f, 1f)
}
