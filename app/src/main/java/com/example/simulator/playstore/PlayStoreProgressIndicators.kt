package com.example.simulator.playstore

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.VirtualAppId
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduCyan
import com.example.ui.theme.StatusChargingTeal
import com.example.ui.theme.StatusOnlineGreen

@Composable
fun AnimatedAppIconWithProgressRing(
    icon: ImageVector,
    accentColor: Color,
    task: AppInstallProgress?,
    justCompleted: Boolean,
    size: Dp = 48.dp,
    iconRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val isTaskActive = task != null
    val iconScale by animateFloatAsState(
        targetValue = if (isTaskActive) 0.72f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "play_icon_scale"
    )
    val animatedSweep by animateFloatAsState(
        targetValue = (task?.progress ?: 0f).coerceIn(0f, 1f) * 360f,
        animationSpec = tween(durationMillis = 110, easing = LinearEasing),
        label = "play_ring_sweep"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "play_ring_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "play_ring_angle"
    )

    val ringColor by animateColorAsState(
        targetValue = when (task?.phase) {
            AppInstallPhase.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
            AppInstallPhase.DOWNLOADING -> MaterialTheme.colorScheme.primary
            AppInstallPhase.VERIFYING -> StatusChargingTeal
            AppInstallPhase.INSTALLING -> AppIconEmerald
            null -> Color.Transparent
        },
        label = "play_ring_color"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (task != null) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val strokeWidth = 3.dp.toPx()
                val inset = strokeWidth / 2f
                val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
                val topLeft = Offset(inset, inset)

                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                if (task.phase == AppInstallPhase.DOWNLOADING) {
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = animatedSweep.coerceAtLeast(10f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                } else {
                    val sweep = when (task.phase) {
                        AppInstallPhase.PENDING -> 95f
                        AppInstallPhase.VERIFYING -> 160f
                        AppInstallPhase.INSTALLING -> 230f
                        AppInstallPhase.DOWNLOADING -> 360f
                    }
                    drawArc(
                        color = ringColor,
                        startAngle = spinAngle - 90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .size(size)
                .scale(iconScale)
                .clip(RoundedCornerShape(iconRadius))
                .background(accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f)
            )
        }

        if (justCompleted && task == null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Installed",
                    tint = StatusOnlineGreen,
                    modifier = Modifier.padding(1.dp)
                )
            }
        }
    }
}

@Composable
fun AnimatedInstallStatusSection(
    appId: VirtualAppId,
    task: AppInstallProgress?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = task != null,
        enter = expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier
    ) {
        if (task != null) {
            val phaseColor = when (task.phase) {
                AppInstallPhase.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                AppInstallPhase.DOWNLOADING -> MaterialTheme.colorScheme.primary
                AppInstallPhase.VERIFYING -> StatusChargingTeal
                AppInstallPhase.INSTALLING -> AppIconEmerald
            }
            val phaseIcon = when (task.phase) {
                AppInstallPhase.PENDING -> Icons.Rounded.Schedule
                AppInstallPhase.DOWNLOADING -> Icons.Rounded.Downloading
                AppInstallPhase.VERIFYING -> Icons.Rounded.VerifiedUser
                AppInstallPhase.INSTALLING -> Icons.Rounded.InstallMobile
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .testTag("play_install_status_${appId.name.lowercase()}"),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = phaseIcon,
                        contentDescription = null,
                        tint = phaseColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = task.statusSummary(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = phaseColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (task.isIndeterminate) {
                    LinearProgressIndicator(
                        color = phaseColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .testTag("play_progress_bar_${appId.name.lowercase()}")
                    )
                } else {
                    AnimatedDownloadShimmerBar(
                        progress = task.progress,
                        modifier = Modifier.testTag("play_progress_bar_${appId.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedDownloadShimmerBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.03f, 1f),
        animationSpec = tween(durationMillis = 100, easing = LinearEasing),
        label = "play_download_bar_progress"
    )
    val shimmerTransition = rememberInfiniteTransition(label = "play_download_shimmer")
    val shimmerFraction by shimmerTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "play_shimmer_offset"
    )

    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(track)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(primary, ProEduCyan, AppIconEmerald)
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val barW = this.size.width
                if (barW > 4f) {
                    val beamCenter = barW * shimmerFraction
                    val beamW = (barW * 0.28f).coerceAtLeast(18f)
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.48f),
                                Color.Transparent
                            ),
                            startX = beamCenter - beamW,
                            endX = beamCenter + beamW
                        ),
                        size = this.size
                    )
                }
            }
        }
    }
}

@Composable
fun InstallStatusBadge(
    isInstalled: Boolean,
    isUpdated: Boolean,
    hasUpdate: Boolean,
    updatedVersion: String,
    task: AppInstallProgress?,
    justCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    val label: String?
    val bgColor: Color
    val fgColor: Color
    val icon: ImageVector?

    when {
        task != null -> {
            label = if (task.phase == AppInstallPhase.DOWNLOADING) {
                "${task.percent}%"
            } else {
                task.phase.shortLabel
            }
            bgColor = MaterialTheme.colorScheme.primaryContainer
            fgColor = MaterialTheme.colorScheme.onPrimaryContainer
            icon = null
        }
        justCompleted -> {
            label = if (isUpdated) "Updated" else "Installed"
            bgColor = StatusOnlineGreen.copy(alpha = 0.16f)
            fgColor = StatusOnlineGreen
            icon = Icons.Rounded.CheckCircle
        }
        isInstalled && hasUpdate -> {
            label = "v$updatedVersion ready"
            bgColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
            fgColor = MaterialTheme.colorScheme.primary
            icon = Icons.Rounded.Downloading
        }
        isInstalled -> {
            label = "Installed"
            bgColor = StatusOnlineGreen.copy(alpha = 0.12f)
            fgColor = StatusOnlineGreen
            icon = Icons.Rounded.CheckCircle
        }
        else -> {
            label = "Available"
            bgColor = MaterialTheme.colorScheme.surfaceVariant
            fgColor = MaterialTheme.colorScheme.onSurfaceVariant
            icon = null
        }
    }

    if (label != null) {
        Surface(
            color = bgColor,
            shape = RoundedCornerShape(8.dp),
            modifier = modifier
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(11.dp)
                    )
                }
                Text(
                    text = label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fgColor,
                    maxLines = 1
                )
            }
        }
    }
}
