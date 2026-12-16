package com.example.simulator.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.simulator.apps.VirtualCalendarEvent
import com.example.simulator.model.AppCategory
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.NotificationShadeTab
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.VirtualAppId
import com.example.simulator.model.VirtualModal
import com.example.simulator.settings.BatterySettings
import com.example.simulator.settings.WallpaperOption
import com.example.ui.theme.BezelButtonMetal
import com.example.ui.theme.BezelInnerObsidian
import com.example.ui.theme.BezelOuterDark
import com.example.ui.theme.BezelOuterHighlight
import com.example.ui.theme.CameraLensGlass
import com.example.ui.theme.CameraLensGlint
import com.example.ui.theme.CameraLensRing
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduSky
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun SmartphoneShellScreen(
    state: SmartphoneUiState,
    onToggleFrameMode: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleDoNotDisturb: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    onUpdateBrightness: (Float) -> Unit,
    onPullDownShade: () -> Unit,
    onSetShadeExpanded: (Boolean) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onPressPower: () -> Unit,
    onWakeScreen: () -> Unit,
    onVolumeUp: () -> Unit,
    onVolumeDown: () -> Unit,
    onVirtualBack: () -> Unit,
    onVirtualHome: () -> Unit,
    onVirtualRecents: () -> Unit,
    onOpenAppDrawer: () -> Unit,
    onCloseAppDrawer: () -> Unit,
    onDrawerSearchChange: (String) -> Unit,
    onSelectAppCategory: (AppCategory) -> Unit,
    onLaunchApp: (VirtualAppId) -> Unit,
    onCloseActiveApp: () -> Unit,
    onRemoveRecentApp: (VirtualAppId) -> Unit,
    onOpenModal: (VirtualModal) -> Unit,
    onCloseModal: () -> Unit,
    onUpdateBatterySettings: ((BatterySettings) -> BatterySettings) -> Unit = {},
    onToggleBatterySaver: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    removableAppIds: Set<VirtualAppId> = emptySet(),
    onDeleteApp: (VirtualAppId) -> Unit = {},
    browserContent: @Composable () -> Unit = {},
    youtubeContent: @Composable () -> Unit = {},
    settingsContent: @Composable () -> Unit = {},
    calculatorContent: (@Composable () -> Unit)? = null,
    cameraContent: (@Composable () -> Unit)? = null,
    galleryContent: (@Composable () -> Unit)? = null,
    robloxContent: (@Composable () -> Unit)? = null,
    playStoreContent: (@Composable () -> Unit)? = null,
    onOpenUrlInChrome: (String) -> Unit = {},
    cameraPhotos: List<com.example.simulator.camera.CameraPhotoEntry> = emptyList(),
    virtualAppsViewModel: com.example.simulator.apps.VirtualAppsViewModel? = null,
    onSwitchToRecentApp: (VirtualAppId) -> Unit = onLaunchApp,
    onClearAllRecentApps: () -> Unit = {},
    onUpdateHomeLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit = { _, _ -> },
    onResetHomeLayout: () -> Unit = {},
    onSelectWallpaper: (WallpaperOption) -> Unit = {},
    onToggleWifi: () -> Unit = {},
    onToggleBluetooth: () -> Unit = {},
    onToggleFlashlight: () -> Unit = {},
    onToggleAirplaneMode: () -> Unit = {},
    onOpenSettingsFromShade: () -> Unit = onOpenBatterySettings,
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
    onSendDemoNotification: () -> Unit = {},
    onSetMediaVolume: (Int) -> Unit = {},
    onSetRingVolume: (Int) -> Unit = {},
    onSetNotificationVolume: (Int) -> Unit = {},
    onToggleMuteMedia: () -> Unit = {},
    onToggleVolumePanelExpanded: () -> Unit = {},
    onSetVolumeHudInteracting: (Boolean) -> Unit = {},
    onDismissVolumeHud: () -> Unit = {},
    onOpenSoundSettings: () -> Unit = {},
    calendarEvents: List<VirtualCalendarEvent> = emptyList(),
    modifier: Modifier = Modifier
) {
    val feedbackController = rememberSimulatorFeedbackController(
        hapticsEnabled = state.soundProfile.hapticsEnabled,
        touchSoundsEnabled = state.soundProfile.touchSoundsEnabled,
        mediaVolume = state.mediaVolume,
        isDoNotDisturb = state.isDoNotDisturb
    )
    val hostView = LocalView.current

    CompositionLocalProvider(LocalSimulatorFeedback provides feedbackController) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = modifier
                .fillMaxSize()
                .pointerInput(feedbackController, hostView) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final)
                        val downPos = down.position
                        val downTime = down.uptimeMillis
                        var movedTooFar = false
                        while (true) {
                            val event = awaitPointerEvent(pass = PointerEventPass.Final)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: continue
                            if (!movedTooFar && hypot(change.position.x - downPos.x, change.position.y - downPos.y) > touchSlop) {
                                movedTooFar = true
                            }
                            if (!change.pressed) {
                                val elapsed = change.uptimeMillis - downTime
                                if (!movedTooFar && elapsed < 550L && change.isConsumed) {
                                    feedbackController.triggerPassiveTapIfNotRecent(hostView)
                                }
                                break
                            }
                        }
                    }
                }
        ) {
            Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Host Simulator Control Header
            SimulatorTopBar(
                state = state,
                onToggleFrameMode = onToggleFrameMode,
                onToggleOrientation = onToggleOrientation,
                onToggleDisplayTheme = onToggleDisplayTheme,
                onPressPower = onPressPower
            )

            // Main Virtual Smartphone Viewport
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        horizontal = if (state.isFramedMode) 8.dp else 0.dp,
                        vertical = if (state.isFramedMode) 6.dp else 0.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                val isPortrait = state.orientation == DeviceOrientation.PORTRAIT
                val cornerRadius by animateDpAsState(
                    targetValue = if (state.isFramedMode) 32.dp else 0.dp,
                    animationSpec = spring(),
                    label = "screen_corner_radius"
                )

                if (!state.isFramedMode) {
                    // Edge-to-edge full display mode
                    VirtualScreenContent(
                        state = state,
                        screenCornerRadius = cornerRadius,
                        hasCenterCameraCutout = false,
                        onToggleDisplayTheme = onToggleDisplayTheme,
                        onToggleTimeFormat = onToggleTimeFormat,
                        onToggleDoNotDisturb = onToggleDoNotDisturb,
                        onToggleNavigationMode = onToggleNavigationMode,
                        onToggleOrientation = onToggleOrientation,
                        onToggleFrameMode = onToggleFrameMode,
                        onUpdateBrightness = onUpdateBrightness,
                        onPullDownShade = onPullDownShade,
                        onSetShadeExpanded = onSetShadeExpanded,
                        onDismissNotification = onDismissNotification,
                        onClearAllNotifications = onClearAllNotifications,
                        onWakeScreen = onWakeScreen,
                        onVirtualBack = onVirtualBack,
                        onVirtualHome = onVirtualHome,
                        onVirtualRecents = onVirtualRecents,
                        onOpenAppDrawer = onOpenAppDrawer,
                        onCloseAppDrawer = onCloseAppDrawer,
                        onDrawerSearchChange = onDrawerSearchChange,
                        onSelectAppCategory = onSelectAppCategory,
                        onLaunchApp = onLaunchApp,
                        onCloseActiveApp = onCloseActiveApp,
                        onRemoveRecentApp = onRemoveRecentApp,
                        onOpenModal = onOpenModal,
                        onCloseModal = onCloseModal,
                        onUpdateBatterySettings = onUpdateBatterySettings,
                        onToggleBatterySaver = onToggleBatterySaver,
                        onOpenBatterySettings = onOpenBatterySettings,
                        removableAppIds = removableAppIds,
                        onDeleteApp = onDeleteApp,
                        browserContent = browserContent,
                        youtubeContent = youtubeContent,
                        settingsContent = settingsContent,
                        calculatorContent = calculatorContent,
                        cameraContent = cameraContent,
                        galleryContent = galleryContent,
                        robloxContent = robloxContent,
                        playStoreContent = playStoreContent,
                        onOpenUrlInChrome = onOpenUrlInChrome,
                        cameraPhotos = cameraPhotos,
                        virtualAppsViewModel = virtualAppsViewModel,
                        onSwitchToRecentApp = onSwitchToRecentApp,
                        onClearAllRecentApps = onClearAllRecentApps,
                        onUpdateHomeLayout = onUpdateHomeLayout,
                        onResetHomeLayout = onResetHomeLayout,
                        onSelectWallpaper = onSelectWallpaper,
                        onToggleWifi = onToggleWifi,
                        onToggleBluetooth = onToggleBluetooth,
                        onToggleFlashlight = onToggleFlashlight,
                        onToggleAirplaneMode = onToggleAirplaneMode,
                        onOpenSettingsFromShade = onOpenSettingsFromShade,
                        onSelectShadeTab = onSelectShadeTab,
                        onSelectNotificationFilter = onSelectNotificationFilter,
                        onMarkNotificationRead = onMarkNotificationRead,
                        onMarkAllNotificationsRead = onMarkAllNotificationsRead,
                        onReplyToNotification = onReplyToNotification,
                        onOpenNotificationTarget = onOpenNotificationTarget,
                        onSnoozeNotification = onSnoozeNotification,
                        onToggleNotificationHistory = onToggleNotificationHistory,
                        onRestoreNotificationFromHistory = onRestoreNotificationFromHistory,
                        onDeleteHistoryEntry = onDeleteHistoryEntry,
                        onClearNotificationHistory = onClearNotificationHistory,
                        onSendDemoNotification = onSendDemoNotification,
                        onPressPower = onPressPower,
                        onVolumeUp = onVolumeUp,
                        onVolumeDown = onVolumeDown,
                        onSetMediaVolume = onSetMediaVolume,
                        onSetRingVolume = onSetRingVolume,
                        onSetNotificationVolume = onSetNotificationVolume,
                        onToggleMuteMedia = onToggleMuteMedia,
                        onToggleVolumePanelExpanded = onToggleVolumePanelExpanded,
                        onSetVolumeHudInteracting = onSetVolumeHudInteracting,
                        onDismissVolumeHud = onDismissVolumeHud,
                        onOpenSoundSettings = onOpenSoundSettings,
                        calendarEvents = calendarEvents,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Realistic Titanium Smartphone Chassis + Physical Side Controls
                    val sideButtonRail = 22.dp
                    val availW = (maxWidth - sideButtonRail).coerceAtLeast(220.dp)
                    val availH = maxHeight.coerceAtLeast(260.dp)

                    val targetRatio = if (isPortrait) 9f / 19.2f else 19.2f / 9f
                    val (chassisW, chassisH) = computeFittedDimensions(
                        maxW = availW,
                        maxH = availH,
                        aspectRatio = targetRatio
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Hardware Bezel Body
                        Box(
                            modifier = Modifier
                                .size(width = chassisW, height = chassisH)
                                .shadow(
                                    elevation = 22.dp,
                                    shape = RoundedCornerShape(42.dp),
                                    ambientColor = ProEduSky.copy(alpha = 0.25f)
                                )
                                .clip(RoundedCornerShape(42.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            BezelOuterHighlight,
                                            BezelOuterDark,
                                            BezelInnerObsidian
                                        )
                                    )
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = BezelOuterHighlight.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(42.dp)
                                )
                                .padding(9.dp)
                                .testTag("smartphone_chassis")
                        ) {
                            // Inner glass display surface
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(cornerRadius))
                                    .background(BezelInnerObsidian)
                            ) {
                                VirtualScreenContent(
                                    state = state,
                                    screenCornerRadius = cornerRadius,
                                    hasCenterCameraCutout = isPortrait,
                                    onToggleDisplayTheme = onToggleDisplayTheme,
                                    onToggleTimeFormat = onToggleTimeFormat,
                                    onToggleDoNotDisturb = onToggleDoNotDisturb,
                                    onToggleNavigationMode = onToggleNavigationMode,
                                    onToggleOrientation = onToggleOrientation,
                                    onToggleFrameMode = onToggleFrameMode,
                                    onUpdateBrightness = onUpdateBrightness,
                                    onPullDownShade = onPullDownShade,
                                    onSetShadeExpanded = onSetShadeExpanded,
                                    onDismissNotification = onDismissNotification,
                                    onClearAllNotifications = onClearAllNotifications,
                                    onWakeScreen = onWakeScreen,
                                    onVirtualBack = onVirtualBack,
                                    onVirtualHome = onVirtualHome,
                                    onVirtualRecents = onVirtualRecents,
                                    onOpenAppDrawer = onOpenAppDrawer,
                                    onCloseAppDrawer = onCloseAppDrawer,
                                    onDrawerSearchChange = onDrawerSearchChange,
                                    onSelectAppCategory = onSelectAppCategory,
                                    onLaunchApp = onLaunchApp,
                                    onCloseActiveApp = onCloseActiveApp,
                                    onRemoveRecentApp = onRemoveRecentApp,
                                    onOpenModal = onOpenModal,
                                    onCloseModal = onCloseModal,
                                    onUpdateBatterySettings = onUpdateBatterySettings,
                                    onToggleBatterySaver = onToggleBatterySaver,
                                    onOpenBatterySettings = onOpenBatterySettings,
                                    removableAppIds = removableAppIds,
                                    onDeleteApp = onDeleteApp,
                                    browserContent = browserContent,
                                    youtubeContent = youtubeContent,
                                    settingsContent = settingsContent,
                                    calculatorContent = calculatorContent,
                                    cameraContent = cameraContent,
                                    galleryContent = galleryContent,
                                    robloxContent = robloxContent,
                                    playStoreContent = playStoreContent,
                                    onOpenUrlInChrome = onOpenUrlInChrome,
                                    cameraPhotos = cameraPhotos,
                                    virtualAppsViewModel = virtualAppsViewModel,
                                    onSwitchToRecentApp = onSwitchToRecentApp,
                                    onClearAllRecentApps = onClearAllRecentApps,
                                    onUpdateHomeLayout = onUpdateHomeLayout,
                                    onResetHomeLayout = onResetHomeLayout,
                                    onSelectWallpaper = onSelectWallpaper,
                                    onToggleWifi = onToggleWifi,
                                    onToggleBluetooth = onToggleBluetooth,
                                    onToggleFlashlight = onToggleFlashlight,
                                    onToggleAirplaneMode = onToggleAirplaneMode,
                                    onOpenSettingsFromShade = onOpenSettingsFromShade,
                                    onSelectShadeTab = onSelectShadeTab,
                                    onSelectNotificationFilter = onSelectNotificationFilter,
                                    onMarkNotificationRead = onMarkNotificationRead,
                                    onMarkAllNotificationsRead = onMarkAllNotificationsRead,
                                    onReplyToNotification = onReplyToNotification,
                                    onOpenNotificationTarget = onOpenNotificationTarget,
                                    onSnoozeNotification = onSnoozeNotification,
                                    onToggleNotificationHistory = onToggleNotificationHistory,
                                    onRestoreNotificationFromHistory = onRestoreNotificationFromHistory,
                                    onDeleteHistoryEntry = onDeleteHistoryEntry,
                                    onClearNotificationHistory = onClearNotificationHistory,
                                    onSendDemoNotification = onSendDemoNotification,
                                    onPressPower = onPressPower,
                                    onVolumeUp = onVolumeUp,
                                    onVolumeDown = onVolumeDown,
                                    onSetMediaVolume = onSetMediaVolume,
                                    onSetRingVolume = onSetRingVolume,
                                    onSetNotificationVolume = onSetNotificationVolume,
                                    onToggleMuteMedia = onToggleMuteMedia,
                                    onToggleVolumePanelExpanded = onToggleVolumePanelExpanded,
                                    onSetVolumeHudInteracting = onSetVolumeHudInteracting,
                                    onDismissVolumeHud = onDismissVolumeHud,
                                    onOpenSoundSettings = onOpenSoundSettings,
                                    calendarEvents = calendarEvents,
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Optical punch-hole camera & micro speaker grille
                                if (isPortrait) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .padding(top = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CameraCutout()
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .padding(start = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CameraCutout()
                                    }
                                }
                            }

                            // Subtle top bezel earpiece slit (Portrait)
                            if (isPortrait) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 1.dp)
                                        .width(44.dp)
                                        .height(2.5.dp)
                                        .clip(CircleShape)
                                        .background(BezelButtonMetal)
                                )
                            }
                        }

                        // Physical Right-Edge Hardware Buttons (Volume Up, Volume Down, Power)
                        Column(
                            modifier = Modifier
                                .height(chassisH * 0.56f)
                                .padding(start = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.Start
                        ) {
                            PhysicalSideButton(
                                visualHeight = 36.dp,
                                label = stringResource(R.string.volume_up_desc),
                                accentColor = BezelOuterHighlight,
                                pressedAccentColor = ProEduSky,
                                enableHoldRepeat = true,
                                onClick = onVolumeUp,
                                testTagName = "hardware_volume_up"
                            )
                            PhysicalSideButton(
                                visualHeight = 36.dp,
                                label = stringResource(R.string.volume_down_desc),
                                accentColor = BezelOuterHighlight,
                                pressedAccentColor = ProEduSky,
                                enableHoldRepeat = true,
                                onClick = onVolumeDown,
                                testTagName = "hardware_volume_down"
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            PhysicalSideButton(
                                visualHeight = 46.dp,
                                label = stringResource(R.string.power_button_desc),
                                accentColor = ProEduSky.copy(alpha = 0.75f),
                                pressedAccentColor = ProEduSky,
                                enableHoldRepeat = false,
                                onClick = onPressPower,
                                testTagName = "hardware_power_button"
                            )
                        }
                    }
                }
            }

            // Subtle Developer Attribution Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.developer_credit),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = state.lastHardwareEvent,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
    }
}

@Composable
private fun SimulatorTopBar(
    state: SmartphoneUiState,
    onToggleFrameMode: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleDisplayTheme: () -> Unit,
    onPressPower: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${state.region.countryCode} • ${state.region.timeZoneId}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = state.isFramedMode,
                onClick = onToggleFrameMode,
                label = {
                    Text(
                        text = if (state.isFramedMode) "Frame" else "Full",
                        fontSize = 11.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = if (state.isFramedMode) Icons.Rounded.PhoneAndroid else Icons.Rounded.CropFree,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("frame_mode_toggle")
            )

            FilterChip(
                selected = state.orientation == DeviceOrientation.LANDSCAPE,
                onClick = onToggleOrientation,
                label = {
                    Text(
                        text = if (state.orientation == DeviceOrientation.PORTRAIT) "9:19" else "19:9",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                },
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("orientation_toggle")
            )

            IconButton(
                onClick = onToggleDisplayTheme,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toolbar_theme_toggle")
            ) {
                Icon(
                    imageVector = if (state.isDarkDisplay) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    contentDescription = stringResource(R.string.theme_toggle_desc),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(
                onClick = onPressPower,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toolbar_power_toggle")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = stringResource(R.string.power_button_desc),
                    tint = if (state.isScreenAwake) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            }
        }
    }
}

@Composable
private fun VirtualScreenContent(
    state: SmartphoneUiState,
    screenCornerRadius: Dp,
    hasCenterCameraCutout: Boolean,
    onToggleDisplayTheme: () -> Unit,
    onToggleTimeFormat: () -> Unit,
    onToggleDoNotDisturb: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleFrameMode: () -> Unit,
    onUpdateBrightness: (Float) -> Unit,
    onPullDownShade: () -> Unit,
    onSetShadeExpanded: (Boolean) -> Unit,
    onDismissNotification: (String) -> Unit,
    onClearAllNotifications: () -> Unit,
    onWakeScreen: () -> Unit,
    onVirtualBack: () -> Unit,
    onVirtualHome: () -> Unit,
    onVirtualRecents: () -> Unit,
    onOpenAppDrawer: () -> Unit,
    onCloseAppDrawer: () -> Unit,
    onDrawerSearchChange: (String) -> Unit,
    onSelectAppCategory: (AppCategory) -> Unit,
    onLaunchApp: (VirtualAppId) -> Unit,
    onCloseActiveApp: () -> Unit,
    onRemoveRecentApp: (VirtualAppId) -> Unit,
    onOpenModal: (VirtualModal) -> Unit,
    onCloseModal: () -> Unit,
    onUpdateBatterySettings: ((BatterySettings) -> BatterySettings) -> Unit = {},
    onToggleBatterySaver: () -> Unit = {},
    onOpenBatterySettings: () -> Unit = {},
    removableAppIds: Set<VirtualAppId> = emptySet(),
    onDeleteApp: (VirtualAppId) -> Unit = {},
    browserContent: @Composable () -> Unit = {},
    youtubeContent: @Composable () -> Unit = {},
    settingsContent: @Composable () -> Unit = {},
    calculatorContent: (@Composable () -> Unit)? = null,
    cameraContent: (@Composable () -> Unit)? = null,
    galleryContent: (@Composable () -> Unit)? = null,
    robloxContent: (@Composable () -> Unit)? = null,
    playStoreContent: (@Composable () -> Unit)? = null,
    onOpenUrlInChrome: (String) -> Unit = {},
    cameraPhotos: List<com.example.simulator.camera.CameraPhotoEntry> = emptyList(),
    virtualAppsViewModel: com.example.simulator.apps.VirtualAppsViewModel? = null,
    onSwitchToRecentApp: (VirtualAppId) -> Unit = onLaunchApp,
    onClearAllRecentApps: () -> Unit = {},
    onUpdateHomeLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit = { _, _ -> },
    onResetHomeLayout: () -> Unit = {},
    onSelectWallpaper: (WallpaperOption) -> Unit = {},
    onToggleWifi: () -> Unit = {},
    onToggleBluetooth: () -> Unit = {},
    onToggleFlashlight: () -> Unit = {},
    onToggleAirplaneMode: () -> Unit = {},
    onOpenSettingsFromShade: () -> Unit = onOpenBatterySettings,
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
    onSendDemoNotification: () -> Unit = {},
    onPressPower: () -> Unit = {},
    onVolumeUp: () -> Unit = {},
    onVolumeDown: () -> Unit = {},
    onSetMediaVolume: (Int) -> Unit = {},
    onSetRingVolume: (Int) -> Unit = {},
    onSetNotificationVolume: (Int) -> Unit = {},
    onToggleMuteMedia: () -> Unit = {},
    onToggleVolumePanelExpanded: () -> Unit = {},
    onSetVolumeHudInteracting: (Boolean) -> Unit = {},
    onDismissVolumeHud: () -> Unit = {},
    onOpenSoundSettings: () -> Unit = {},
    calendarEvents: List<VirtualCalendarEvent> = emptyList(),
    modifier: Modifier = Modifier
) {
    val statusContentColor by animateColorAsState(
        targetValue = if (state.isDarkDisplay || !state.isScreenAwake) {
            Color.White
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 220),
        label = "virtual_status_content_color"
    )
    val statusBarBgColor by animateColorAsState(
        targetValue = when {
            state.isDarkDisplay && state.isOledDarkEnabled -> Color.Black.copy(alpha = 0.88f)
            state.isDarkDisplay -> BezelInnerObsidian.copy(alpha = 0.72f)
            else -> Color.White.copy(alpha = 0.88f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "virtual_status_bg_color"
    )
    val navBgColor by animateColorAsState(
        targetValue = when {
            state.isDarkDisplay && state.isOledDarkEnabled -> Color.Black.copy(alpha = 0.92f)
            state.isDarkDisplay -> BezelInnerObsidian.copy(alpha = 0.84f)
            else -> Color.White.copy(alpha = 0.90f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "virtual_nav_bg_color"
    )

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val hostView = LocalView.current
    val feedback = LocalSimulatorFeedback.current
    var viewportWidthPx by remember { mutableFloatStateOf(360f) }
    var viewportHeightPx by remember { mutableFloatStateOf(640f) }
    var shadePullFraction by remember { mutableStateOf<Float?>(null) }

    val latestState by rememberUpdatedState(state)
    val latestOnBack by rememberUpdatedState(onVirtualBack)
    val latestOnHome by rememberUpdatedState(onVirtualHome)
    val latestOnRecents by rememberUpdatedState(onVirtualRecents)
    val latestOnOpenDrawer by rememberUpdatedState(onOpenAppDrawer)
    val latestOnSwitchApp by rememberUpdatedState(onSwitchToRecentApp)

    val homeThresholdPx = with(density) { 82.dp.toPx() }
    val recentsThresholdPx = with(density) { 38.dp.toPx() }
    val horizontalSwitchThresholdPx = with(density) { 54.dp.toPx() }
    val edgeBackTriggerPx = with(density) { 44.dp.toPx() }
    val edgeBackMaxPx = with(density) { 84.dp.toPx() }
    val flingVelocityThreshold = with(density) { 680.dp.toPx() }

    val bottomDragX = remember { Animatable(0f) }
    val bottomDragY = remember { Animatable(0f) }
    var activeBottomAxis by remember { mutableStateOf<BottomGestureAxis?>(null) }
    var heldInRecentsZone by remember { mutableStateOf(false) }

    var activeEdgeSide by remember { mutableStateOf<ActiveEdgeSide?>(null) }
    val edgeBackDragPx = remember { Animatable(0f) }
    var edgeBackVerticalOffsetPx by remember { mutableFloatStateOf(0f) }

    val currentVisibleAppId = if (state.isRecentsOpen) null else state.activeAppId
    val hasForegroundLayer = !state.isRecentsOpen && (
        state.activeAppId != null ||
            state.isAppDrawerOpen ||
            state.isShadeExpanded ||
            state.activeModal != VirtualModal.NONE
        )

    // Detect brief pause while dragging up in the Recents trigger band
    val dragUpPx = (-bottomDragY.value).coerceAtLeast(0f)
    val dragUpBucket = (dragUpPx / with(density) { 12.dp.toPx() }).toInt()
    LaunchedEffect(activeBottomAxis, dragUpBucket) {
        if (activeBottomAxis == BottomGestureAxis.UP && dragUpPx >= recentsThresholdPx) {
            delay(240L)
            if (activeBottomAxis == BottomGestureAxis.UP && (-bottomDragY.value) >= recentsThresholdPx) {
                heldInRecentsZone = true
            }
        } else {
            heldInRecentsZone = false
        }
    }

    val horizontalDirection = if (bottomDragX.value >= 0f) {
        GestureSwitchDirection.TO_OLDER_RECENT
    } else {
        GestureSwitchDirection.TO_NEWER_RECENT
    }
    val horizontalTargetAppId = if (activeBottomAxis == BottomGestureAxis.HORIZONTAL || abs(bottomDragX.value) > 2f) {
        EdgeGesturePolicy.resolveHorizontalSwitchTarget(
            activeAppId = currentVisibleAppId,
            recentApps = state.recentApps,
            direction = horizontalDirection
        )
    } else {
        null
    }

    val liveBottomOutcome = EdgeGesturePolicy.resolveBottomSwipeOutcome(
        dragUpPx = dragUpPx,
        velocityY = 0f,
        heldInRecentsZone = heldInRecentsZone,
        hasForegroundLayer = hasForegroundLayer,
        hasRecentApps = state.recentApps.isNotEmpty(),
        homeThresholdPx = homeThresholdPx,
        recentsThresholdPx = recentsThresholdPx,
        flingVelocityThreshold = flingVelocityThreshold
    )

    val upwardProgress = (dragUpPx / with(density) { 150.dp.toPx() }).coerceIn(0f, 1f)
    val horizontalProgress = horizontalDragToProgress(bottomDragX.value, viewportWidthPx)
    val edgeBackProgress = (edgeBackDragPx.value / edgeBackMaxPx).coerceIn(0f, 1f)
    val isEdgeBackReady = edgeBackDragPx.value >= edgeBackTriggerPx
    val isHorizontalReady = activeBottomAxis == BottomGestureAxis.HORIZONTAL &&
        abs(bottomDragX.value) >= horizontalSwitchThresholdPx &&
        horizontalTargetAppId != null

    LaunchedEffect(heldInRecentsZone) {
        if (heldInRecentsZone) {
            feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
        }
    }
    LaunchedEffect(isEdgeBackReady) {
        if (isEdgeBackReady) {
            feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
        }
    }
    LaunchedEffect(isHorizontalReady) {
        if (isHorizontalReady) {
            feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(screenCornerRadius))
            .testTag("virtual_display")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Dynamic Realistic Virtual Status Bar with continuous pull-down tracking
            VirtualStatusBar(
                clockTime = state.clockTimeFormatted,
                notifications = state.notifications,
                network = state.effectiveNetwork,
                battery = state.battery,
                batterySettings = state.batterySettings,
                isDoNotDisturb = state.isDoNotDisturb,
                hasCenterCameraCutout = hasCenterCameraCutout,
                contentColor = statusContentColor,
                onPullDownShade = onPullDownShade,
                onBatteryClick = { onOpenModal(VirtualModal.BATTERY_INSPECTOR) },
                isAirplaneMode = state.isAirplaneMode,
                isBluetoothEnabled = state.isBluetoothEnabled,
                isFlashlightEnabled = state.isFlashlightEnabled,
                onShadeDragDelta = { deltaY ->
                    if (state.isScreenAwake) {
                        val travelPx = (viewportHeightPx * 0.52f).coerceAtLeast(180f)
                        val base = shadePullFraction ?: if (state.isShadeExpanded) 1f else 0f
                        shadePullFraction = (base + deltaY / travelPx).coerceIn(0f, 1f)
                    }
                },
                onShadeDragEnd = { cumulativeDrag ->
                    val current = shadePullFraction
                    if (current != null && state.isScreenAwake) {
                        val shouldExpand = current >= 0.24f || cumulativeDrag > 42f
                        feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                        onSetShadeExpanded(shouldExpand)
                    }
                    shadePullFraction = null
                },
                modifier = Modifier.background(statusBarBgColor)
            )

            // Main Display Area (Home + Animated Foreground Layer + Recents + Edge Gestures)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .onSizeChanged {
                        viewportWidthPx = it.width.toFloat().coerceAtLeast(1f)
                        viewportHeightPx = it.height.toFloat().coerceAtLeast(1f)
                    }
            ) {
                val homeParallaxScale = if (hasForegroundLayer && upwardProgress > 0f) {
                    0.95f + 0.05f * upwardProgress
                } else {
                    1f
                }

                // Base Home & Recents Carousel Layer
                VirtualHomeScreen(
                    state = state,
                    onPullDownShade = onPullDownShade,
                    onOpenAppDrawer = onOpenAppDrawer,
                    onLaunchApp = onLaunchApp,
                    onRemoveRecentApp = onRemoveRecentApp,
                    onOpenModal = onOpenModal,
                    onCloseModal = onCloseModal,
                    onResumeHome = onVirtualHome,
                    onToggleOrientation = onToggleOrientation,
                    onToggleFrameMode = onToggleFrameMode,
                    onToggleDisplayTheme = onToggleDisplayTheme,
                    onToggleTimeFormat = onToggleTimeFormat,
                    onToggleNavigationMode = onToggleNavigationMode,
                    removableAppIds = removableAppIds,
                    onDeleteApp = onDeleteApp,
                    onClearAllRecentApps = onClearAllRecentApps,
                    onUpdateHomeLayout = onUpdateHomeLayout,
                    onResetHomeLayout = onResetHomeLayout,
                    onSelectWallpaper = onSelectWallpaper,
                    onToggleBatterySaver = onToggleBatterySaver,
                    onOpenUrlInChrome = onOpenUrlInChrome,
                    onVolumeUp = onVolumeUp,
                    onVolumeDown = onVolumeDown,
                    calendarEvents = calendarEvents,
                    modifier = Modifier.graphicsLayer {
                        scaleX = homeParallaxScale
                        scaleY = homeParallaxScale
                        if (!hasForegroundLayer && abs(bottomDragX.value) > 0.5f) {
                            translationX = bottomDragX.value * 0.85f
                        }
                    }
                )

                // Adjacent Recent App Live Preview (slides in during horizontal bottom-edge swipe)
                if (abs(bottomDragX.value) > 1f) {
                    AdjacentRecentPreviewCard(
                        targetAppId = horizontalTargetAppId,
                        fromLeftSide = bottomDragX.value > 0f,
                        dragProgress = horizontalProgress,
                        viewportWidthPx = viewportWidthPx,
                        isDarkDisplay = state.isDarkDisplay
                    )
                }

                // Foreground Interactive Layer with Live Edge-Swipe Transforms
                val edgeScale = 1f - 0.045f * edgeBackProgress
                val edgeShiftX = when (activeEdgeSide) {
                    ActiveEdgeSide.LEFT -> with(density) { 14.dp.toPx() } * edgeBackProgress
                    ActiveEdgeSide.RIGHT -> -with(density) { 14.dp.toPx() } * edgeBackProgress
                    null -> 0f
                }
                val fgScale = if (hasForegroundLayer) {
                    minOf(dragDistanceToScale(upwardProgress), 1f - 0.06f * horizontalProgress, edgeScale)
                } else {
                    edgeScale
                }
                val fgCorner = if (hasForegroundLayer) {
                    maxOf(
                        dragDistanceToCornerDp(upwardProgress),
                        22f * horizontalProgress,
                        18f * edgeBackProgress
                    ).dp
                } else {
                    0.dp
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (hasForegroundLayer) {
                                translationX = bottomDragX.value * 0.92f + edgeShiftX
                                translationY = bottomDragY.value * 0.62f
                                scaleX = fgScale
                                scaleY = fgScale
                                if (fgCorner > 0.dp) {
                                    clip = true
                                    shape = RoundedCornerShape(fgCorner)
                                }
                            } else {
                                translationX = edgeShiftX
                                scaleX = edgeScale
                                scaleY = edgeScale
                            }
                        }
                ) {
                    LaunchedAppViewport(
                        activeAppId = if (state.isRecentsOpen) null else state.activeAppId,
                        state = state,
                        onMinimizeToHome = onVirtualHome,
                        onCloseApp = { appId ->
                            onRemoveRecentApp(appId)
                            onCloseActiveApp()
                        },
                        onOpenDrawer = onOpenAppDrawer,
                        onLaunchApp = onLaunchApp,
                        onOpenUrlInChrome = onOpenUrlInChrome,
                        cameraPhotos = cameraPhotos,
                        virtualAppsViewModel = virtualAppsViewModel,
                        browserContent = browserContent,
                        youtubeContent = youtubeContent,
                        settingsContent = settingsContent,
                        calculatorContent = calculatorContent,
                        cameraContent = cameraContent,
                        galleryContent = galleryContent,
                        robloxContent = robloxContent,
                        playStoreContent = playStoreContent
                    )

                    AppDrawerOverlay(
                        visible = state.isAppDrawerOpen,
                        searchQuery = state.drawerSearchQuery,
                        selectedCategory = state.selectedAppCategory,
                        isDarkDisplay = state.isDarkDisplay,
                        onSearchQueryChange = onDrawerSearchChange,
                        onSelectCategory = onSelectAppCategory,
                        onLaunchApp = onLaunchApp,
                        onDismiss = onCloseAppDrawer,
                        installedAppIds = state.installedAppIds,
                        removableAppIds = removableAppIds,
                        onDeleteApp = onDeleteApp,
                        iconPack = state.homeLayout.iconPack
                    )

                    QuickSettingsShade(
                        visible = state.isShadeExpanded,
                        state = state,
                        onDismissShade = {
                            shadePullFraction = null
                            onSetShadeExpanded(false)
                        },
                        onToggleOrientation = onToggleOrientation,
                        onToggleDisplayTheme = onToggleDisplayTheme,
                        onToggleTimeFormat = onToggleTimeFormat,
                        onToggleDoNotDisturb = onToggleDoNotDisturb,
                        onToggleNavigationMode = onToggleNavigationMode,
                        onToggleBatterySaver = onToggleBatterySaver,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onUpdateBrightness = onUpdateBrightness,
                        onOpenInspector = { onOpenModal(VirtualModal.STATUS_INSPECTOR) },
                        onDismissNotification = onDismissNotification,
                        onClearAllNotifications = onClearAllNotifications,
                        onToggleWifi = onToggleWifi,
                        onToggleBluetooth = onToggleBluetooth,
                        onToggleFlashlight = onToggleFlashlight,
                        onToggleAirplaneMode = onToggleAirplaneMode,
                        onOpenSettings = onOpenSettingsFromShade,
                        onPressPower = onPressPower,
                        onSelectShadeTab = onSelectShadeTab,
                        onSelectNotificationFilter = onSelectNotificationFilter,
                        onMarkNotificationRead = onMarkNotificationRead,
                        onMarkAllNotificationsRead = onMarkAllNotificationsRead,
                        onReplyToNotification = onReplyToNotification,
                        onOpenNotificationTarget = onOpenNotificationTarget,
                        onSnoozeNotification = onSnoozeNotification,
                        onToggleNotificationHistory = onToggleNotificationHistory,
                        onRestoreNotificationFromHistory = onRestoreNotificationFromHistory,
                        onDeleteHistoryEntry = onDeleteHistoryEntry,
                        onClearNotificationHistory = onClearNotificationHistory,
                        onLaunchAppFromHistory = onLaunchApp,
                        onSendDemoNotification = onSendDemoNotification,
                        pullProgress = shadePullFraction,
                        onHandleDragDelta = { deltaY ->
                            val travelPx = (viewportHeightPx * 0.52f).coerceAtLeast(180f)
                            val base = shadePullFraction ?: 1f
                            shadePullFraction = (base + deltaY / travelPx).coerceIn(0f, 1f)
                        },
                        onHandleDragEnd = { totalDrag ->
                            val current = shadePullFraction ?: 1f
                            val shouldDismiss = current < 0.72f || totalDrag < -42f
                            if (shouldDismiss) {
                                feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                onSetShadeExpanded(false)
                            }
                            shadePullFraction = null
                        }
                    )

                    if (state.activeModal != VirtualModal.NONE) {
                        VirtualModalDialog(
                            state = state,
                            onClose = onCloseModal,
                            onToggleOrientation = onToggleOrientation,
                            onToggleFrameMode = onToggleFrameMode,
                            onToggleDisplayTheme = onToggleDisplayTheme,
                            onToggleTimeFormat = onToggleTimeFormat,
                            onToggleNavigationMode = onToggleNavigationMode,
                            onUpdateBatterySettings = onUpdateBatterySettings,
                            onToggleBatterySaver = onToggleBatterySaver,
                            onOpenBatterySettings = onOpenBatterySettings
                        )
                    }
                }

                // Side-Edge Predictive Back Gesture Strips (active whenever an overlay/app can go back)
                val canEdgeBack = hasForegroundLayer || state.isRecentsOpen
                if (canEdgeBack && state.isScreenAwake) {
                    EdgeBackSwipeStrip(
                        side = ActiveEdgeSide.LEFT,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .width(18.dp)
                            .fillMaxHeight(),
                        onDragStart = { startY ->
                            activeEdgeSide = ActiveEdgeSide.LEFT
                            edgeBackVerticalOffsetPx = startY
                        },
                        onDragDelta = { inwardPx ->
                            scope.launch {
                                edgeBackDragPx.snapTo((edgeBackDragPx.value + inwardPx).coerceIn(0f, edgeBackMaxPx * 1.25f))
                            }
                        },
                        onDragFinish = { velocityInward ->
                            val shouldTrigger = edgeBackDragPx.value >= edgeBackTriggerPx || velocityInward >= flingVelocityThreshold
                            scope.launch {
                                if (shouldTrigger) {
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    latestOnBack()
                                }
                                edgeBackDragPx.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                activeEdgeSide = null
                            }
                        }
                    )

                    EdgeBackSwipeStrip(
                        side = ActiveEdgeSide.RIGHT,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .width(18.dp)
                            .fillMaxHeight(),
                        onDragStart = { startY ->
                            activeEdgeSide = ActiveEdgeSide.RIGHT
                            edgeBackVerticalOffsetPx = startY
                        },
                        onDragDelta = { inwardPx ->
                            scope.launch {
                                edgeBackDragPx.snapTo((edgeBackDragPx.value + inwardPx).coerceIn(0f, edgeBackMaxPx * 1.25f))
                            }
                        },
                        onDragFinish = { velocityInward ->
                            val shouldTrigger = edgeBackDragPx.value >= edgeBackTriggerPx || velocityInward >= flingVelocityThreshold
                            scope.launch {
                                if (shouldTrigger) {
                                    feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                    latestOnBack()
                                }
                                edgeBackDragPx.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                activeEdgeSide = null
                            }
                        }
                    )
                }

                // Floating Edge-Back Teardrop Indicator
                val currentEdgeSide = activeEdgeSide
                if (currentEdgeSide != null && edgeBackProgress > 0.02f) {
                    EdgeBackIndicatorBubble(
                        side = currentEdgeSide,
                        progress = edgeBackProgress,
                        isReady = isEdgeBackReady,
                        verticalBiasPx = (edgeBackVerticalOffsetPx - 120f).coerceIn(-140f, 140f),
                        modifier = Modifier.align(
                            if (currentEdgeSide == ActiveEdgeSide.LEFT) Alignment.CenterStart else Alignment.CenterEnd
                        )
                    )
                }

                // Floating Bottom Gesture HUD Pill (shown while dragging up or horizontally)
                val showGestureHud = activeBottomAxis != null &&
                    (dragUpPx > 14f || abs(bottomDragX.value) > 14f)
                BottomGestureHintPill(
                    visible = showGestureHud,
                    outcome = liveBottomOutcome,
                    horizontalTargetAppId = horizontalTargetAppId,
                    isHorizontalMode = activeBottomAxis == BottomGestureAxis.HORIZONTAL,
                    isHorizontalReady = abs(bottomDragX.value) >= horizontalSwitchThresholdPx,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp)
                )

                VolumeControlOverlay(
                    state = state,
                    onSetMediaVolume = onSetMediaVolume,
                    onSetRingVolume = onSetRingVolume,
                    onSetNotificationVolume = onSetNotificationVolume,
                    onToggleMuteMedia = onToggleMuteMedia,
                    onToggleExpanded = onToggleVolumePanelExpanded,
                    onToggleDoNotDisturb = onToggleDoNotDisturb,
                    onInteractingChange = onSetVolumeHudInteracting,
                    onOpenSoundSettings = onOpenSoundSettings,
                    onDismiss = onDismissVolumeHud,
                    modifier = Modifier.matchParentSize()
                )
            }

            // Virtual Android Navigation Bar + Seamless Bottom-Edge Gesture Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(state.isScreenAwake) {
                        if (!latestState.isScreenAwake) return@pointerInput
                        val touchSlop = viewConfiguration.touchSlop
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            var totalDx = 0f
                            var totalDy = 0f
                            var lockedAxis: BottomGestureAxis? = null
                            val velocityTracker = VelocityTracker()
                            velocityTracker.addPosition(down.uptimeMillis, down.position)

                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Main)
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.first()
                                if (!change.pressed) {
                                    break
                                }
                                val delta = change.positionChange()
                                totalDx += delta.x
                                totalDy += delta.y
                                velocityTracker.addPosition(change.uptimeMillis, change.position)

                                if (lockedAxis == null) {
                                    if (hypot(totalDx, totalDy) > touchSlop) {
                                        if (abs(totalDx) >= abs(totalDy) * 0.95f) {
                                            lockedAxis = BottomGestureAxis.HORIZONTAL
                                            activeBottomAxis = BottomGestureAxis.HORIZONTAL
                                        } else if (totalDy < 0f) {
                                            lockedAxis = BottomGestureAxis.UP
                                            activeBottomAxis = BottomGestureAxis.UP
                                        } else {
                                            // Downward drag on bottom bar doesn't lock system gesture
                                            break
                                        }
                                    }
                                }

                                if (lockedAxis != null) {
                                    change.consume()
                                    scope.launch {
                                        if (lockedAxis == BottomGestureAxis.HORIZONTAL) {
                                            bottomDragX.snapTo(totalDx.coerceIn(-viewportWidthPx, viewportWidthPx))
                                        } else {
                                            bottomDragY.snapTo(totalDy.coerceAtMost(0f))
                                        }
                                    }
                                }
                            }

                            val velocity = velocityTracker.calculateVelocity()
                            val currentAxis = lockedAxis
                            if (currentAxis == BottomGestureAxis.HORIZONTAL) {
                                val dir = if (bottomDragX.value >= 0f) {
                                    GestureSwitchDirection.TO_OLDER_RECENT
                                } else {
                                    GestureSwitchDirection.TO_NEWER_RECENT
                                }
                                val currentApp = if (latestState.isRecentsOpen) null else latestState.activeAppId
                                val target = EdgeGesturePolicy.resolveHorizontalSwitchTarget(
                                    activeAppId = currentApp,
                                    recentApps = latestState.recentApps,
                                    direction = dir
                                )
                                val passedDistance = abs(bottomDragX.value) >= horizontalSwitchThresholdPx
                                val passedFling = (dir == GestureSwitchDirection.TO_OLDER_RECENT && velocity.x >= flingVelocityThreshold) ||
                                    (dir == GestureSwitchDirection.TO_NEWER_RECENT && velocity.x <= -flingVelocityThreshold)

                                scope.launch {
                                    if (target != null && (passedDistance || passedFling)) {
                                        feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                        val finishX = if (dir == GestureSwitchDirection.TO_OLDER_RECENT) viewportWidthPx else -viewportWidthPx
                                        bottomDragX.animateTo(
                                            targetValue = finishX,
                                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                        )
                                        latestOnSwitchApp(target)
                                        bottomDragX.snapTo(0f)
                                    } else {
                                        bottomDragX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                    activeBottomAxis = null
                                }
                            } else if (currentAxis == BottomGestureAxis.UP) {
                                val s = latestState
                                val fgActive = !s.isRecentsOpen && (
                                    s.activeAppId != null ||
                                        s.isAppDrawerOpen ||
                                        s.isShadeExpanded ||
                                        s.activeModal != VirtualModal.NONE
                                    )
                                val outcome = EdgeGesturePolicy.resolveBottomSwipeOutcome(
                                    dragUpPx = (-bottomDragY.value).coerceAtLeast(0f),
                                    velocityY = velocity.y,
                                    heldInRecentsZone = heldInRecentsZone,
                                    hasForegroundLayer = fgActive,
                                    hasRecentApps = s.recentApps.isNotEmpty(),
                                    homeThresholdPx = homeThresholdPx,
                                    recentsThresholdPx = recentsThresholdPx,
                                    flingVelocityThreshold = flingVelocityThreshold
                                )
                                scope.launch {
                                    when (outcome) {
                                        BottomSwipeOutcome.HOME -> {
                                            feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                            bottomDragY.animateTo(
                                                targetValue = -with(density) { 210.dp.toPx() },
                                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                            )
                                            latestOnHome()
                                            bottomDragY.snapTo(0f)
                                        }
                                        BottomSwipeOutcome.RECENTS -> {
                                            feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                            bottomDragY.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                            )
                                            if (!latestState.isRecentsOpen) {
                                                latestOnRecents()
                                            }
                                        }
                                        BottomSwipeOutcome.OPEN_DRAWER -> {
                                            feedback?.trigger(FeedbackCue.GESTURE_COMMIT, hostView)
                                            bottomDragY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                            latestOnOpenDrawer()
                                        }
                                        BottomSwipeOutcome.CANCEL -> {
                                            bottomDragY.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            )
                                        }
                                    }
                                    heldInRecentsZone = false
                                    activeBottomAxis = null
                                }
                            } else {
                                activeBottomAxis = null
                            }
                        }
                    }
                    .testTag("bottom_edge_gesture_zone")
            ) {
                VirtualNavigationBar(
                    navigationMode = state.navigationMode,
                    contentColor = statusContentColor,
                    barBackground = navBgColor,
                    onBackClick = onVirtualBack,
                    onHomeClick = onVirtualHome,
                    onRecentsClick = onVirtualRecents,
                    gesturePillOffsetX = bottomDragX.value,
                    gesturePillOffsetY = bottomDragY.value,
                    isGestureActive = activeBottomAxis != null
                )
            }
        }

        // Brightness Dimming Layer (live response to Quick Settings brightness slider)
        val dimAlpha = (1f - state.screenBrightness).coerceIn(0f, 0.65f) * 0.72f
        if (dimAlpha > 0.01f && state.isScreenAwake) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dimAlpha))
            )
        }

        // Screen Sleep / Always-On Lock Overlay (triggered by physical Power button)
        AnimatedVisibility(
            visible = !state.isScreenAwake,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LockScreenOverlay(
                state = state,
                onWake = onWakeScreen
            )
        }
    }
}

private enum class BottomGestureAxis {
    UP,
    HORIZONTAL
}

@Composable
private fun EdgeBackSwipeStrip(
    side: ActiveEdgeSide,
    onDragStart: (Float) -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragFinish: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .pointerInput(side) {
                val touchSlop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var totalDx = 0f
                    var totalDy = 0f
                    var locked = false
                    val velocityTracker = VelocityTracker()
                    velocityTracker.addPosition(down.uptimeMillis, down.position)
                    val halfHeight = size.height / 2f

                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Main)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.first()
                        if (!change.pressed) break

                        val delta = change.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        velocityTracker.addPosition(change.uptimeMillis, change.position)

                        val inwardDx = if (side == ActiveEdgeSide.LEFT) totalDx else -totalDx
                        val inwardDelta = if (side == ActiveEdgeSide.LEFT) delta.x else -delta.x

                        if (!locked) {
                            if (hypot(totalDx, totalDy) > touchSlop) {
                                if (inwardDx > 0f && abs(totalDx) >= abs(totalDy) * 0.85f) {
                                    locked = true
                                    onDragStart(down.position.y - halfHeight)
                                } else {
                                    break
                                }
                            }
                        }

                        if (locked) {
                            change.consume()
                            onDragDelta(inwardDelta)
                        }
                    }

                    if (locked) {
                        val v = velocityTracker.calculateVelocity()
                        val inwardVelocity = if (side == ActiveEdgeSide.LEFT) v.x else -v.x
                        onDragFinish(inwardVelocity)
                    }
                }
            }
            .testTag("edge_back_strip_${side.name.lowercase()}")
    )
}

@Composable
private fun CameraCutout() {
    Canvas(modifier = Modifier.size(16.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = CameraLensRing, radius = size.minDimension / 2f, center = center)
        drawCircle(color = CameraLensGlass, radius = size.minDimension * 0.34f, center = center)
        drawCircle(
            color = CameraLensGlint.copy(alpha = 0.55f),
            radius = size.minDimension * 0.11f,
            center = Offset(center.x - 1.8.dp.toPx(), center.y - 1.8.dp.toPx())
        )
    }
}

@Composable
private fun PhysicalSideButton(
    visualHeight: Dp,
    label: String,
    accentColor: Color,
    pressedAccentColor: Color = ProEduSky,
    enableHoldRepeat: Boolean = false,
    onClick: () -> Unit,
    testTagName: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val feedback = LocalSimulatorFeedback.current
    val hostView = LocalView.current
    val latestOnClick by rememberUpdatedState(onClick)
    var lastPressHapticAt by remember { mutableLongStateOf(0L) }
    var didHoldRepeat by remember { mutableStateOf(false) }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                didHoldRepeat = false
                lastPressHapticAt = SystemClock.uptimeMillis()
                feedback?.trigger(FeedbackCue.HARDWARE_TAP, hostView)
            }
        }
    }

    LaunchedEffect(isPressed, enableHoldRepeat) {
        if (isPressed && enableHoldRepeat) {
            delay(360L)
            while (true) {
                didHoldRepeat = true
                feedback?.trigger(FeedbackCue.GESTURE_TICK, hostView)
                latestOnClick()
                delay(120L)
            }
        }
    }

    val pressInset by animateDpAsState(
        targetValue = if (isPressed) (-2.5).dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "hardware_button_press_inset"
    )
    val buttonColor by animateColorAsState(
        targetValue = if (isPressed) pressedAccentColor else accentColor,
        animationSpec = tween(durationMillis = 90),
        label = "hardware_button_press_color"
    )

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 20.dp),
                role = Role.Button,
                onClick = {
                    if (didHoldRepeat) {
                        didHoldRepeat = false
                    } else {
                        val now = SystemClock.uptimeMillis()
                        if (now - lastPressHapticAt > 140L) {
                            feedback?.trigger(FeedbackCue.HARDWARE_TAP, hostView)
                        }
                        latestOnClick()
                    }
                }
            )
            .semantics { contentDescription = label }
            .testTag(testTagName),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = pressInset)
                .width(if (isPressed) 6.dp else 5.dp)
                .height(visualHeight)
                .clip(RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp))
                .background(buttonColor)
        )
    }
}

private fun computeFittedDimensions(
    maxW: Dp,
    maxH: Dp,
    aspectRatio: Float
): Pair<Dp, Dp> {
    val maxAspect = maxW.value / maxH.value
    return if (maxAspect > aspectRatio) {
        val height = maxH
        val width = (maxH.value * aspectRatio).dp
        width to height
    } else {
        val width = maxW
        val height = (maxW.value / aspectRatio).dp
        width to height
    }
}
