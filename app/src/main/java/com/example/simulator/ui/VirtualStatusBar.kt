package com.example.simulator.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.BatteryStatus
import com.example.simulator.model.NetworkStatus
import com.example.simulator.model.NetworkTransportType
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.StatusNotification
import com.example.simulator.settings.BatteryPercentagePosition
import com.example.simulator.settings.BatterySettings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusChargingTeal
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber

@Composable
fun VirtualStatusBar(
    clockTime: String,
    notifications: List<StatusNotification>,
    network: NetworkStatus,
    battery: BatteryStatus,
    batterySettings: BatterySettings = BatterySettings(),
    isDoNotDisturb: Boolean,
    hasCenterCameraCutout: Boolean,
    contentColor: Color,
    onPullDownShade: () -> Unit,
    onBatteryClick: () -> Unit = onPullDownShade,
    isAirplaneMode: Boolean = false,
    isBluetoothEnabled: Boolean = false,
    isFlashlightEnabled: Boolean = false,
    onShadeDragDelta: ((Float) -> Unit)? = null,
    onShadeDragEnd: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 36.dp)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .clickable(onClick = onPullDownShade)
            .pointerInput(onShadeDragDelta, onShadeDragEnd) {
                var cumulativeDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { cumulativeDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        cumulativeDrag += dragAmount
                        if (onShadeDragDelta != null) {
                            onShadeDragDelta(dragAmount)
                        } else if (dragAmount > 14f) {
                            onPullDownShade()
                        }
                    },
                    onDragEnd = {
                        onShadeDragEnd?.invoke(cumulativeDrag)
                        cumulativeDrag = 0f
                    },
                    onDragCancel = {
                        onShadeDragEnd?.invoke(0f)
                        cumulativeDrag = 0f
                    }
                )
            }
            .padding(horizontal = 15.dp, vertical = 6.dp)
            .semantics {
                contentDescription = "Status bar, $clockTime, ${network.label}, Battery ${battery.levelPercent}%. Tap or pull down for Quick Settings"
            }
            .testTag("virtual_status_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left cluster: Live time + DND + Flashlight + active notification badges
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = clockTime,
                color = contentColor,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                modifier = Modifier.testTag("status_bar_clock")
            )

            if (isDoNotDisturb) {
                Icon(
                    imageVector = Icons.Rounded.DoNotDisturbOn,
                    contentDescription = "Do Not Disturb active",
                    tint = StatusWarningAmber,
                    modifier = Modifier.size(13.dp)
                )
            }

            if (isFlashlightEnabled) {
                Icon(
                    imageVector = Icons.Rounded.FlashlightOn,
                    contentDescription = "Flashlight active",
                    tint = StatusWarningAmber,
                    modifier = Modifier
                        .size(13.dp)
                        .testTag("status_bar_flashlight")
                )
            }

            if (notifications.isNotEmpty()) {
                val visibleNotifs = notifications.take(2)
                visibleNotifs.forEach { notif ->
                    val icon = when (notif.category) {
                        NotificationCategory.MESSAGES -> Icons.Rounded.ChatBubble
                        NotificationCategory.CALENDAR -> Icons.Rounded.Event
                        NotificationCategory.SYSTEM -> Icons.Rounded.Notifications
                        NotificationCategory.SECURITY -> Icons.Rounded.Security
                        NotificationCategory.NETWORK -> Icons.Rounded.Wifi
                        NotificationCategory.UPDATE -> Icons.Rounded.SystemUpdate
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = notif.title,
                        tint = contentColor.copy(alpha = 0.86f),
                        modifier = Modifier.size(12.dp)
                    )
                }
                if (notifications.size > 2) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        // Reserve space for the top-center optical camera punch-hole in portrait framed mode
        if (hasCenterCameraCutout) {
            Spacer(modifier = Modifier.width(34.dp))
        }

        // Right cluster: Bluetooth + VPN + Airplane / Wi-Fi Arcs / 5G Bars + Real Battery Gauge
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.End)
        ) {
            if (isBluetoothEnabled && !isAirplaneMode) {
                Icon(
                    imageVector = Icons.Rounded.Bluetooth,
                    contentDescription = "Bluetooth on",
                    tint = contentColor.copy(alpha = 0.80f),
                    modifier = Modifier
                        .size(13.dp)
                        .testTag("status_bar_bluetooth")
                )
            }

            if (network.isVpnActive && !isAirplaneMode) {
                Icon(
                    imageVector = Icons.Rounded.VpnLock,
                    contentDescription = "VPN active",
                    tint = StatusOnlineGreen,
                    modifier = Modifier.size(13.dp)
                )
            }

            if (isAirplaneMode) {
                Icon(
                    imageVector = Icons.Rounded.AirplanemodeActive,
                    contentDescription = "Airplane Mode active",
                    tint = StatusWarningAmber,
                    modifier = Modifier
                        .size(15.dp)
                        .testTag("status_bar_airplane")
                )
            } else {
                NetworkSignalCluster(
                    network = network,
                    contentColor = contentColor
                )
            }

            BatteryStatusIndicator(
                battery = battery,
                batterySettings = batterySettings,
                contentColor = contentColor,
                onClick = onBatteryClick
            )
        }
    }
}

@Composable
private fun NetworkSignalCluster(
    network: NetworkStatus,
    contentColor: Color
) {
    val activeTint by animateColorAsState(
        targetValue = when {
            !network.isConnected -> StatusOfflineRed
            !network.isValidated -> StatusWarningAmber
            else -> contentColor
        },
        label = "network_tint"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .semantics {
                contentDescription = "Network: ${network.label}, signal ${network.signalLevel} of 4 bars"
            }
            .testTag("status_bar_network")
    ) {
        when (network.transportType) {
            NetworkTransportType.WIFI -> {
                WifiSignalArcsIcon(
                    signalLevel = if (network.isConnected) network.signalLevel.coerceIn(1, 4) else 0,
                    isValidated = network.isValidated,
                    tint = activeTint
                )
                // Subtle standby cellular signal bars for authentic smartphone status bar density
                CellularSignalBarsIcon(
                    signalLevel = 4,
                    tint = contentColor.copy(alpha = 0.72f),
                    badgeText = null
                )
            }
            NetworkTransportType.CELLULAR -> {
                CellularSignalBarsIcon(
                    signalLevel = if (network.isConnected) network.signalLevel.coerceIn(1, 4) else 0,
                    tint = activeTint,
                    badgeText = "5G"
                )
            }
            NetworkTransportType.ETHERNET -> {
                Icon(
                    imageVector = Icons.Rounded.SettingsEthernet,
                    contentDescription = "Ethernet connected",
                    tint = activeTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            NetworkTransportType.VPN -> {
                WifiSignalArcsIcon(
                    signalLevel = network.signalLevel.coerceIn(1, 4),
                    isValidated = network.isValidated,
                    tint = activeTint
                )
            }
            NetworkTransportType.OFFLINE -> {
                Icon(
                    imageVector = Icons.Rounded.SignalWifiOff,
                    contentDescription = network.label,
                    tint = activeTint.copy(alpha = 0.90f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun WifiSignalArcsIcon(
    signalLevel: Int,
    isValidated: Boolean,
    tint: Color
) {
    val dimTint = tint.copy(alpha = 0.26f)
    Canvas(modifier = Modifier.size(width = 16.dp, height = 13.dp)) {
        val strokeWidth = 1.45.dp.toPx()
        val centerX = size.width / 2f
        val baseY = size.height * 0.88f

        // Base dot (level >= 1)
        drawCircle(
            color = if (signalLevel >= 1) tint else dimTint,
            radius = 1.25.dp.toPx(),
            center = Offset(centerX, baseY)
        )

        // 3 concentric Wi-Fi signal arcs (levels 2, 3, 4)
        val radii = listOf(size.height * 0.34f, size.height * 0.58f, size.height * 0.82f)
        radii.forEachIndexed { idx, radius ->
            val active = signalLevel >= (idx + 2)
            drawArc(
                color = if (active) tint else dimTint,
                startAngle = -135f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(centerX - radius, baseY - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Amber caution dot if connected without validated internet
        if (signalLevel > 0 && !isValidated) {
            drawCircle(
                color = StatusWarningAmber,
                radius = 1.9.dp.toPx(),
                center = Offset(size.width - 2.dp.toPx(), size.height - 2.dp.toPx())
            )
        }
    }
}

@Composable
private fun CellularSignalBarsIcon(
    signalLevel: Int,
    tint: Color,
    badgeText: String?
) {
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (badgeText != null) {
            Text(
                text = badgeText,
                color = tint,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false
            )
        }
        val dimTint = tint.copy(alpha = 0.25f)
        Canvas(modifier = Modifier.size(width = 13.dp, height = 11.dp)) {
            val barCount = 4
            val gap = 1.3.dp.toPx()
            val barWidth = (size.width - gap * (barCount - 1)) / barCount
            val heights = listOf(0.32f, 0.54f, 0.76f, 1.0f)

            for (i in 0 until barCount) {
                val barH = size.height * heights[i]
                val x = i * (barWidth + gap)
                val y = size.height - barH
                drawRoundRect(
                    color = if (signalLevel >= i + 1) tint else dimTint,
                    topLeft = Offset(x, y),
                    size = Size(barWidth, barH),
                    cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun BatteryStatusIndicator(
    battery: BatteryStatus,
    batterySettings: BatterySettings,
    contentColor: Color,
    onClick: () -> Unit
) {
    val targetColor = when {
        battery.isCharging -> StatusChargingTeal
        batterySettings.isPowerSaverEnabled -> StatusWarningAmber
        battery.levelPercent <= batterySettings.lowBatteryThreshold -> StatusOfflineRed
        battery.levelPercent <= (batterySettings.lowBatteryThreshold + 15) -> StatusWarningAmber
        else -> contentColor
    }
    val fillColor by animateColorAsState(
        targetValue = targetColor,
        label = "battery_fill"
    )

    val isAnimatedCharging = battery.isCharging && batterySettings.showChargingAnimation
    val chargingPhase = if (isAnimatedCharging) {
        val infiniteTransition = rememberInfiniteTransition(label = "battery_charging_anim")
        val phase by infiniteTransition.animateFloat(
            initialValue = 0.68f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "charging_pulse"
        )
        phase
    } else {
        1.0f
    }

    val isInsideMode = batterySettings.percentagePosition == BatteryPercentagePosition.INSIDE_ICON
    val gaugeWidth = if (isInsideMode) 29.dp else 23.dp
    val gaugeHeight = if (isInsideMode) 14.dp else 12.dp

    val accessibilityLabel = buildString {
        append("Battery ${battery.levelPercent}%")
        if (battery.isCharging) append(", Charging via ${battery.pluggedSource}")
        if (batterySettings.isPowerSaverEnabled) append(", Battery Saver on")
        append(". Tap for battery settings")
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 2.dp)
            .semantics { contentDescription = accessibilityLabel }
            .testTag("status_bar_battery")
    ) {
        if (batterySettings.percentagePosition == BatteryPercentagePosition.BESIDE_ICON) {
            Text(
                text = "${battery.levelPercent}%",
                color = if (battery.isCharging) StatusChargingTeal else contentColor,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.testTag("status_bar_battery_percent")
            )
        }

        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(width = gaugeWidth, height = gaugeHeight)) {
                val stroke = 1.3.dp.toPx()
                val tipWidth = 2.dp.toPx()
                val tipGap = 1.dp.toPx()
                val bodyWidth = size.width - tipWidth - tipGap
                val bodyHeight = size.height

                // Battery outer shell
                drawRoundRect(
                    color = contentColor.copy(alpha = 0.78f),
                    topLeft = Offset.Zero,
                    size = Size(bodyWidth, bodyHeight),
                    cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
                    style = Stroke(width = stroke)
                )

                // Battery positive nub
                drawRoundRect(
                    color = contentColor.copy(alpha = 0.78f),
                    topLeft = Offset(bodyWidth + tipGap, bodyHeight * 0.28f),
                    size = Size(tipWidth, bodyHeight * 0.44f),
                    cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                )

                // Dynamic charge fill
                val innerPad = 2.dp.toPx()
                val maxFillW = (bodyWidth - innerPad * 2).coerceAtLeast(0f)
                val fillW = maxFillW * (battery.levelPercent.coerceIn(0, 100) / 100f)
                val fillH = (bodyHeight - innerPad * 2).coerceAtLeast(0f)
                if (fillW > 0f && fillH > 0f) {
                    val activeFill = fillColor.copy(alpha = if (isAnimatedCharging) chargingPhase else 1f)
                    if (isAnimatedCharging) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(activeFill, Color.White.copy(alpha = 0.85f * chargingPhase), activeFill)
                            ),
                            topLeft = Offset(innerPad, innerPad),
                            size = Size(fillW, fillH),
                            cornerRadius = CornerRadius(1.8.dp.toPx(), 1.8.dp.toPx())
                        )
                    } else {
                        drawRoundRect(
                            color = activeFill,
                            topLeft = Offset(innerPad, innerPad),
                            size = Size(fillW, fillH),
                            cornerRadius = CornerRadius(1.8.dp.toPx(), 1.8.dp.toPx())
                        )
                    }
                }
            }

            if (isInsideMode) {
                Text(
                    text = "${battery.levelPercent}",
                    color = if (battery.levelPercent >= 45 || battery.isCharging) Color.Black else contentColor,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 8.sp,
                    maxLines = 1,
                    modifier = Modifier
                        .padding(end = 3.dp)
                        .testTag("status_bar_battery_percent")
                )
            } else if (battery.isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Charging",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(10.dp)
                        .padding(end = 1.dp)
                        .testTag("status_bar_charging_bolt")
                )
            } else if (batterySettings.isPowerSaverEnabled) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Battery Saver Active",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(10.dp)
                        .padding(end = 1.dp)
                )
            }
        }

        // Show compact charging bolt next to pill when percentage is rendered inside the icon
        if (isInsideMode && battery.isCharging) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = "Charging",
                tint = StatusChargingTeal,
                modifier = Modifier
                    .size(12.dp)
                    .testTag("status_bar_charging_bolt")
            )
        }
    }
}
