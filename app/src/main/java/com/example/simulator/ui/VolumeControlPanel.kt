package com.example.simulator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.settings.SoundProfile
import com.example.ui.theme.BezelButtonMetal
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOnlineGreen
import kotlin.math.roundToInt

/**
 * Pure deterministic helpers for volume panel calculations, mute/unmute transitions,
 * and detent tick bucketing.
 */
object VolumeControlLogic {
    fun clampPercent(percent: Int): Int = percent.coerceIn(0, 100)

    fun verticalPointerToPercent(yPx: Float, trackHeightPx: Float): Int {
        if (trackHeightPx <= 1f) return 0
        val fractionFromBottom = (1f - (yPx / trackHeightPx)).coerceIn(0f, 1f)
        return (fractionFromBottom * 100f).roundToInt().coerceIn(0, 100)
    }

    fun stepBucket(percent: Int): Int = clampPercent(percent) / 10

    fun computeMuteToggleResult(
        currentVolume: Int,
        preMuteVolume: Int
    ): Pair<Int, Int> {
        val clampedCurrent = clampPercent(currentVolume)
        return if (clampedCurrent > 0) {
            0 to clampedCurrent
        } else {
            val restored = preMuteVolume.takeIf { it > 0 }?.coerceIn(10, 100) ?: 70
            restored to restored
        }
    }
}

@Composable
fun VolumeControlOverlay(
    state: SmartphoneUiState,
    onSetMediaVolume: (Int) -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onToggleMuteMedia: () -> Unit,
    onToggleExpanded: () -> Unit,
    onToggleDoNotDisturb: () -> Unit,
    onInteractingChange: (Boolean) -> Unit,
    onOpenSoundSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current

    val panelContainerColor = when {
        state.isDarkDisplay && state.isOledDarkEnabled -> Color(0xFF0A0C10).copy(alpha = 0.96f)
        state.isDarkDisplay -> BezelInnerObsidian.copy(alpha = 0.95f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.97f)
    }
    val panelContentColor = if (state.isDarkDisplay) Color.White else MaterialTheme.colorScheme.onSurface
    val panelSubtleColor = if (state.isDarkDisplay) {
        Color.White.copy(alpha = 0.68f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val trackBackground = if (state.isDarkDisplay) {
        BezelButtonMetal.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val accentColor = if (state.isDoNotDisturb) {
        MaterialTheme.colorScheme.tertiary
    } else {
        ProEduSky
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Tap-outside backdrop dismiss layer when volume HUD is visible
        if (state.showVolumeHud) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
                    .testTag("volume_hud_backdrop")
            )
        }

        AnimatedVisibility(
            visible = state.showVolumeHud,
            enter = fadeIn() + slideInHorizontally(
                initialOffsetX = { it / 2 },
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ),
            exit = fadeOut() + slideOutHorizontally(
                targetOffsetX = { it / 2 },
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
        ) {
            AnimatedContent(
                targetState = state.isVolumePanelExpanded,
                transitionSpec = {
                    (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith
                        (fadeOut() + scaleOut(targetScale = 0.92f))
                },
                label = "volume_panel_mode",
                modifier = Modifier.testTag("volume_hud")
            ) { expanded ->
                if (!expanded) {
                    CollapsedVolumePill(
                        volumePercent = state.mediaVolume,
                        isMuted = state.mediaVolume == 0,
                        isDoNotDisturb = state.isDoNotDisturb,
                        containerColor = panelContainerColor,
                        contentColor = panelContentColor,
                        subtleColor = panelSubtleColor,
                        trackBackground = trackBackground,
                        accentColor = accentColor,
                        onSetMediaVolume = { next ->
                            onSetMediaVolume(next)
                        },
                        onToggleMute = {
                            feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                            onToggleMuteMedia()
                        },
                        onExpand = {
                            feedback?.trigger(FeedbackCue.UI_TAP, hostView)
                            onToggleExpanded()
                        },
                        onInteractingChange = onInteractingChange,
                        onDetentTick = {
                            feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                        }
                    )
                } else {
                    ExpandedVolumePanel(
                        mediaVolume = state.mediaVolume,
                        soundProfile = state.soundProfile,
                        isDoNotDisturb = state.isDoNotDisturb,
                        containerColor = panelContainerColor,
                        contentColor = panelContentColor,
                        subtleColor = panelSubtleColor,
                        accentColor = accentColor,
                        onSetMediaVolume = onSetMediaVolume,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onToggleMute = {
                            feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                            onToggleMuteMedia()
                        },
                        onToggleDoNotDisturb = {
                            feedback?.trigger(FeedbackCue.UI_TAP, hostView)
                            onToggleDoNotDisturb()
                        },
                        onCollapse = {
                            feedback?.trigger(FeedbackCue.UI_TAP, hostView)
                            onToggleExpanded()
                        },
                        onOpenSoundSettings = {
                            feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                            onOpenSoundSettings()
                        },
                        onInteractingChange = onInteractingChange,
                        onDetentTick = {
                            feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                        },
                        onDismiss = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun CollapsedVolumePill(
    volumePercent: Int,
    isMuted: Boolean,
    isDoNotDisturb: Boolean,
    containerColor: Color,
    contentColor: Color,
    subtleColor: Color,
    trackBackground: Color,
    accentColor: Color,
    onSetMediaVolume: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onExpand: () -> Unit,
    onInteractingChange: (Boolean) -> Unit,
    onDetentTick: () -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var trackHeightPx by remember { mutableIntStateOf(1) }
    var lastBucket by remember { mutableIntStateOf(VolumeControlLogic.stepBucket(volumePercent)) }

    val targetFraction = (volumePercent / 100f).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = if (isDragging) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
        },
        label = "collapsed_volume_fill"
    )

    val speakerIcon = when {
        isMuted -> Icons.AutoMirrored.Rounded.VolumeOff
        volumePercent < 40 -> Icons.AutoMirrored.Rounded.VolumeDown
        else -> Icons.AutoMirrored.Rounded.VolumeUp
    }

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDragging) accentColor.copy(alpha = 0.85f) else accentColor.copy(alpha = 0.35f)
        ),
        shadowElevation = 10.dp,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onExpand,
                modifier = Modifier
                    .size(40.dp)
                    .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
                    .testTag("volume_panel_expand_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.volume_expand_desc),
                    tint = subtleColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Interactive vertical touch-and-drag slider bar
            val volumeSliderDesc = stringResource(R.string.volume_media_label)
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(132.dp)
                    .onSizeChanged { trackHeightPx = it.height.coerceAtLeast(1) }
                    .semantics { contentDescription = "$volumeSliderDesc $volumePercent%" }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val next = VolumeControlLogic.verticalPointerToPercent(
                                yPx = offset.y,
                                trackHeightPx = trackHeightPx.toFloat()
                            )
                            onInteractingChange(true)
                            if (VolumeControlLogic.stepBucket(next) != lastBucket) {
                                lastBucket = VolumeControlLogic.stepBucket(next)
                                onDetentTick()
                            }
                            onSetMediaVolume(next)
                            onInteractingChange(false)
                        }
                    }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                onInteractingChange(true)
                                val next = VolumeControlLogic.verticalPointerToPercent(
                                    yPx = startOffset.y,
                                    trackHeightPx = trackHeightPx.toFloat()
                                )
                                lastBucket = VolumeControlLogic.stepBucket(next)
                                onSetMediaVolume(next)
                            },
                            onVerticalDrag = { change, _ ->
                                change.consume()
                                val next = VolumeControlLogic.verticalPointerToPercent(
                                    yPx = change.position.y,
                                    trackHeightPx = trackHeightPx.toFloat()
                                )
                                val nextBucket = VolumeControlLogic.stepBucket(next)
                                if (nextBucket != lastBucket || next == 0 || next == 100) {
                                    if (nextBucket != lastBucket) {
                                        onDetentTick()
                                    }
                                    lastBucket = nextBucket
                                }
                                onSetMediaVolume(next)
                            },
                            onDragEnd = {
                                isDragging = false
                                onInteractingChange(false)
                            },
                            onDragCancel = {
                                isDragging = false
                                onInteractingChange(false)
                            }
                        )
                    }
                    .testTag("volume_vertical_slider"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(trackBackground),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (animatedFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction = animatedFraction.coerceIn(0.06f, 1f))
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            accentColor,
                                            accentColor.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            Text(
                text = if (isMuted) "0%" else "$volumePercent%",
                color = if (isDoNotDisturb) MaterialTheme.colorScheme.tertiary else contentColor,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp
            )

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(40.dp)
                    .defaultMinSize(minWidth = 40.dp, minHeight = 40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isMuted) MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                        else Color.Transparent
                    )
                    .testTag("volume_mute_button")
            ) {
                Icon(
                    imageVector = speakerIcon,
                    contentDescription = stringResource(R.string.volume_mute_desc),
                    tint = if (isMuted) MaterialTheme.colorScheme.error else accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandedVolumePanel(
    mediaVolume: Int,
    soundProfile: SoundProfile,
    isDoNotDisturb: Boolean,
    containerColor: Color,
    contentColor: Color,
    subtleColor: Color,
    accentColor: Color,
    onSetMediaVolume: (Int) -> Unit,
    onSetRingVolume: (Int) -> Unit,
    onSetNotificationVolume: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onToggleDoNotDisturb: () -> Unit,
    onCollapse: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onInteractingChange: (Boolean) -> Unit,
    onDetentTick: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        shadowElevation = 14.dp,
        tonalElevation = 8.dp,
        modifier = Modifier
            .widthIn(min = 228.dp, max = 268.dp)
            .heightIn(max = 360.dp)
            .testTag("volume_panel_expanded")
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.volume_panel_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = contentColor
                    )
                    Text(
                        text = if (isDoNotDisturb) "Do Not Disturb active" else "Drag sliders or tap icons",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDoNotDisturb) MaterialTheme.colorScheme.tertiary else subtleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCollapse,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("volume_panel_collapse_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.volume_collapse_desc),
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("volume_panel_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close volume panel",
                            tint = subtleColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            StreamVolumeSliderRow(
                label = stringResource(R.string.volume_media_label),
                percent = mediaVolume,
                icon = if (mediaVolume == 0) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                },
                accentColor = if (mediaVolume == 0) MaterialTheme.colorScheme.error else accentColor,
                contentColor = contentColor,
                subtleColor = subtleColor,
                sliderTag = "volume_slider_media",
                onPercentChange = onSetMediaVolume,
                onIconClick = onToggleMute,
                onInteractingChange = onInteractingChange,
                onDetentTick = onDetentTick
            )

            StreamVolumeSliderRow(
                label = stringResource(R.string.volume_ring_label),
                percent = soundProfile.ringVolume,
                icon = Icons.Rounded.RingVolume,
                accentColor = StatusOnlineGreen,
                contentColor = contentColor,
                subtleColor = subtleColor,
                sliderTag = "volume_slider_ring",
                onPercentChange = onSetRingVolume,
                onIconClick = {
                    onSetRingVolume(if (soundProfile.ringVolume > 0) 0 else 80)
                },
                onInteractingChange = onInteractingChange,
                onDetentTick = onDetentTick
            )

            StreamVolumeSliderRow(
                label = stringResource(R.string.volume_notifications_label),
                percent = soundProfile.notificationVolume,
                icon = Icons.Rounded.NotificationsActive,
                accentColor = ProEduSky,
                contentColor = contentColor,
                subtleColor = subtleColor,
                sliderTag = "volume_slider_notifications",
                onPercentChange = onSetNotificationVolume,
                onIconClick = {
                    onSetNotificationVolume(if (soundProfile.notificationVolume > 0) 0 else 65)
                },
                onInteractingChange = onInteractingChange,
                onDetentTick = onDetentTick
            )

            HorizontalDivider(color = subtleColor.copy(alpha = 0.16f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = mediaVolume == 0,
                    onClick = onToggleMute,
                    label = {
                        Text(
                            text = if (mediaVolume == 0) "Unmute" else "Mute",
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (mediaVolume == 0) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.error,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.error,
                        labelColor = contentColor,
                        iconColor = subtleColor
                    ),
                    modifier = Modifier.testTag("volume_expanded_mute_chip")
                )

                FilterChip(
                    selected = isDoNotDisturb,
                    onClick = onToggleDoNotDisturb,
                    label = {
                        Text(
                            text = "DND",
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.DoNotDisturbOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.22f),
                        selectedLabelColor = MaterialTheme.colorScheme.tertiary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.tertiary,
                        labelColor = contentColor,
                        iconColor = subtleColor
                    ),
                    modifier = Modifier.testTag("volume_dnd_chip")
                )

                Spacer(modifier = Modifier.weight(1f))

                TextButton(
                    onClick = onOpenSoundSettings,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.testTag("volume_open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = stringResource(R.string.volume_settings_label),
                        tint = ProEduSky,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StreamVolumeSliderRow(
    label: String,
    percent: Int,
    icon: ImageVector,
    accentColor: Color,
    contentColor: Color,
    subtleColor: Color,
    sliderTag: String,
    onPercentChange: (Int) -> Unit,
    onIconClick: () -> Unit,
    onInteractingChange: (Boolean) -> Unit,
    onDetentTick: () -> Unit
) {
    var lastBucket by remember { mutableIntStateOf(VolumeControlLogic.stepBucket(percent)) }

    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onIconClick)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = contentColor
                )
            }
            Text(
                text = "$percent%",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = subtleColor
            )
        }
        Slider(
            value = percent.toFloat(),
            onValueChange = { raw ->
                onInteractingChange(true)
                val next = raw.roundToInt().coerceIn(0, 100)
                val bucket = VolumeControlLogic.stepBucket(next)
                if (bucket != lastBucket) {
                    lastBucket = bucket
                    onDetentTick()
                }
                onPercentChange(next)
            },
            onValueChangeFinished = {
                onInteractingChange(false)
            },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = subtleColor.copy(alpha = 0.24f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .testTag(sliderTag)
        )
    }
}
