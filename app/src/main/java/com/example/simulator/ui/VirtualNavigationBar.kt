package com.example.simulator.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.simulator.model.NavigationMode
import com.example.ui.theme.ProEduSky
import kotlin.math.roundToInt

@Composable
fun VirtualNavigationBar(
    navigationMode: NavigationMode,
    contentColor: Color,
    barBackground: Color,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onRecentsClick: () -> Unit,
    gesturePillOffsetX: Float = 0f,
    gesturePillOffsetY: Float = 0f,
    isGestureActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current
    val pillColor by animateColorAsState(
        targetValue = if (isGestureActive) ProEduSky else contentColor.copy(alpha = 0.85f),
        label = "gesture_pill_color"
    )
    val pillWidth by animateDpAsState(
        targetValue = if (isGestureActive) 118.dp else 104.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "gesture_pill_width"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(barBackground)
            .padding(horizontal = 16.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (navigationMode == NavigationMode.THREE_BUTTON) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                        onBackClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("virtual_nav_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Virtual Back",
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                        onHomeClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .offset {
                            IntOffset(
                                (gesturePillOffsetX * 0.25f).roundToInt(),
                                (gesturePillOffsetY * 0.18f).roundToInt()
                            )
                        }
                        .testTag("virtual_nav_home")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = "Virtual Home",
                        tint = if (isGestureActive) ProEduSky else contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = {
                        feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                        onRecentsClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("virtual_nav_recents")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CropSquare,
                        contentDescription = "Virtual Recent Apps",
                        tint = contentColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        } else {
            // Gesture Navigation Bar with accessible side Back / Home Pill / Recents targets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                        onBackClick()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("virtual_nav_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Gesture Back",
                        tint = contentColor.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 120.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable {
                            feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                            onHomeClick()
                        }
                        .testTag("virtual_nav_home"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (gesturePillOffsetX * 0.28f).roundToInt(),
                                    (gesturePillOffsetY * 0.22f).roundToInt()
                                )
                            }
                            .width(pillWidth)
                            .height(if (isGestureActive) 5.5.dp else 4.5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(pillColor)
                    )
                }

                IconButton(
                    onClick = {
                        feedback?.trigger(FeedbackCue.NAV_TAP, hostView)
                        onRecentsClick()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("virtual_nav_recents")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CropSquare,
                        contentDescription = "Recent Apps",
                        tint = contentColor.copy(alpha = 0.55f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

