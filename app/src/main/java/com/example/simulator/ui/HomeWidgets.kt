package com.example.simulator.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.simulator.apps.VirtualCalendarEvent
import com.example.simulator.browser.BrowserInputResult
import com.example.simulator.browser.BrowserUrlHelper
import com.example.simulator.model.HomeLayoutReducer
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.HomeWidgetPlacement
import com.example.simulator.model.HomeWidgetType
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualAppId
import com.example.simulator.model.VirtualModal
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusChargingTeal
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen
import kotlinx.coroutines.delay

@Composable
fun InteractiveHomeWidgetCard(
    placement: HomeWidgetPlacement,
    index: Int,
    totalWidgets: Int,
    state: SmartphoneUiState,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    calendarEvents: List<VirtualCalendarEvent>,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleBatterySaver: () -> Unit,
    onOpenModal: (VirtualModal) -> Unit,
    onPullDownShade: () -> Unit,
    onOpenAppDrawer: () -> Unit,
    onLaunchApp: (VirtualAppId) -> Unit,
    onOpenUrlInChrome: (String) -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onUpdateLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit,
    modifier: Modifier = Modifier
) {
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_widget_${placement.type.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (isEditMode) {
            WidgetEditToolbar(
                placement = placement,
                canMoveUp = index > 0,
                canMoveDown = index < totalWidgets - 1,
                primaryText = primaryText,
                onMoveUp = {
                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                    onUpdateLayout("Moved ${placement.type.title} up") {
                        HomeLayoutReducer.moveWidget(it, placement.type, -1)
                    }
                },
                onMoveDown = {
                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                    onUpdateLayout("Moved ${placement.type.title} down") {
                        HomeLayoutReducer.moveWidget(it, placement.type, 1)
                    }
                },
                onToggleCompact = {
                    feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                    onUpdateLayout("Resized ${placement.type.title}") {
                        HomeLayoutReducer.toggleWidgetCompact(it, placement.type)
                    }
                },
                onRemove = {
                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                    onUpdateLayout("Removed ${placement.type.title}") {
                        HomeLayoutReducer.removeWidget(it, placement.type)
                    }
                }
            )
        }

        when (placement.type) {
            HomeWidgetType.CLOCK_THEME -> ClockThemeHomeWidget(
                state = state,
                isCompact = placement.isCompact,
                primaryText = primaryText,
                secondaryText = secondaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onToggleDisplayTheme = onToggleDisplayTheme,
                onToggleTimeFormat = onToggleTimeFormat
            )

            HomeWidgetType.TELEMETRY_STATUS -> TelemetryStatusHomeWidget(
                state = state,
                isCompact = placement.isCompact,
                primaryText = primaryText,
                secondaryText = secondaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onOpenModal = onOpenModal,
                onToggleBatterySaver = onToggleBatterySaver
            )

            HomeWidgetType.QUICK_SEARCH -> QuickSearchHomeWidget(
                isCompact = placement.isCompact,
                primaryText = primaryText,
                secondaryText = secondaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onOpenUrlInChrome = onOpenUrlInChrome,
                onOpenAppDrawer = onOpenAppDrawer
            )

            HomeWidgetType.QUICK_NOTES -> QuickNotesHomeWidget(
                state = state,
                isCompact = placement.isCompact,
                primaryText = primaryText,
                secondaryText = secondaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onOpenNotesApp = { onLaunchApp(VirtualAppId.NOTES) },
                onUpdateLayout = onUpdateLayout
            )

            HomeWidgetType.MEDIA_CONTROLS -> MediaControlsHomeWidget(
                mediaVolume = state.mediaVolume,
                isCompact = placement.isCompact,
                primaryText = primaryText,
                secondaryText = secondaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onVolumeUp = onVolumeUp,
                onVolumeDown = onVolumeDown
            )

            HomeWidgetType.CALENDAR_AGENDA -> CalendarAgendaHomeWidget(
                state = state,
                calendarEvents = calendarEvents,
                isCompact = placement.isCompact,
                primaryText = primaryText,
                secondaryText = secondaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onOpenCalendar = { onLaunchApp(VirtualAppId.CALENDAR) }
            )

            HomeWidgetType.SYSTEM_TOOLS -> SystemToolsHomeWidget(
                isCompact = placement.isCompact,
                primaryText = primaryText,
                cardSurface = cardSurface,
                isEditMode = isEditMode,
                onOpenModal = onOpenModal,
                onPullDownShade = onPullDownShade
            )
        }
    }
}

@Composable
private fun WidgetEditToolbar(
    placement: HomeWidgetPlacement,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    primaryText: Color,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleCompact: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.88f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${placement.type.title} • ${if (placement.isCompact) "Compact" else "Full"}",
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = canMoveUp,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("widget_move_up_${placement.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Move ${placement.type.title} up",
                        tint = if (canMoveUp) MaterialTheme.colorScheme.onPrimaryContainer else primaryText.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = canMoveDown,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("widget_move_down_${placement.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDownward,
                        contentDescription = "Move ${placement.type.title} down",
                        tint = if (canMoveDown) MaterialTheme.colorScheme.onPrimaryContainer else primaryText.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onToggleCompact,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("widget_resize_${placement.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AspectRatio,
                        contentDescription = "Resize ${placement.type.title}",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("widget_remove_${placement.type.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${placement.type.title}",
                        tint = AppIconRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClockThemeHomeWidget(
    state: SmartphoneUiState,
    isCompact: Boolean,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit
) {
    val isDark = state.isDarkDisplay
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isCompact) 0.dp else 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = !isEditMode, onClick = onToggleTimeFormat)
                .padding(vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = state.clockTimeFormatted,
                color = primaryText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (isCompact) 28.sp else 36.sp,
                letterSpacing = (-1).sp,
                modifier = Modifier.testTag("home_clock_widget")
            )
            Text(
                text = if (isCompact) {
                    "${state.dayOfWeekFormatted} • ${state.timezoneAbbr}"
                } else {
                    "${state.dayOfWeekFormatted}  •  ${state.dateFormatted} (${state.timezoneAbbr})"
                },
                color = secondaryText,
                fontSize = if (isCompact) 11.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            color = cardSurface,
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, primaryText.copy(alpha = 0.16f)),
            modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .clip(RoundedCornerShape(50))
                .clickable(
                    enabled = !isEditMode,
                    role = Role.Switch,
                    onClick = onToggleDisplayTheme
                )
                .semantics {
                    contentDescription = if (isDark) {
                        "Dark theme enabled, tap for Light theme"
                    } else {
                        "Light theme enabled, tap for Dark theme"
                    }
                }
                .testTag("launcher_theme_toggle")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedContent(
                    targetState = isDark,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "launcher_theme_icon"
                ) { darkActive ->
                    Icon(
                        imageVector = if (darkActive) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = stringResource(if (isDark) R.string.theme_dark_label else R.string.theme_light_label),
                    color = primaryText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun TelemetryStatusHomeWidget(
    state: SmartphoneUiState,
    isCompact: Boolean,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onOpenModal: (VirtualModal) -> Unit,
    onToggleBatterySaver: () -> Unit
) {
    Surface(
        color = cardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isEditMode) 1.5.dp else 1.dp,
            color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else primaryText.copy(alpha = 0.12f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !isEditMode) { onOpenModal(VirtualModal.STATUS_INSPECTOR) }
            .testTag("telemetry_summary_card")
    ) {
        Column(
            modifier = Modifier.padding(if (isCompact) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompact) 8.dp else 10.dp)
        ) {
            if (!isCompact) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Status Telemetry",
                        color = primaryText,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Surface(
                        color = if (state.batterySettings.isPowerSaverEnabled) {
                            AppIconAmber.copy(alpha = 0.22f)
                        } else {
                            primaryText.copy(alpha = 0.08f)
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !isEditMode, onClick = onToggleBatterySaver)
                            .testTag("widget_battery_saver_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatterySaver,
                                contentDescription = "Toggle Battery Saver",
                                tint = if (state.batterySettings.isPowerSaverEnabled) AppIconAmber else secondaryText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (state.batterySettings.isPowerSaverEnabled) "Saver On" else "${state.region.countryCode} • ${state.region.localeTag}",
                                color = if (state.batterySettings.isPowerSaverEnabled) AppIconAmber else MaterialTheme.colorScheme.primary,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WidgetTelemetryPill(
                    icon = if (state.battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                    label = "${state.battery.levelPercent}%",
                    sublabel = if (state.battery.isCharging) state.battery.pluggedSource else state.battery.healthLabel,
                    tint = if (state.battery.isCharging) StatusChargingTeal else primaryText,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isEditMode) { onOpenModal(VirtualModal.BATTERY_INSPECTOR) }
                        .testTag("home_battery_pill")
                )
                WidgetTelemetryPill(
                    icon = Icons.Rounded.Wifi,
                    label = state.network.label,
                    sublabel = if (state.network.isValidated) "Validated" else if (state.network.isConnected) "Connected" else "No Link",
                    tint = if (state.network.isConnected) StatusOnlineGreen else StatusOfflineRed,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickSearchHomeWidget(
    isCompact: Boolean,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onOpenUrlInChrome: (String) -> Unit,
    onOpenAppDrawer: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    fun submitQuery(raw: String) {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            onOpenAppDrawer()
            return
        }
        val url = when (val resolved = BrowserUrlHelper.resolveInput(trimmed)) {
            is BrowserInputResult.ValidWebUrl -> resolved.url
            is BrowserInputResult.SearchQueryUrl -> resolved.searchUrl
            is BrowserInputResult.BlockedScheme -> "https://www.google.com"
        }
        focusManager.clearFocus()
        query = ""
        onOpenUrlInChrome(url)
    }

    Surface(
        color = cardSurface,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isEditMode) 1.5.dp else 1.dp,
            color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else primaryText.copy(alpha = 0.14f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = if (isCompact) 4.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = query,
                    onValueChange = { query = it },
                    enabled = !isEditMode,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Search web or URL in Chrome...",
                            color = secondaryText,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search web",
                            tint = AppIconBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitQuery(query) }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        focusedTextColor = primaryText,
                        unfocusedTextColor = primaryText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("widget_quick_search_input")
                )
                IconButton(
                    onClick = { submitQuery(query) },
                    enabled = !isEditMode,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("widget_quick_search_go")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = "Go to search",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (!isCompact) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Android", "Weather", "News").forEach { topic ->
                        Surface(
                            color = primaryText.copy(alpha = 0.09f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(enabled = !isEditMode) { submitQuery(topic) }
                        ) {
                            Text(
                                text = topic,
                                color = primaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickNotesHomeWidget(
    state: SmartphoneUiState,
    isCompact: Boolean,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onOpenNotesApp: () -> Unit,
    onUpdateLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit
) {
    var draftTask by rememberSaveable { mutableStateOf("") }
    val tasks = state.homeLayout.quickTasks
    val doneCount = tasks.count { it.isDone }
    val visibleTasks = if (isCompact) tasks.take(2) else tasks

    Surface(
        color = cardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isEditMode) 1.5.dp else 1.dp,
            color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else primaryText.copy(alpha = 0.12f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isEditMode, onClick = onOpenNotesApp)
                        .padding(vertical = 2.dp, horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = "Open Notes",
                        tint = AppIconAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Quick Checklist",
                        color = primaryText,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = "$doneCount/${tasks.size} done",
                    color = AppIconAmber,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (visibleTasks.isEmpty()) {
                Text(
                    text = "All caught up! Add a quick task below.",
                    color = secondaryText,
                    fontSize = 12.sp
                )
            } else {
                visibleTasks.forEach { task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isEditMode) {
                                onUpdateLayout(if (task.isDone) "Unchecked task" else "Completed task") {
                                    HomeLayoutReducer.toggleQuickTask(it, task.id)
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("widget_quick_task_${task.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (task.isDone) "Completed" else "Incomplete",
                            tint = if (task.isDone) StatusOnlineGreen else secondaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = task.text,
                            color = if (task.isDone) secondaryText else primaryText,
                            fontSize = 12.sp,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isCompact && !isEditMode) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Delete task",
                                tint = secondaryText.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        onUpdateLayout("Removed task") {
                                            HomeLayoutReducer.removeQuickTask(it, task.id)
                                        }
                                    }
                            )
                        }
                    }
                }
            }

            if (!isCompact && tasks.size < HomeLayoutReducer.MAX_QUICK_TASKS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TextField(
                        value = draftTask,
                        onValueChange = { draftTask = it },
                        enabled = !isEditMode,
                        singleLine = true,
                        placeholder = {
                            Text("Add quick reminder...", color = secondaryText, fontSize = 11.sp)
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            if (draftTask.isNotBlank()) {
                                val textToAdd = draftTask
                                draftTask = ""
                                onUpdateLayout("Added quick task") {
                                    HomeLayoutReducer.addQuickTask(it, textToAdd)
                                }
                            }
                        }),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = primaryText.copy(alpha = 0.08f),
                            unfocusedContainerColor = primaryText.copy(alpha = 0.06f),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = primaryText,
                            unfocusedTextColor = primaryText
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("widget_quick_task_input")
                    )
                    Surface(
                        color = AppIconAmber,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isEditMode && draftTask.isNotBlank()) {
                                val textToAdd = draftTask
                                draftTask = ""
                                onUpdateLayout("Added quick task") {
                                    HomeLayoutReducer.addQuickTask(it, textToAdd)
                                }
                            }
                            .testTag("widget_quick_task_add")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add task",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class FocusTrack(
    val title: String,
    val artist: String,
    val accent: Color
)

private val focusTracks = listOf(
    FocusTrack("Sapphire Rain", "Pro Edu Focus Audio", ProEduSky),
    FocusTrack("Midnight Lo-Fi Study", "Ambient Synth Lab", AppIconViolet),
    FocusTrack("Botanical Morning", "Acoustic Calm", StatusOnlineGreen)
)

@Composable
private fun MediaControlsHomeWidget(
    mediaVolume: Int,
    isCompact: Boolean,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit
) {
    var trackIndex by rememberSaveable { mutableIntStateOf(0) }
    var isPlaying by rememberSaveable { mutableStateOf(false) }
    var progress by rememberSaveable { mutableFloatStateOf(0.32f) }
    val track = focusTracks[trackIndex % focusTracks.size]

    LaunchedEffect(isPlaying, trackIndex) {
        while (isPlaying) {
            delay(500L)
            progress = if (progress >= 0.99f) 0f else progress + 0.015f
        }
    }

    Surface(
        color = cardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isEditMode) 1.5.dp else 1.dp,
            color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else primaryText.copy(alpha = 0.12f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(track.accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = track.accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = primaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} • Vol $mediaVolume%",
                        color = secondaryText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            trackIndex = (trackIndex - 1 + focusTracks.size) % focusTracks.size
                            progress = 0f
                        },
                        enabled = !isEditMode,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("widget_media_prev")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous track",
                            tint = primaryText
                        )
                    }
                    Surface(
                        color = track.accent,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isEditMode) { isPlaying = !isPlaying }
                            .testTag("widget_media_play_pause")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            trackIndex = (trackIndex + 1) % focusTracks.size
                            progress = 0f
                        },
                        enabled = !isEditMode,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("widget_media_next")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = primaryText
                        )
                    }
                }
            }

            if (!isCompact) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = track.accent,
                    trackColor = primaryText.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPlaying) "Playing ambient session" else "Paused • Tap Play",
                        color = secondaryText,
                        fontSize = 11.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onVolumeDown,
                            enabled = !isEditMode,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                                contentDescription = "Volume down",
                                tint = primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onVolumeUp,
                            enabled = !isEditMode,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Volume up",
                                tint = primaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarAgendaHomeWidget(
    state: SmartphoneUiState,
    calendarEvents: List<VirtualCalendarEvent>,
    isCompact: Boolean,
    primaryText: Color,
    secondaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onOpenCalendar: () -> Unit
) {
    val items = remember(calendarEvents, isCompact) {
        val source = calendarEvents.ifEmpty {
            listOf(
                VirtualCalendarEvent("fallback_1", 10, "Team Design Sync", "10:30 AM", "Studio B"),
                VirtualCalendarEvent("fallback_2", 10, "Android Lab Review", "2:00 PM", "Main Campus")
            )
        }
        source.take(if (isCompact) 1 else 3)
    }

    Surface(
        color = cardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isEditMode) 1.5.dp else 1.dp,
            color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else primaryText.copy(alpha = 0.12f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !isEditMode, onClick = onOpenCalendar)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = AppIconBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Today's Agenda",
                        color = primaryText,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Text(
                    text = state.dayOfWeekFormatted,
                    color = AppIconBlue,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            items.forEach { event ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryText.copy(alpha = 0.06f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(26.dp)
                            .clip(CircleShape)
                            .background(AppIconBlue)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = event.title,
                            color = primaryText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${event.timeLabel} • ${event.location}",
                            color = secondaryText,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SystemToolsHomeWidget(
    isCompact: Boolean,
    primaryText: Color,
    cardSurface: Color,
    isEditMode: Boolean,
    onOpenModal: (VirtualModal) -> Unit,
    onPullDownShade: () -> Unit
) {
    Surface(
        color = cardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isEditMode) 1.5.dp else 1.dp,
            color = if (isEditMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else primaryText.copy(alpha = 0.12f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = if (isCompact) 4.dp else 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SystemToolChip(
                icon = Icons.Rounded.MonitorHeart,
                label = "Status",
                tint = ProEduSky,
                textColor = primaryText,
                showLabel = !isCompact,
                enabled = !isEditMode,
                onClick = { onOpenModal(VirtualModal.STATUS_INSPECTOR) },
                testTagName = "dock_status_button"
            )
            SystemToolChip(
                icon = Icons.Rounded.Public,
                label = "Region",
                tint = StatusOnlineGreen,
                textColor = primaryText,
                showLabel = !isCompact,
                enabled = !isEditMode,
                onClick = { onOpenModal(VirtualModal.REGION_PREVIEW) },
                testTagName = "dock_region_button"
            )
            SystemToolChip(
                icon = Icons.Rounded.Smartphone,
                label = "Frame",
                tint = MaterialTheme.colorScheme.secondary,
                textColor = primaryText,
                showLabel = !isCompact,
                enabled = !isEditMode,
                onClick = { onOpenModal(VirtualModal.FRAME_OPTIONS) },
                testTagName = "dock_frame_button"
            )
            SystemToolChip(
                icon = Icons.Rounded.Tune,
                label = "Shade",
                tint = primaryText,
                textColor = primaryText,
                showLabel = !isCompact,
                enabled = !isEditMode,
                onClick = onPullDownShade,
                testTagName = "dock_shade_button"
            )
        }
    }
}

@Composable
private fun SystemToolChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    textColor: Color,
    showLabel: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTagName: String
) {
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(testTagName),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
        if (showLabel) {
            Text(
                text = label,
                color = textColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WidgetTelemetryPill(
    icon: ImageVector,
    label: String,
    sublabel: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = label,
                color = tint,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sublabel,
                color = tint.copy(alpha = 0.85f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
