package com.example.simulator

import android.app.Application
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.simulator.data.DeviceTelemetryObserver
import com.example.simulator.model.AppCatalog
import com.example.simulator.model.AppCategory
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.HomeLayoutReducer
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.NotificationCategory
import com.example.simulator.model.NotificationCenterReducer
import com.example.simulator.model.NotificationShadeTab
import com.example.simulator.model.RegionalConfig
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.StatusNotification
import com.example.simulator.model.ThemePreferenceMode
import com.example.simulator.model.VirtualAppId
import com.example.simulator.model.VirtualModal
import com.example.simulator.settings.BatterySettings
import com.example.simulator.settings.DiagnosticsRunOutcome
import com.example.simulator.settings.NetworkDiagnosticsClient
import com.example.simulator.settings.NetworkDiagnosticsState
import com.example.simulator.settings.PersistedSettings
import com.example.simulator.settings.RegionPreset
import com.example.simulator.settings.SettingsPreferencesRepository
import com.example.simulator.settings.SettingsSubScreen
import com.example.simulator.settings.SoundProfile
import com.example.simulator.settings.WallpaperOption
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class SmartphoneViewModel(application: Application) : AndroidViewModel(application) {

    private val telemetryObserver = DeviceTelemetryObserver(application)
    private val settingsRepository = SettingsPreferencesRepository(application)
    private val networkDiagnosticsClient = NetworkDiagnosticsClient()
    private var volumeHudHideJob: Job? = null
    private var isVolumeHudInteracting = false
    private var persistJob: Job? = null
    private var diagnosticsJob: Job? = null
    private var hasSyncedInstalledApps = false
    private var demoNotificationCounter = 0

    private val _uiState = MutableStateFlow(
        SmartphoneUiState(
            region = RegionalConfig(),
            notifications = NotificationCenterReducer.initialActiveNotifications(),
            notificationHistory = NotificationCenterReducer.initialNotificationHistory()
        )
    )
    val uiState: StateFlow<SmartphoneUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { settingsRepository.settingsFlow.first() }
                .onSuccess { saved ->
                    _uiState.update { current ->
                        val formatted = formatClockAndDate(Date(), saved.region)
                        current.copy(
                            region = saved.region,
                            selectedWallpaper = saved.selectedWallpaper,
                            isDarkDisplay = saved.isDarkDisplay,
                            themePreferenceMode = saved.themePreferenceMode,
                            isOledDarkEnabled = saved.isOledDarkEnabled,
                            isDoNotDisturb = saved.isDoNotDisturb,
                            isWifiEnabled = saved.isWifiEnabled,
                            isBluetoothEnabled = saved.isBluetoothEnabled,
                            selectedWifiSsid = saved.selectedWifiSsid,
                            screenBrightness = saved.screenBrightness,
                            navigationMode = saved.navigationMode,
                            isFramedMode = saved.isFramedMode,
                            soundProfile = saved.soundProfile,
                            batterySettings = saved.batterySettings,
                            homeLayout = HomeLayoutReducer.sanitizeForInstalledApps(
                                saved.homeLayout,
                                current.installedAppIds
                            ),
                            mediaVolume = saved.soundProfile.mediaVolume,
                            preMuteMediaVolume = saved.soundProfile.mediaVolume.takeIf { it > 0 } ?: 70,
                            clockTimeFormatted = formatted.timeMain,
                            clockSecondsFormatted = formatted.seconds,
                            dateFormatted = formatted.dateStr,
                            dayOfWeekFormatted = formatted.dayOfWeek,
                            timezoneAbbr = formatted.tzAbbr
                        )
                    }
                }
        }

        viewModelScope.launch {
            combine(
                telemetryObserver.observeTicker(1000L),
                telemetryObserver.observeBattery(),
                telemetryObserver.observeNetwork()
            ) { now, battery, network ->
                Triple(now, battery, network)
            }.collect { (now, battery, network) ->
                _uiState.update { current ->
                    val formatted = formatClockAndDate(now, current.region)
                    current.copy(
                        clockTimeFormatted = formatted.timeMain,
                        clockSecondsFormatted = formatted.seconds,
                        dateFormatted = formatted.dateStr,
                        dayOfWeekFormatted = formatted.dayOfWeek,
                        timezoneAbbr = formatted.tzAbbr,
                        battery = battery,
                        network = network
                    )
                }
            }
        }
    }

    private data class FormattedClock(
        val timeMain: String,
        val seconds: String,
        val dateStr: String,
        val dayOfWeek: String,
        val tzAbbr: String
    )

    private fun formatClockAndDate(date: Date, region: RegionalConfig): FormattedClock {
        val locale = Locale.forLanguageTag(region.localeTag)
        val tz = TimeZone.getTimeZone(region.timeZoneId)
        val timePattern = if (region.use24HourFormat) "HH:mm" else "h:mm a"

        val timeFormatter = SimpleDateFormat(timePattern, locale).apply { timeZone = tz }
        val secondsFormatter = SimpleDateFormat("ss", locale).apply { timeZone = tz }
        val dateFormatter = SimpleDateFormat(region.dateFormatPattern, locale).apply { timeZone = tz }
        val dayFormatter = SimpleDateFormat("EEE, MMM d", locale).apply { timeZone = tz }
        val tzAbbr = tz.getDisplayName(tz.inDaylightTime(date), TimeZone.SHORT, locale)

        return FormattedClock(
            timeMain = timeFormatter.format(date),
            seconds = secondsFormatter.format(date),
            dateStr = dateFormatter.format(date),
            dayOfWeek = dayFormatter.format(date),
            tzAbbr = tzAbbr
        )
    }

    private fun persistCurrentSettings(debounceMillis: Long = 150L) {
        persistJob?.cancel()
        persistJob = viewModelScope.launch {
            if (debounceMillis > 0L) delay(debounceMillis)
            val s = _uiState.value
            settingsRepository.saveSettings(
                PersistedSettings(
                    region = s.region,
                    selectedWallpaper = s.selectedWallpaper,
                    isDarkDisplay = s.isDarkDisplay,
                    themePreferenceMode = s.themePreferenceMode,
                    isOledDarkEnabled = s.isOledDarkEnabled,
                    isDoNotDisturb = s.isDoNotDisturb,
                    isWifiEnabled = s.isWifiEnabled,
                    isBluetoothEnabled = s.isBluetoothEnabled,
                    selectedWifiSsid = s.selectedWifiSsid,
                    screenBrightness = s.screenBrightness,
                    navigationMode = s.navigationMode,
                    isFramedMode = s.isFramedMode,
                    soundProfile = s.soundProfile.copy(mediaVolume = s.mediaVolume),
                    batterySettings = s.batterySettings,
                    homeLayout = s.homeLayout
                )
            )
        }
    }

    fun toggleShade() {
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else state.copy(
                isShadeExpanded = !state.isShadeExpanded,
                isRecentsOpen = false,
                activeModal = VirtualModal.NONE
            )
        }
    }

    fun setShadeExpanded(expanded: Boolean) {
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else state.copy(
                isShadeExpanded = expanded,
                isRecentsOpen = false
            )
        }
    }

    fun dismissNotification(id: String) {
        _uiState.update { state ->
            NotificationCenterReducer.dismissNotification(
                state = state,
                notificationId = id,
                archivedAtLabel = state.clockTimeFormatted
            )
        }
    }

    fun clearAllNotifications() {
        _uiState.update { state ->
            NotificationCenterReducer.clearAllNotifications(
                state = state,
                archivedAtLabel = state.clockTimeFormatted
            )
        }
    }

    fun markNotificationRead(id: String) {
        _uiState.update { state ->
            NotificationCenterReducer.markNotificationRead(state, id)
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { state ->
            NotificationCenterReducer.markAllRead(state)
        }
    }

    fun replyToNotification(id: String, replyText: String) {
        _uiState.update { state ->
            NotificationCenterReducer.replyToNotification(
                state = state,
                notificationId = id,
                replyText = replyText,
                archivedAtLabel = state.clockTimeFormatted
            )
        }
    }

    fun openNotificationTarget(id: String) {
        val current = _uiState.value
        val targetNotif = current.notifications.firstOrNull { it.id == id } ?: return
        _uiState.update { state ->
            NotificationCenterReducer.archiveOnOpen(
                state = state,
                notificationId = id,
                archivedAtLabel = state.clockTimeFormatted
            )
        }
        val targetApp = targetNotif.targetAppId
        if (targetApp != null && targetApp in _uiState.value.installedAppIds) {
            launchApp(targetApp)
        } else {
            setShadeExpanded(false)
        }
    }

    fun snoozeNotification(id: String) {
        var snoozedNotif: StatusNotification? = null
        _uiState.update { state ->
            val (nextState, snoozed) = NotificationCenterReducer.snoozeNotification(
                state = state,
                notificationId = id,
                archivedAtLabel = state.clockTimeFormatted
            )
            snoozedNotif = snoozed
            nextState
        }
        val toRestore = snoozedNotif ?: return
        viewModelScope.launch {
            delay(15_000L)
            _uiState.update { state ->
                NotificationCenterReducer.pushNotification(
                    state = state,
                    notification = toRestore.copy(
                        id = "${toRestore.id}_snoozed_${System.currentTimeMillis()}",
                        timestampLabel = "Snoozed • Now",
                        isUnread = true,
                        receivedAtMillis = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun selectShadeTab(tab: NotificationShadeTab) {
        _uiState.update { it.copy(activeShadeTab = tab) }
    }

    fun selectNotificationFilter(category: NotificationCategory?) {
        _uiState.update { it.copy(selectedNotificationFilter = category) }
    }

    fun toggleNotificationHistoryEnabled() {
        _uiState.update { state ->
            val next = !state.isNotificationHistoryEnabled
            state.copy(
                isNotificationHistoryEnabled = next,
                lastHardwareEvent = if (next) "Notification History On" else "Notification History Paused"
            )
        }
    }

    fun restoreNotificationFromHistory(historyId: String) {
        _uiState.update { state ->
            NotificationCenterReducer.restoreFromHistory(
                state = state,
                historyId = historyId,
                restoredTimeLabel = state.clockTimeFormatted
            )
        }
    }

    fun deleteHistoryEntry(historyId: String) {
        _uiState.update { state ->
            NotificationCenterReducer.deleteHistoryEntry(state, historyId)
        }
    }

    fun clearNotificationHistory() {
        _uiState.update { state ->
            NotificationCenterReducer.clearHistory(state)
        }
    }

    fun sendIncomingDemoNotification() {
        val index = demoNotificationCounter++
        val nowLabel = _uiState.value.clockTimeFormatted.ifBlank { "Now" }
        val nowMillis = System.currentTimeMillis()
        val sample = when (index % 5) {
            0 -> StatusNotification(
                id = "demo_msg_$nowMillis",
                title = "Maya Chen",
                body = "Just shared the new home screen icon pack screenshots — let me know what you think!",
                timestampLabel = nowLabel,
                category = NotificationCategory.MESSAGES,
                isUnread = true,
                appName = "Messages",
                targetAppId = VirtualAppId.MESSAGES,
                isPriority = true,
                supportsQuickReply = true,
                quickReplies = listOf("Looks awesome!", "Checking now", "Love the icons"),
                receivedAtMillis = nowMillis
            )
            1 -> StatusNotification(
                id = "demo_gmail_$nowMillis",
                title = "Design Sprint Notes",
                body = "New comment in Gmail: Updated the status bar Wi-Fi arcs and notification history timeline.",
                timestampLabel = nowLabel,
                category = NotificationCategory.MESSAGES,
                isUnread = true,
                appName = "Gmail",
                targetAppId = VirtualAppId.GMAIL,
                supportsQuickReply = true,
                quickReplies = listOf("Got it, thanks!", "Will review shortly"),
                receivedAtMillis = nowMillis
            )
            2 -> StatusNotification(
                id = "demo_cal_$nowMillis",
                title = "Reminder: Focus Sprint",
                body = "Your 25-minute deep work block starts in 5 minutes.",
                timestampLabel = nowLabel,
                category = NotificationCategory.CALENDAR,
                isUnread = true,
                appName = "Calendar",
                targetAppId = VirtualAppId.CALENDAR,
                receivedAtMillis = nowMillis
            )
            3 -> StatusNotification(
                id = "demo_update_$nowMillis",
                title = "Roblox Experience Update",
                body = "New Obby Runner checkpoint world is ready to play in Roblox.",
                timestampLabel = nowLabel,
                category = NotificationCategory.UPDATE,
                isUnread = true,
                appName = "Play Store",
                targetAppId = VirtualAppId.ROBLOX,
                receivedAtMillis = nowMillis
            )
            else -> StatusNotification(
                id = "demo_security_$nowMillis",
                title = "Privacy Dashboard Summary",
                body = "Camera and network sensors checked — all permissions operating normally.",
                timestampLabel = nowLabel,
                category = NotificationCategory.SECURITY,
                isUnread = true,
                appName = "Security",
                targetAppId = VirtualAppId.SETTINGS,
                receivedAtMillis = nowMillis
            )
        }
        _uiState.update { state ->
            NotificationCenterReducer.pushNotification(state, sample).copy(
                activeShadeTab = NotificationShadeTab.ACTIVE
            )
        }
    }

    fun postPlayStoreUpdateNotification(title: String, body: String) {
        val nowMillis = System.currentTimeMillis()
        val nowLabel = _uiState.value.clockTimeFormatted.ifBlank { "Now" }
        val notif = StatusNotification(
            id = "play_store_update_$nowMillis",
            title = title,
            body = body,
            timestampLabel = nowLabel,
            category = NotificationCategory.UPDATE,
            isUnread = true,
            appName = "Play Store",
            targetAppId = VirtualAppId.PLAY_STORE,
            receivedAtMillis = nowMillis
        )
        _uiState.update { state ->
            NotificationCenterReducer.pushNotification(state, notif)
        }
    }

    fun toggleFrameMode() {
        _uiState.update { state ->
            state.copy(
                isFramedMode = !state.isFramedMode,
                lastHardwareEvent = if (!state.isFramedMode) "Device Frame Enabled" else "Full Screen Enabled"
            )
        }
        persistCurrentSettings()
    }

    fun toggleOrientation() {
        _uiState.update { state ->
            val next = if (state.orientation == DeviceOrientation.PORTRAIT) {
                DeviceOrientation.LANDSCAPE
            } else {
                DeviceOrientation.PORTRAIT
            }
            state.copy(
                orientation = next,
                lastHardwareEvent = "Rotated to ${next.name.lowercase().replaceFirstChar { it.uppercase() }}"
            )
        }
    }

    fun toggleDisplayTheme() {
        _uiState.update { state ->
            val nextDark = !state.isDarkDisplay
            state.copy(
                isDarkDisplay = nextDark,
                themePreferenceMode = if (nextDark) ThemePreferenceMode.DARK else ThemePreferenceMode.LIGHT,
                lastHardwareEvent = if (nextDark) "Dark Mode On" else "Light Mode On"
            )
        }
        persistCurrentSettings()
    }

    fun setThemePreferenceMode(mode: ThemePreferenceMode, systemIsDark: Boolean) {
        _uiState.update { state ->
            val resolvedDark = mode.resolveDark(systemIsDark)
            state.copy(
                themePreferenceMode = mode,
                isDarkDisplay = resolvedDark,
                lastHardwareEvent = when (mode) {
                    ThemePreferenceMode.DARK -> "Dark Mode On"
                    ThemePreferenceMode.LIGHT -> "Light Mode On"
                    ThemePreferenceMode.SYSTEM -> if (resolvedDark) "Theme: System (Dark)" else "Theme: System (Light)"
                }
            )
        }
        persistCurrentSettings()
    }

    fun syncSystemDarkTheme(systemIsDark: Boolean) {
        _uiState.update { state ->
            if (state.themePreferenceMode == ThemePreferenceMode.SYSTEM && state.isDarkDisplay != systemIsDark) {
                state.copy(isDarkDisplay = systemIsDark)
            } else {
                state
            }
        }
    }

    fun toggleOledDarkMode() {
        _uiState.update { state ->
            val nextOled = !state.isOledDarkEnabled
            state.copy(
                isOledDarkEnabled = nextOled,
                lastHardwareEvent = if (nextOled) "Pure Black OLED On" else "Standard Dark On"
            )
        }
        persistCurrentSettings()
    }

    fun toggleTimeFormat() {
        _uiState.update { state ->
            val updatedRegion = state.region.copy(use24HourFormat = !state.region.use24HourFormat)
            val formatted = formatClockAndDate(Date(), updatedRegion)
            state.copy(
                region = updatedRegion,
                clockTimeFormatted = formatted.timeMain,
                lastHardwareEvent = if (updatedRegion.use24HourFormat) "24-hour clock" else "12-hour clock"
            )
        }
        persistCurrentSettings()
    }

    fun toggleDoNotDisturb() {
        _uiState.update { state ->
            state.copy(
                isDoNotDisturb = !state.isDoNotDisturb,
                lastHardwareEvent = if (!state.isDoNotDisturb) "Do Not Disturb On" else "Do Not Disturb Off"
            )
        }
        persistCurrentSettings()
    }

    fun toggleWifi() {
        _uiState.update { state ->
            val nextWifi = !state.isWifiEnabled
            state.copy(
                isWifiEnabled = nextWifi,
                isAirplaneMode = if (nextWifi) false else state.isAirplaneMode,
                lastHardwareEvent = if (nextWifi) "Wi-Fi Enabled" else "Wi-Fi Disabled"
            )
        }
        persistCurrentSettings()
    }

    fun selectWifiSsid(ssid: String) {
        _uiState.update { state ->
            state.copy(
                isWifiEnabled = true,
                isAirplaneMode = false,
                selectedWifiSsid = ssid,
                lastHardwareEvent = "Wi-Fi: $ssid"
            )
        }
        persistCurrentSettings()
    }

    fun toggleBluetooth() {
        _uiState.update { state ->
            val nextBt = !state.isBluetoothEnabled
            state.copy(
                isBluetoothEnabled = nextBt,
                lastHardwareEvent = if (nextBt) "Bluetooth On" else "Bluetooth Off"
            )
        }
        persistCurrentSettings()
    }

    fun toggleBluetoothDevice(deviceId: String, deviceName: String) {
        _uiState.update { state ->
            val currentlyConnected = deviceId in state.connectedBluetoothDeviceIds
            val nextDevices = if (currentlyConnected) {
                state.connectedBluetoothDeviceIds - deviceId
            } else {
                state.connectedBluetoothDeviceIds + deviceId
            }
            state.copy(
                isBluetoothEnabled = true,
                isAirplaneMode = false,
                connectedBluetoothDeviceIds = nextDevices,
                lastHardwareEvent = if (currentlyConnected) {
                    "Disconnected $deviceName"
                } else {
                    "Connected to $deviceName"
                }
            )
        }
        persistCurrentSettings()
    }

    fun tapBuildNumber() {
        _uiState.update { state ->
            if (state.isDeveloperModeUnlocked) {
                state.copy(lastHardwareEvent = "Developer options active")
            } else {
                val nextCount = state.developerModeTapCount + 1
                val unlocked = nextCount >= 5
                state.copy(
                    developerModeTapCount = nextCount,
                    isDeveloperModeUnlocked = unlocked,
                    lastHardwareEvent = if (unlocked) {
                        "Developer options unlocked!"
                    } else {
                        "${5 - nextCount} steps away from Developer mode"
                    }
                )
            }
        }
    }

    fun toggleAirplaneMode() {
        _uiState.update { state ->
            val nextAirplane = !state.isAirplaneMode
            state.copy(
                isAirplaneMode = nextAirplane,
                isWifiEnabled = if (nextAirplane) false else true,
                lastHardwareEvent = if (nextAirplane) "Airplane Mode On" else "Airplane Mode Off"
            )
        }
        persistCurrentSettings()
    }

    fun toggleFlashlight() {
        val nextEnabled = !_uiState.value.isFlashlightEnabled
        runCatching {
            val cameraManager = getApplication<Application>()
                .getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val torchCameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
            if (torchCameraId != null) {
                cameraManager.setTorchMode(torchCameraId, nextEnabled)
            }
        }
        _uiState.update { state ->
            state.copy(
                isFlashlightEnabled = nextEnabled,
                lastHardwareEvent = if (nextEnabled) "Flashlight On" else "Flashlight Off"
            )
        }
    }

    fun openSettingsFromShade() {
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else {
                val updatedRecents = listOf(VirtualAppId.SETTINGS) +
                    state.recentApps.filterNot { it == VirtualAppId.SETTINGS }
                state.copy(
                    activeAppId = VirtualAppId.SETTINGS,
                    settingsSubScreen = SettingsSubScreen.MAIN,
                    recentApps = updatedRecents.take(8),
                    isShadeExpanded = false,
                    isAppDrawerOpen = false,
                    isRecentsOpen = false,
                    activeModal = VirtualModal.NONE,
                    lastHardwareEvent = "Opened Settings"
                )
            }
        }
    }

    fun toggleNavigationMode() {
        _uiState.update { state ->
            val next = if (state.navigationMode == NavigationMode.THREE_BUTTON) {
                NavigationMode.GESTURE
            } else {
                NavigationMode.THREE_BUTTON
            }
            state.copy(
                navigationMode = next,
                lastHardwareEvent = if (next == NavigationMode.THREE_BUTTON) "3-Button Nav" else "Gesture Nav"
            )
        }
        persistCurrentSettings()
    }

    fun updateBrightness(value: Float) {
        _uiState.update { it.copy(screenBrightness = value.coerceIn(0.35f, 1.0f)) }
        persistCurrentSettings(debounceMillis = 250L)
    }

    fun pressPowerButton() {
        volumeHudHideJob?.cancel()
        isVolumeHudInteracting = false
        _uiState.update { state ->
            val nextAwake = !state.isScreenAwake
            state.copy(
                isScreenAwake = nextAwake,
                isShadeExpanded = false,
                isRecentsOpen = false,
                isAppDrawerOpen = false,
                activeModal = VirtualModal.NONE,
                showVolumeHud = false,
                isVolumePanelExpanded = false,
                lastHardwareEvent = if (nextAwake) "Display Awake" else "Display Sleeping"
            )
        }
    }

    fun wakeScreen() {
        _uiState.update { state ->
            state.copy(
                isScreenAwake = true,
                lastHardwareEvent = "Unlocked"
            )
        }
    }

    fun adjustVolume(delta: Int) {
        _uiState.update { state ->
            if (!state.isScreenAwake) return@update state
            val nextVolume = (state.mediaVolume + delta).coerceIn(0, 100)
            val nextPreMute = when {
                nextVolume > 0 -> nextVolume
                state.mediaVolume > 0 -> state.mediaVolume
                else -> state.preMuteMediaVolume
            }
            state.copy(
                mediaVolume = nextVolume,
                preMuteMediaVolume = nextPreMute,
                soundProfile = state.soundProfile.copy(mediaVolume = nextVolume),
                showVolumeHud = true,
                lastHardwareEvent = "Volume $nextVolume%"
            )
        }
        persistCurrentSettings(debounceMillis = 300L)
        scheduleVolumeHudAutoHide()
    }

    fun setMediaVolume(volume: Int) {
        val clamped = volume.coerceIn(0, 100)
        _uiState.update { state ->
            if (!state.isScreenAwake) return@update state
            val nextPreMute = when {
                clamped > 0 -> clamped
                state.mediaVolume > 0 -> state.mediaVolume
                else -> state.preMuteMediaVolume
            }
            state.copy(
                mediaVolume = clamped,
                preMuteMediaVolume = nextPreMute,
                soundProfile = state.soundProfile.copy(mediaVolume = clamped),
                showVolumeHud = true,
                lastHardwareEvent = if (clamped == 0) "Media Muted" else "Media Volume $clamped%"
            )
        }
        persistCurrentSettings(debounceMillis = 250L)
        scheduleVolumeHudAutoHide()
    }

    fun setRingVolume(volume: Int) {
        val clamped = volume.coerceIn(0, 100)
        _uiState.update { state ->
            if (!state.isScreenAwake) return@update state
            state.copy(
                soundProfile = state.soundProfile.copy(ringVolume = clamped),
                showVolumeHud = true,
                lastHardwareEvent = "Ring Volume $clamped%"
            )
        }
        persistCurrentSettings(debounceMillis = 250L)
        scheduleVolumeHudAutoHide()
    }

    fun setNotificationVolume(volume: Int) {
        val clamped = volume.coerceIn(0, 100)
        _uiState.update { state ->
            if (!state.isScreenAwake) return@update state
            state.copy(
                soundProfile = state.soundProfile.copy(notificationVolume = clamped),
                showVolumeHud = true,
                lastHardwareEvent = "Notifications $clamped%"
            )
        }
        persistCurrentSettings(debounceMillis = 250L)
        scheduleVolumeHudAutoHide()
    }

    fun toggleMuteMedia() {
        _uiState.update { state ->
            if (!state.isScreenAwake) return@update state
            val (nextVol, nextPreMute) = com.example.simulator.ui.VolumeControlLogic.computeMuteToggleResult(
                currentVolume = state.mediaVolume,
                preMuteVolume = state.preMuteMediaVolume
            )
            state.copy(
                mediaVolume = nextVol,
                preMuteMediaVolume = nextPreMute,
                soundProfile = state.soundProfile.copy(mediaVolume = nextVol),
                showVolumeHud = true,
                lastHardwareEvent = if (nextVol == 0) "Media Muted" else "Volume $nextVol%"
            )
        }
        persistCurrentSettings(debounceMillis = 250L)
        scheduleVolumeHudAutoHide()
    }

    fun toggleVolumePanelExpanded() {
        _uiState.update { state ->
            if (!state.isScreenAwake) return@update state
            val nextExpanded = !state.isVolumePanelExpanded
            state.copy(
                showVolumeHud = true,
                isVolumePanelExpanded = nextExpanded,
                lastHardwareEvent = if (nextExpanded) "Volume Controls Expanded" else "Volume Controls Compact"
            )
        }
        scheduleVolumeHudAutoHide()
    }

    fun setVolumeHudInteracting(interacting: Boolean) {
        isVolumeHudInteracting = interacting
        if (interacting) {
            volumeHudHideJob?.cancel()
        } else {
            scheduleVolumeHudAutoHide()
        }
    }

    fun dismissVolumeHud() {
        isVolumeHudInteracting = false
        volumeHudHideJob?.cancel()
        _uiState.update { it.copy(showVolumeHud = false, isVolumePanelExpanded = false) }
    }

    fun openSoundSettingsPage() {
        dismissVolumeHud()
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else {
                val updatedRecents = listOf(VirtualAppId.SETTINGS) +
                    state.recentApps.filterNot { it == VirtualAppId.SETTINGS }
                state.copy(
                    activeAppId = VirtualAppId.SETTINGS,
                    settingsSubScreen = SettingsSubScreen.SOUND,
                    recentApps = updatedRecents.take(8),
                    isAppDrawerOpen = false,
                    isShadeExpanded = false,
                    isRecentsOpen = false,
                    activeModal = VirtualModal.NONE,
                    lastHardwareEvent = "Sound Settings"
                )
            }
        }
    }

    private fun scheduleVolumeHudAutoHide() {
        volumeHudHideJob?.cancel()
        if (isVolumeHudInteracting) return
        val timeoutMs = if (_uiState.value.isVolumePanelExpanded) 5200L else 3200L
        volumeHudHideJob = viewModelScope.launch {
            delay(timeoutMs)
            if (!isVolumeHudInteracting) {
                _uiState.update { it.copy(showVolumeHud = false, isVolumePanelExpanded = false) }
            }
        }
    }

    // --- Comprehensive Settings Actions ---

    fun openSettingsSubScreen(subScreen: SettingsSubScreen) {
        _uiState.update { it.copy(settingsSubScreen = subScreen) }
    }

    fun handleSettingsBack(): Boolean {
        val current = _uiState.value
        if (current.activeAppId != VirtualAppId.SETTINGS) return false
        return if (current.settingsSubScreen != SettingsSubScreen.MAIN) {
            _uiState.update { it.copy(settingsSubScreen = SettingsSubScreen.MAIN) }
            true
        } else {
            false
        }
    }

    fun applyRegionPreset(preset: RegionPreset) {
        updateRegionConfig(preset.region, "Region: ${preset.region.countryName}")
    }

    fun updateRegionConfig(newRegion: RegionalConfig, eventLabel: String = "Region Updated") {
        _uiState.update { state ->
            val formatted = formatClockAndDate(Date(), newRegion)
            state.copy(
                region = newRegion,
                clockTimeFormatted = formatted.timeMain,
                clockSecondsFormatted = formatted.seconds,
                dateFormatted = formatted.dateStr,
                dayOfWeekFormatted = formatted.dayOfWeek,
                timezoneAbbr = formatted.tzAbbr,
                lastHardwareEvent = eventLabel
            )
        }
        persistCurrentSettings()
    }

    fun selectWallpaper(wallpaper: WallpaperOption) {
        _uiState.update { state ->
            state.copy(
                selectedWallpaper = wallpaper,
                lastHardwareEvent = "Wallpaper: ${wallpaper.label}"
            )
        }
        persistCurrentSettings()
    }

    fun updateSoundProfile(transform: (SoundProfile) -> SoundProfile) {
        _uiState.update { state ->
            val updated = transform(state.soundProfile.copy(mediaVolume = state.mediaVolume))
            state.copy(
                soundProfile = updated,
                mediaVolume = updated.mediaVolume.coerceIn(0, 100),
                lastHardwareEvent = "Sound Updated"
            )
        }
        persistCurrentSettings(debounceMillis = 250L)
    }

    fun updateBatterySettings(transform: (BatterySettings) -> BatterySettings) {
        _uiState.update { state ->
            val updated = transform(state.batterySettings)
            state.copy(
                batterySettings = updated,
                lastHardwareEvent = if (updated.isPowerSaverEnabled != state.batterySettings.isPowerSaverEnabled) {
                    if (updated.isPowerSaverEnabled) "Battery Saver On" else "Battery Saver Off"
                } else {
                    "Battery Display: ${updated.percentagePosition.label}"
                }
            )
        }
        persistCurrentSettings()
    }

    fun toggleBatterySaver() {
        updateBatterySettings { it.copy(isPowerSaverEnabled = !it.isPowerSaverEnabled) }
    }

    fun updateHomeLayout(
        eventLabel: String = "Home Layout Updated",
        transform: (HomeScreenLayoutState) -> HomeScreenLayoutState
    ) {
        _uiState.update { state ->
            val updated = HomeLayoutReducer.sanitizeForInstalledApps(
                transform(state.homeLayout),
                state.installedAppIds
            )
            state.copy(
                homeLayout = updated,
                lastHardwareEvent = eventLabel
            )
        }
        persistCurrentSettings(debounceMillis = 120L)
    }

    fun resetHomeLayout() {
        _uiState.update { state ->
            state.copy(
                homeLayout = HomeLayoutReducer.sanitizeForInstalledApps(
                    HomeScreenLayoutState(),
                    state.installedAppIds
                ),
                lastHardwareEvent = "Home Layout Reset"
            )
        }
        persistCurrentSettings(debounceMillis = 120L)
    }

    fun openBatterySettingsPage() {
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else {
                val updatedRecents = listOf(VirtualAppId.SETTINGS) +
                    state.recentApps.filterNot { it == VirtualAppId.SETTINGS }
                state.copy(
                    activeAppId = VirtualAppId.SETTINGS,
                    settingsSubScreen = SettingsSubScreen.BATTERY,
                    recentApps = updatedRecents.take(8),
                    isAppDrawerOpen = false,
                    isShadeExpanded = false,
                    isRecentsOpen = false,
                    activeModal = VirtualModal.NONE,
                    lastHardwareEvent = "Battery Settings"
                )
            }
        }
    }

    fun runNetworkDiagnostics() {
        if (_uiState.value.networkDiagnostics.isRunning) return
        diagnosticsJob?.cancel()
        diagnosticsJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    networkDiagnostics = state.networkDiagnostics.copy(
                        isRunning = true,
                        errorMessage = null
                    ),
                    lastHardwareEvent = "Running Network Test"
                )
            }
            when (val outcome = networkDiagnosticsClient.runDiagnostics(_uiState.value.region.localeTag)) {
                is DiagnosticsRunOutcome.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            networkDiagnostics = NetworkDiagnosticsState(
                                isRunning = false,
                                result = outcome.info,
                                dnsOk = outcome.info.dnsOk,
                                dnsLatencyMs = outcome.info.dnsLatencyMs,
                                httpsOk = outcome.info.httpsOk,
                                httpsLatencyMs = outcome.info.httpsLatencyMs,
                                errorMessage = null
                            ),
                            lastHardwareEvent = "Public IP: ${outcome.info.countryCode}"
                        )
                    }
                }
                is DiagnosticsRunOutcome.Failure -> {
                    _uiState.update { state ->
                        state.copy(
                            networkDiagnostics = NetworkDiagnosticsState(
                                isRunning = false,
                                result = state.networkDiagnostics.result,
                                dnsOk = outcome.dnsOk,
                                dnsLatencyMs = outcome.dnsLatencyMs,
                                httpsOk = outcome.httpsOk,
                                httpsLatencyMs = outcome.httpsLatencyMs,
                                errorMessage = outcome.message
                            ),
                            lastHardwareEvent = "Network Test Failed"
                        )
                    }
                }
            }
        }
    }

    fun resetAllSettingsToDefaults() {
        val defaults = PersistedSettings()
        _uiState.update { state ->
            val formatted = formatClockAndDate(Date(), defaults.region)
            state.copy(
                region = defaults.region,
                selectedWallpaper = defaults.selectedWallpaper,
                isDarkDisplay = defaults.isDarkDisplay,
                themePreferenceMode = defaults.themePreferenceMode,
                isOledDarkEnabled = defaults.isOledDarkEnabled,
                isDoNotDisturb = defaults.isDoNotDisturb,
                isWifiEnabled = defaults.isWifiEnabled,
                isBluetoothEnabled = defaults.isBluetoothEnabled,
                selectedWifiSsid = defaults.selectedWifiSsid,
                isAirplaneMode = false,
                screenBrightness = defaults.screenBrightness,
                navigationMode = defaults.navigationMode,
                isFramedMode = defaults.isFramedMode,
                soundProfile = defaults.soundProfile,
                batterySettings = defaults.batterySettings,
                homeLayout = HomeLayoutReducer.sanitizeForInstalledApps(
                    defaults.homeLayout,
                    state.installedAppIds
                ),
                mediaVolume = defaults.soundProfile.mediaVolume,
                preMuteMediaVolume = defaults.soundProfile.mediaVolume,
                showVolumeHud = false,
                isVolumePanelExpanded = false,
                clockTimeFormatted = formatted.timeMain,
                clockSecondsFormatted = formatted.seconds,
                dateFormatted = formatted.dateStr,
                dayOfWeekFormatted = formatted.dayOfWeek,
                timezoneAbbr = formatted.tzAbbr,
                lastHardwareEvent = "Reset to US Defaults"
            )
        }
        viewModelScope.launch {
            settingsRepository.resetToDefaults()
        }
    }

    fun openModal(modal: VirtualModal) {
        _uiState.update { state ->
            state.copy(
                activeModal = modal,
                isShadeExpanded = false,
                isRecentsOpen = false
            )
        }
    }

    fun closeModal() {
        _uiState.update { it.copy(activeModal = VirtualModal.NONE) }
    }

    fun openAppDrawer() {
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else state.copy(
                isAppDrawerOpen = true,
                isShadeExpanded = false,
                isRecentsOpen = false,
                activeModal = VirtualModal.NONE,
                lastHardwareEvent = "App Drawer"
            )
        }
    }

    fun closeAppDrawer() {
        _uiState.update { state ->
            state.copy(
                isAppDrawerOpen = false,
                drawerSearchQuery = ""
            )
        }
    }

    fun updateDrawerSearchQuery(query: String) {
        _uiState.update { it.copy(drawerSearchQuery = query) }
    }

    fun selectAppCategory(category: AppCategory) {
        _uiState.update { it.copy(selectedAppCategory = category) }
    }

    fun launchApp(appId: VirtualAppId) {
        val descriptor = AppCatalog.byId(appId)
        _uiState.update { state ->
            if (!state.isScreenAwake || appId !in state.installedAppIds) state
            else {
                val updatedRecents = listOf(appId) + state.recentApps.filterNot { it == appId }
                state.copy(
                    activeAppId = appId,
                    recentApps = updatedRecents.take(8),
                    isAppDrawerOpen = false,
                    isShadeExpanded = false,
                    isRecentsOpen = false,
                    activeModal = VirtualModal.NONE,
                    drawerSearchQuery = "",
                    settingsSubScreen = if (appId == VirtualAppId.SETTINGS) SettingsSubScreen.MAIN else state.settingsSubScreen,
                    lastHardwareEvent = "Launched ${descriptor.name}"
                )
            }
        }
    }

    fun closeActiveApp() {
        _uiState.update { state ->
            state.copy(
                activeAppId = null,
                settingsSubScreen = SettingsSubScreen.MAIN,
                lastHardwareEvent = "Home"
            )
        }
    }

    fun switchToRecentApp(appId: VirtualAppId) {
        val descriptor = AppCatalog.byId(appId)
        _uiState.update { state ->
            if (!state.isScreenAwake || appId !in state.installedAppIds) state
            else {
                val updatedRecents = if (appId in state.recentApps) {
                    state.recentApps
                } else {
                    (listOf(appId) + state.recentApps).take(8)
                }
                state.copy(
                    activeAppId = appId,
                    recentApps = updatedRecents,
                    isAppDrawerOpen = false,
                    isShadeExpanded = false,
                    isRecentsOpen = false,
                    activeModal = VirtualModal.NONE,
                    drawerSearchQuery = "",
                    settingsSubScreen = if (appId == VirtualAppId.SETTINGS) SettingsSubScreen.MAIN else state.settingsSubScreen,
                    lastHardwareEvent = "Switched to ${descriptor.name}"
                )
            }
        }
    }

    fun removeRecentApp(appId: VirtualAppId) {
        _uiState.update { state ->
            state.copy(
                recentApps = state.recentApps.filterNot { it == appId },
                activeAppId = if (state.activeAppId == appId) null else state.activeAppId
            )
        }
    }

    fun clearAllRecentApps() {
        _uiState.update { state ->
            state.copy(
                recentApps = emptyList(),
                activeAppId = null,
                isRecentsOpen = false,
                lastHardwareEvent = "Cleared Recent Apps"
            )
        }
    }

    fun syncInstalledApps(installedIds: Set<VirtualAppId>) {
        val wasInitialized = hasSyncedInstalledApps
        hasSyncedInstalledApps = true
        _uiState.update { state ->
            val removed = state.installedAppIds - installedIds
            val added = installedIds - state.installedAppIds
            val nextEvent = if (wasInitialized) {
                when {
                    removed.isNotEmpty() -> "Deleted ${AppCatalog.byId(removed.first()).name}"
                    added.isNotEmpty() -> "Installed ${AppCatalog.byId(added.first()).name}"
                    else -> state.lastHardwareEvent
                }
            } else {
                state.lastHardwareEvent
            }
            state.copy(
                installedAppIds = installedIds,
                homeLayout = HomeLayoutReducer.sanitizeForInstalledApps(state.homeLayout, installedIds),
                recentApps = state.recentApps.filter { it in installedIds },
                activeAppId = if (state.activeAppId != null && state.activeAppId !in installedIds) null else state.activeAppId,
                lastHardwareEvent = nextEvent
            )
        }
    }

    fun onVirtualBackPressed(): Boolean {
        val state = _uiState.value
        return when {
            state.showVolumeHud -> {
                dismissVolumeHud()
                true
            }
            state.activeModal != VirtualModal.NONE -> {
                _uiState.update { it.copy(activeModal = VirtualModal.NONE) }
                true
            }
            state.isShadeExpanded -> {
                _uiState.update { it.copy(isShadeExpanded = false) }
                true
            }
            state.isRecentsOpen -> {
                _uiState.update { it.copy(isRecentsOpen = false) }
                true
            }
            state.isAppDrawerOpen -> {
                closeAppDrawer()
                true
            }
            state.activeAppId == VirtualAppId.SETTINGS && state.settingsSubScreen != SettingsSubScreen.MAIN -> {
                _uiState.update { it.copy(settingsSubScreen = SettingsSubScreen.MAIN) }
                true
            }
            state.activeAppId != null -> {
                closeActiveApp()
                true
            }
            else -> false
        }
    }

    fun onVirtualHomePressed() {
        volumeHudHideJob?.cancel()
        isVolumeHudInteracting = false
        _uiState.update { state ->
            state.copy(
                isShadeExpanded = false,
                isRecentsOpen = false,
                isAppDrawerOpen = false,
                activeAppId = null,
                activeModal = VirtualModal.NONE,
                showVolumeHud = false,
                isVolumePanelExpanded = false,
                drawerSearchQuery = "",
                lastHardwareEvent = "Home"
            )
        }
    }

    fun onVirtualRecentsPressed() {
        _uiState.update { state ->
            if (!state.isScreenAwake) state
            else state.copy(
                isRecentsOpen = !state.isRecentsOpen,
                isShadeExpanded = false,
                isAppDrawerOpen = false,
                activeModal = VirtualModal.NONE
            )
        }
    }
}
