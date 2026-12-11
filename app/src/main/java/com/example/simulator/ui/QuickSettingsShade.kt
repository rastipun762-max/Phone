package com.example.simulator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wifi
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualModal
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhoneShadeSurfaceDark
import com.example.ui.theme.PhoneShadeSurfaceLight
import com.example.ui.theme.PhoneTileActiveDark
import com.example.ui.theme.PhoneTileActiveLight
import com.example.ui.theme.PhoneTileInactiveDark
import com.example.ui.theme.PhoneTileInactiveLight
import com.example.ui.theme.StatusOnlineGreen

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
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        val isDark = state.isDarkDisplay
        val shadeBg = if (isDark) PhoneShadeSurfaceDark else PhoneShadeSurfaceLight
        val primaryText = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
        val secondaryText = if (isDark) Color.White.copy(alpha = 0.72f) else MaterialTheme.colorScheme.onSurfaceVariant

        Surface(
            color = shadeBg,
            modifier = Modifier
                .fillMaxSize()
                .testTag("quick_settings_shade")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header: Live time + seconds + date + timezone + collapse button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        Text(
                            text = "${state.dayOfWeekFormatted} • ${state.dateFormatted} (${state.timezoneAbbr})",
                            color = secondaryText,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    tint = if (isDark) Color.White else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = stringResource(if (isDark) R.string.theme_dark_label else R.string.theme_light_label),
                                    color = if (isDark) Color.White else primaryText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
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
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (state.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                    contentDescription = "Battery ${state.battery.levelPercent}%",
                                    tint = if (state.battery.isCharging) StatusOnlineGreen else primaryText,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${state.battery.levelPercent}%",
                                    color = primaryText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismissShade,
                            modifier = Modifier
                                .size(48.dp)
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

                // Brightness slider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BrightnessHigh,
                        contentDescription = "Display Brightness",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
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
                }

                // Quick Settings Grid (2 columns)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickSettingTile(
                            title = state.network.label,
                            subtitle = if (state.network.isValidated) "Connected" else if (state.network.isConnected) "Limited" else "Disconnected",
                            icon = if (state.network.isConnected) Icons.Rounded.Wifi else Icons.Rounded.SignalWifiOff,
                            isActive = state.network.isConnected,
                            isDarkDisplay = isDark,
                            onClick = onOpenInspector,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qs_tile_network")
                        )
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
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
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
                        QuickSettingTile(
                            title = "Clock Format",
                            subtitle = if (state.region.use24HourFormat) "24-hour" else "12-hour (US)",
                            icon = Icons.Rounded.Schedule,
                            isActive = !state.region.use24HourFormat,
                            isDarkDisplay = isDark,
                            onClick = onToggleTimeFormat,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qs_tile_clock")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickSettingTile(
                            title = "Do Not Disturb",
                            subtitle = if (state.isDoNotDisturb) "Active" else "Off",
                            icon = Icons.Rounded.DoNotDisturbOn,
                            isActive = state.isDoNotDisturb,
                            isDarkDisplay = isDark,
                            onClick = onToggleDoNotDisturb,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qs_tile_dnd")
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickSettingTile(
                            title = "Battery Saver",
                            subtitle = if (state.batterySettings.isPowerSaverEnabled) "Active (${state.battery.levelPercent}%)" else "Off (${state.battery.levelPercent}%)",
                            icon = Icons.Rounded.BatterySaver,
                            isActive = state.batterySettings.isPowerSaverEnabled,
                            isDarkDisplay = isDark,
                            onClick = onToggleBatterySaver,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qs_tile_battery_saver")
                        )
                        QuickSettingTile(
                            title = "Battery Info",
                            subtitle = if (state.battery.isCharging) "Charging (${state.battery.pluggedSource})" else state.batterySettings.percentagePosition.label,
                            icon = if (state.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            isActive = state.battery.isCharging,
                            isDarkDisplay = isDark,
                            onClick = onOpenBatterySettings,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("qs_tile_battery_settings")
                        )
                    }
                }

                HorizontalDivider(color = primaryText.copy(alpha = 0.12f))

                // Notifications Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications (${state.notifications.size})",
                        color = primaryText,
                        style = MaterialTheme.typography.titleSmall
                    )
                    if (state.notifications.isNotEmpty()) {
                        TextButton(
                            onClick = onClearAllNotifications,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("clear_notifications_button")
                        ) {
                            Text("Clear all")
                        }
                    }
                }

                if (state.notifications.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight)
                            .padding(vertical = 20.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = secondaryText,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "No active notifications",
                            color = secondaryText,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.notifications.forEach { notif ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isDark) PhoneTileInactiveDark else PhoneTileInactiveLight)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(StatusOnlineGreen)
                                        )
                                        Text(
                                            text = notif.title,
                                            color = primaryText,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "• ${notif.timestampLabel}",
                                            color = secondaryText,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Text(
                                        text = notif.body,
                                        color = secondaryText,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                                IconButton(
                                    onClick = { onDismissNotification(notif.id) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("dismiss_notif_${notif.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss ${notif.title}",
                                        tint = secondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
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
    modifier: Modifier = Modifier
) {
    val targetBg = when {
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
            .clip(RoundedCornerShape(18.dp))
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
