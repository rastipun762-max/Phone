package com.example.simulator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.NotificationShadeTab
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualAppId
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhoneShadeSurfaceDark
import com.example.ui.theme.PhoneShadeSurfaceLight
import com.example.ui.theme.PhoneShadeSurfaceOled
import com.example.ui.theme.PhoneTileActiveDark
import com.example.ui.theme.PhoneTileActiveLight
import com.example.ui.theme.PhoneTileInactiveDark
import com.example.ui.theme.PhoneTileInactiveLight
import com.example.ui.theme.StatusChargingTeal
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber

@Composable
fun QuickSettingsShade(
    visible: Boolean,
    state: SmartphoneUiState,
    onDismissShade: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleDoNotDisturb: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    onToggleBatterySaver: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    onUpdateBrightness: (Float) -> Unit,
    onOpenInspector: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onToggleWifi: () -> Unit = {},
    onToggleBluetooth: () -> Unit = {},
    onToggleFlashlight: () -> Unit = {},
    onToggleAirplaneMode: () -> Unit = {},
    onOpenSettings: () -> Unit = onOpenBatterySettings,
    onPressPower: () -> Unit = {},
    onSelectShadeTab: (NotificationShadeTab) -> Unit = {},
    onSelectNotificationFilter: (NotificationCategory?) -> Unit = {},
    onMarkNotificationRead: (String) -> Unit = {},
    onMarkAllNotificationsRead: () -> Unit = {},
    onReplyToNotification: (String, String) -> Unit = { _, _ -> },
    onOpenNotificationTarget: (String) -> Unit = {},
    onSnoozeNotification: (String) -> Unit = {},
    onToggleNotificationHistory: () -> Unit = {},
    onRestoreNotificationFromHistory: (String) -> Unit = {},
    onDeleteHistoryEntry: (String) -> Unit = {},
    onClearNotificationHistory: () -> Unit = {},
    onLaunchAppFromHistory: (VirtualAppId) -> Unit = {},
    onSendDemoNotification: () -> Unit = {},
    pullProgress: Float? = null,
    onHandleDragDelta: ((Float) -> Unit)? = null,
    onHandleDragEnd: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isQuickTilesExpanded by rememberSaveable { mutableStateOf(false) }
    val animatedOpenProgress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "quick_settings_open_progress"
    )
    val effectiveProgress = (pullProgress ?: animatedOpenProgress).coerceIn(0f, 1f)
    if (effectiveProgress <= 0.01f && !visible) return

    val isDark = state.isDarkDisplay
    val targetShadeBg = when {
        isDark && state.isOledDarkEnabled -> PhoneShadeSurfaceOled
        isDark -> PhoneShadeSurfaceDark.copy(alpha = 0.96f)
        else -> PhoneShadeSurfaceLight.copy(alpha = 0.97f)
    }
    val shadeBg by animateColorAsState(
        targetValue = targetShadeBg,
        animationSpec = tween(durationMillis = 220),
        label = "qs_shade_bg"
    )
    val primaryText by animateColorAsState(
        targetValue = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 220),
        label = "qs_primary_text"
    )
    val secondaryText by animateColorAsState(
        targetValue = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(durationMillis = 220),
        label = "qs_secondary_text"
    )
    val controlSurfaceBg by animateColorAsState(
        targetValue = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight,
        animationSpec = tween(durationMillis = 220),
        label = "qs_control_surface_bg"
    )
    val effectiveNet = state.effectiveNetwork

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f * effectiveProgress))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismissShade
            )
    ) {
        Surface(
            color = shadeBg,
            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
            shadowElevation = 18.dp,
            border = BorderStroke(
                width = 1.dp,
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.06f)
            ),
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = -(1f - effectiveProgress) * size.height * 0.92f
                    alpha = (effectiveProgress * 1.35f).coerceIn(0f, 1f)
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("quick_settings_shade")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header: Live time + seconds + date + timezone + quick status pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = state.clockTimeFormatted,
                                    color = primaryText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 20.sp
                                )
                                Text(
                                    text = ":${state.clockSecondsFormatted}",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text(
                                text = "${state.dayOfWeekFormatted} • ${state.dateFormatted} (${state.timezoneAbbr})",
                                color = secondaryText,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                color = if (isDark) PhoneTileActiveDark else PhoneTileInactiveLight,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(
                                        role = Role.Switch,
                                        onClick = onToggleDisplayTheme
                                    )
                                    .semantics {
                                        contentDescription = if (isDark) "Switch to Light Theme" else "Switch to Dark Theme"
                                    }
                                    .testTag("qs_header_theme_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                        contentDescription = null,
                                        tint = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = stringResource(if (isDark) R.string.theme_dark_label else R.string.theme_light_label),
                                        color = if (isDark) Color.White else primaryText,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Surface(
                                color = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenBatterySettings)
                                    .testTag("qs_header_battery_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (state.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                        contentDescription = "Battery ${state.battery.levelPercent}%",
                                        tint = if (state.battery.isCharging) StatusChargingTeal else primaryText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "${state.battery.levelPercent}%",
                                        color = primaryText,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismissShade,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("shade_collapse_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowUp,
                                    contentDescription = "Collapse Quick Settings",
                                    tint = primaryText
                                )
                            }
                        }
                    }

                    // Brightness slider with live percentage indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(controlSurfaceBg)
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BrightnessHigh,
                            contentDescription = "Display Brightness",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp)
                        )
                        Slider(
                            value = state.screenBrightness,
                            onValueChange = onUpdateBrightness,
                            valueRange = 0.35f..1.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("brightness_slider")
                        )
                        Text(
                            text = "${(state.screenBrightness * 100).toInt()}%",
                            color = secondaryText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.width(34.dp)
                        )
                    }

                    // Instant System-Wide Dark Mode Toggle Switch Bar
                    Surface(
                        color = controlSurfaceBg,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isDark) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                            } else {
                                Color.Black.copy(alpha = 0.06f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                role = Role.Switch,
                                onClick = onToggleDisplayTheme
                            )
                            .testTag("qs_dark_mode_row")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                            } else {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedContent(
                                        targetState = isDark,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "qs_dark_mode_switch_icon"
                                    ) { dark ->
                                        Icon(
                                            imageVector = if (dark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.dark_mode_title),
                                        color = primaryText,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when {
                                            isDark && state.isOledDarkEnabled -> "AMOLED Pure Black • System-wide"
                                            isDark -> "Dark Mode active • System-wide"
                                            else -> "Light Mode active • System-wide"
                                        },
                                        color = secondaryText,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Switch(
                                checked = isDark,
                                onCheckedChange = { onToggleDisplayTheme() },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("qs_dark_mode_switch")
                            )
                        }
                    }

                    // Quick Settings Interactive Grid (2 columns, Android 15 rounded pills)
                    val wifiSubtitle = when {
                        state.isAirplaneMode -> "Airplane Mode"
                        !state.isWifiEnabled -> "Off"
                        effectiveNet.isConnected && effectiveNet.downlinkMbps > 0 ->
                            "Connected • ${effectiveNet.downlinkMbps} Mbps"
                        effectiveNet.isValidated -> "Connected"
                        effectiveNet.isConnected -> "Limited"
                        else -> "No network"
                    }
                    val wifiActive = state.isWifiEnabled && !state.isAirplaneMode && effectiveNet.isConnected

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickSettingTile(
                                title = if (state.isWifiEnabled && !state.isAirplaneMode) effectiveNet.label else "Wi-Fi",
                                subtitle = wifiSubtitle,
                                icon = if (wifiActive) Icons.Rounded.Wifi else Icons.Rounded.SignalWifiOff,
                                isActive = wifiActive,
                                isDarkDisplay = isDark,
                                onClick = onToggleWifi,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qs_tile_network")
                            )
                            QuickSettingTile(
                                title = "Bluetooth",
                                subtitle = when {
                                    state.isAirplaneMode -> "Suspended"
                                    state.isBluetoothEnabled -> "On • Ready"
                                    else -> "Off"
                                },
                                icon = if (state.isBluetoothEnabled && !state.isAirplaneMode) {
                                    Icons.Rounded.Bluetooth
                                } else {
                                    Icons.Rounded.BluetoothDisabled
                                },
                                isActive = state.isBluetoothEnabled && !state.isAirplaneMode,
                                isDarkDisplay = isDark,
                                onClick = onToggleBluetooth,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qs_tile_bluetooth")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickSettingTile(
                                title = "Dark Theme",
                                subtitle = if (state.isDarkDisplay) "On • Dark Mode" else "Off • Light Mode",
                                icon = if (state.isDarkDisplay) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                isActive = state.isDarkDisplay,
                                isDarkDisplay = isDark,
                                onClick = onToggleDisplayTheme,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qs_tile_theme")
                            )
                            QuickSettingTile(
                                title = "Do Not Disturb",
                                subtitle = if (state.isDoNotDisturb) "Active • Muted" else "Off",
                                icon = Icons.Rounded.DoNotDisturbOn,
                                isActive = state.isDoNotDisturb,
                                isDarkDisplay = isDark,
                                onClick = onToggleDoNotDisturb,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("qs_tile_dnd")
                            )
                        }

                        AnimatedVisibility(visible = isQuickTilesExpanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    QuickSettingTile(
                                        title = "Flashlight",
                                        subtitle = if (state.isFlashlightEnabled) "On • Torch active" else "Off",
                                        icon = if (state.isFlashlightEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                        isActive = state.isFlashlightEnabled,
                                        activeColorOverride = if (state.isFlashlightEnabled) StatusWarningAmber else null,
                                        isDarkDisplay = isDark,
                                        onClick = onToggleFlashlight,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qs_tile_flashlight")
                                    )
                                    QuickSettingTile(
                                        title = "Airplane Mode",
                                        subtitle = if (state.isAirplaneMode) "On • Radios off" else "Off",
                                        icon = Icons.Rounded.AirplanemodeActive,
                                        isActive = state.isAirplaneMode,
                                        activeColorOverride = if (state.isAirplaneMode) StatusWarningAmber else null,
                                        isDarkDisplay = isDark,
                                        onClick = onToggleAirplaneMode,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qs_tile_airplane")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    QuickSettingTile(
                                        title = "Battery Saver",
                                        subtitle = if (state.batterySettings.isPowerSaverEnabled) {
                                            "Active (${state.battery.levelPercent}%)"
                                        } else {
                                            "Off (${state.battery.levelPercent}%)"
                                        },
                                        icon = Icons.Rounded.BatterySaver,
                                        isActive = state.batterySettings.isPowerSaverEnabled,
                                        isDarkDisplay = isDark,
                                        onClick = onToggleBatterySaver,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qs_tile_battery_saver")
                                    )
                                    QuickSettingTile(
                                        title = "Orientation",
                                        subtitle = if (state.orientation == DeviceOrientation.PORTRAIT) "Portrait" else "Landscape",
                                        icon = Icons.Rounded.ScreenRotation,
                                        isActive = state.orientation == DeviceOrientation.LANDSCAPE,
                                        isDarkDisplay = isDark,
                                        onClick = onToggleOrientation,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qs_tile_orientation")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    QuickSettingTile(
                                        title = "Clock Format",
                                        subtitle = if (state.region.use24HourFormat) "24-hour" else "12-hour (${state.region.countryCode})",
                                        icon = Icons.Rounded.Schedule,
                                        isActive = !state.region.use24HourFormat,
                                        isDarkDisplay = isDark,
                                        onClick = onToggleTimeFormat,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qs_tile_clock")
                                    )
                                    QuickSettingTile(
                                        title = "System Nav",
                                        subtitle = if (state.navigationMode == NavigationMode.THREE_BUTTON) "3-Button" else "Gesture Pill",
                                        icon = if (state.navigationMode == NavigationMode.THREE_BUTTON) Icons.Rounded.TouchApp else Icons.Rounded.Gesture,
                                        isActive = state.navigationMode == NavigationMode.GESTURE,
                                        isDarkDisplay = isDark,
                                        onClick = onToggleNavigationMode,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("qs_tile_nav")
                                    )
                                }
                            }
                        }
                    }

                    // Compact Android 15 Quick Actions Footer Row (Expand Tiles, Network Info, Settings, Power)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 38.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable { isQuickTilesExpanded = !isQuickTilesExpanded }
                                    .testTag("qs_expand_tiles_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isQuickTilesExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = null,
                                        tint = primaryText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isQuickTilesExpanded) "Less" else "More tiles",
                                        color = primaryText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            Surface(
                                color = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 38.dp)
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenInspector)
                                    .testTag("qs_action_status_inspector")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NetworkCheck,
                                        contentDescription = null,
                                        tint = if (effectiveNet.isConnected) StatusOnlineGreen else secondaryText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Info",
                                        color = primaryText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                color = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenSettings)
                                    .testTag("qs_action_open_settings")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = "Open Settings",
                                        tint = primaryText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }

                            Surface(
                                color = if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onPressPower)
                                    .testTag("qs_action_power")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PowerSettingsNew,
                                        contentDescription = "Sleep Screen",
                                        tint = primaryText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = primaryText.copy(alpha = 0.10f))

                    // Interactive Notification Shade & History Panel
                    NotificationShadeSection(
                        state = state,
                        isDark = isDark,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        onSelectTab = onSelectShadeTab,
                        onSelectFilter = onSelectNotificationFilter,
                        onDismissNotification = onDismissNotification,
                        onClearAllNotifications = onClearAllNotifications,
                        onMarkNotificationRead = onMarkNotificationRead,
                        onMarkAllRead = onMarkAllNotificationsRead,
                        onReplyToNotification = onReplyToNotification,
                        onOpenNotificationTarget = onOpenNotificationTarget,
                        onSnoozeNotification = onSnoozeNotification,
                        onToggleHistoryEnabled = onToggleNotificationHistory,
                        onRestoreFromHistory = onRestoreNotificationFromHistory,
                        onDeleteHistoryEntry = onDeleteHistoryEntry,
                        onClearHistory = onClearNotificationHistory,
                        onLaunchAppFromHistory = onLaunchAppFromHistory,
                        onSendDemoNotification = onSendDemoNotification
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Bottom Swipe-Up Drag Handle Pill (just like a real Android Quick Settings shade)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 32.dp)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Close Quick Settings",
                            onClick = onDismissShade
                        )
                        .pointerInput(onHandleDragDelta, onHandleDragEnd) {
                            var totalUpDrag = 0f
                            detectVerticalDragGestures(
                                onDragStart = { totalUpDrag = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    totalUpDrag += dragAmount
                                    if (onHandleDragDelta != null) {
                                        onHandleDragDelta(dragAmount)
                                    } else if (totalUpDrag < -28f) {
                                        onDismissShade()
                                    }
                                },
                                onDragEnd = {
                                    if (onHandleDragEnd != null) {
                                        onHandleDragEnd(totalUpDrag)
                                    } else if (totalUpDrag < -28f) {
                                        onDismissShade()
                                    }
                                    totalUpDrag = 0f
                                },
                                onDragCancel = {
                                    onHandleDragEnd?.invoke(0f)
                                    totalUpDrag = 0f
                                }
                            )
                        }
                        .semantics { contentDescription = "Drag up or tap to close Quick Settings" }
                        .testTag("quick_settings_drag_handle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(primaryText.copy(alpha = 0.34f))
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSettingTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isActive: Boolean,
    isDarkDisplay: Boolean,
    onClick: () -> Unit,
    activeColorOverride: Color? = null,
    modifier: Modifier = Modifier
) {
    val targetBg = when {
        isActive && activeColorOverride != null -> activeColorOverride
        isActive && isDarkDisplay -> PhoneTileActiveDark
        isActive && !isDarkDisplay -> PhoneTileActiveLight
        !isActive && isDarkDisplay -> PhoneTileInactiveDark
        else -> PhoneTileInactiveLight
    }
    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(durationMillis = 220),
        label = "qs_tile_bg"
    )
    val targetTitleColor = when {
        isActive && activeColorOverride == StatusWarningAmber -> Color(0xFF1F1600)
        isActive -> Color.White
        isDarkDisplay -> Color.White
        else -> MaterialTheme.colorScheme.onSurface
    }
    val titleColor by animateColorAsState(
        targetValue = targetTitleColor,
        animationSpec = tween(durationMillis = 220),
        label = "qs_tile_fg"
    )
    val subColor = titleColor.copy(alpha = 0.78f)

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bgColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AnimatedContent(
            targetState = icon,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "qs_tile_icon_transition"
        ) { targetIcon ->
            Icon(
                imageVector = targetIcon,
                contentDescription = null,
                tint = titleColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = titleColor,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = subColor,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
