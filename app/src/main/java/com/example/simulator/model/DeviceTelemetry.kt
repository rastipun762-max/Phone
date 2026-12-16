package com.example.simulator.model

import com.example.simulator.settings.BatterySettings
import com.example.simulator.settings.NetworkDiagnosticsState
import com.example.simulator.settings.SettingsSubScreen
import com.example.simulator.settings.SoundProfile
import com.example.simulator.settings.WallpaperOption

enum class NetworkTransportType {
    WIFI,
    CELLULAR,
    ETHERNET,
    VPN,
    OFFLINE
}

data class NetworkStatus(
    val isConnected: Boolean = false,
    val isValidated: Boolean = false,
    val transportType: NetworkTransportType = NetworkTransportType.OFFLINE,
    val isVpnActive: Boolean = false,
    val label: String = "Offline",
    val signalLevel: Int = 4,
    val downlinkMbps: Int = 0,
    val uplinkMbps: Int = 0
)

data class BatteryStatus(
    val levelPercent: Int = 100,
    val isCharging: Boolean = false,
    val healthLabel: String = "Good",
    val temperatureCelsius: Float = 25.0f,
    val pluggedSource: String = "Battery",
    val voltageMv: Int = 3950,
    val currentMa: Int? = null,
    val chargeTimeRemainingMinutes: Long? = null
)

data class RegionalConfig(
    val countryName: String = "United States",
    val countryCode: String = "US",
    val localeTag: String = "en-US",
    val timeZoneId: String = "America/New_York",
    val dateFormatPattern: String = "MM/dd/yyyy",
    val use24HourFormat: Boolean = false,
    val currencyCode: String = "USD",
    val temperatureUnit: String = "°F",
    val measurementSystem: String = "US Customary"
)

enum class NotificationCategory(val label: String) {
    MESSAGES("Messages"),
    CALENDAR("Calendar"),
    SYSTEM("System"),
    SECURITY("Security"),
    NETWORK("Network"),
    UPDATE("Updates")
}

enum class NotificationArchiveReason(val label: String) {
    DISMISSED("Dismissed"),
    CLEARED("Cleared"),
    REPLIED("Replied"),
    OPENED("Opened"),
    SNOOZED("Snoozed")
}

enum class NotificationShadeTab(val label: String) {
    ACTIVE("Notifications"),
    HISTORY("History")
}

data class StatusNotification(
    val id: String,
    val title: String,
    val body: String,
    val timestampLabel: String,
    val category: NotificationCategory,
    val isUnread: Boolean = true,
    val appName: String = "System",
    val targetAppId: VirtualAppId? = null,
    val isPriority: Boolean = false,
    val supportsQuickReply: Boolean = false,
    val quickReplies: List<String> = emptyList(),
    val repliedText: String? = null,
    val receivedAtMillis: Long = 0L
)

data class NotificationHistoryEntry(
    val id: String,
    val notification: StatusNotification,
    val archivedReason: NotificationArchiveReason,
    val archivedAtLabel: String,
    val archivedAtMillis: Long = 0L
)

enum class DeviceOrientation {
    PORTRAIT,
    LANDSCAPE
}

enum class NavigationMode {
    THREE_BUTTON,
    GESTURE
}

enum class GestureBackSensitivity(
    val label: String,
    val stripWidthDp: Int
) {
    LOW("Narrow", 18),
    MEDIUM("Balanced", 24),
    HIGH("Wide", 32);

    companion object {
        fun fromName(name: String?): GestureBackSensitivity =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

data class GestureNavSettings(
    val backEdgeSensitivity: GestureBackSensitivity = GestureBackSensitivity.MEDIUM,
    val showGesturePill: Boolean = true
)

enum class ThemePreferenceMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System");

    fun resolveDark(systemIsDark: Boolean): Boolean = when (this) {
        DARK -> true
        LIGHT -> false
        SYSTEM -> systemIsDark
    }

    companion object {
        fun fromName(name: String?, fallbackDark: Boolean = true): ThemePreferenceMode =
            entries.firstOrNull { it.name == name } ?: if (fallbackDark) DARK else LIGHT
    }
}

enum class VirtualModal {
    NONE,
    STATUS_INSPECTOR,
    BATTERY_INSPECTOR,
    REGION_PREVIEW,
    FRAME_OPTIONS
}

data class SmartphoneUiState(
    val clockTimeFormatted: String = "--:--",
    val clockSecondsFormatted: String = "00",
    val dateFormatted: String = "--/--/----",
    val dayOfWeekFormatted: String = "---",
    val timezoneAbbr: String = "EST",
    val battery: BatteryStatus = BatteryStatus(),
    val network: NetworkStatus = NetworkStatus(),
    val region: RegionalConfig = RegionalConfig(),
    val notifications: List<StatusNotification> = emptyList(),
    val notificationHistory: List<NotificationHistoryEntry> = emptyList(),
    val isNotificationHistoryEnabled: Boolean = true,
    val activeShadeTab: NotificationShadeTab = NotificationShadeTab.ACTIVE,
    val selectedNotificationFilter: NotificationCategory? = null,
    val isShadeExpanded: Boolean = false,
    val isScreenAwake: Boolean = true,
    val isFramedMode: Boolean = true,
    val orientation: DeviceOrientation = DeviceOrientation.PORTRAIT,
    val navigationMode: NavigationMode = NavigationMode.THREE_BUTTON,
    val gestureSettings: GestureNavSettings = GestureNavSettings(),
    val isDarkDisplay: Boolean = true,
    val themePreferenceMode: ThemePreferenceMode = ThemePreferenceMode.DARK,
    val isOledDarkEnabled: Boolean = false,
    val isDoNotDisturb: Boolean = false,
    val isWifiEnabled: Boolean = true,
    val isBluetoothEnabled: Boolean = true,
    val selectedWifiSsid: String = "ProEdu-5G",
    val connectedBluetoothDeviceIds: Set<String> = setOf("bt_buds"),
    val isFlashlightEnabled: Boolean = false,
    val isAirplaneMode: Boolean = false,
    val developerModeTapCount: Int = 0,
    val isDeveloperModeUnlocked: Boolean = false,
    val screenBrightness: Float = 0.92f,
    val mediaVolume: Int = 70,
    val preMuteMediaVolume: Int = 70,
    val showVolumeHud: Boolean = false,
    val isVolumePanelExpanded: Boolean = false,
    val isRecentsOpen: Boolean = false,
    val isAppDrawerOpen: Boolean = false,
    val drawerSearchQuery: String = "",
    val selectedAppCategory: AppCategory = AppCategory.ALL,
    val activeAppId: VirtualAppId? = null,
    val recentApps: List<VirtualAppId> = emptyList(),
    val activeModal: VirtualModal = VirtualModal.NONE,
    val selectedWallpaper: WallpaperOption = WallpaperOption.AURORA,
    val soundProfile: SoundProfile = SoundProfile(),
    val batterySettings: BatterySettings = BatterySettings(),
    val settingsSubScreen: SettingsSubScreen = SettingsSubScreen.MAIN,
    val networkDiagnostics: NetworkDiagnosticsState = NetworkDiagnosticsState(),
    val installedAppIds: Set<VirtualAppId> = VirtualAppId.entries.toSet(),
    val homeLayout: HomeScreenLayoutState = HomeScreenLayoutState(),
    val lastHardwareEvent: String = "Ready"
) {
    val unreadNotificationCount: Int
        get() = notifications.count { it.isUnread }

    val wifiStatusSummary: String
        get() = when {
            isAirplaneMode -> "Airplane Mode active"
            !isWifiEnabled -> "Off"
            effectiveNetwork.isConnected -> "Connected • $selectedWifiSsid"
            else -> "On • ${effectiveNetwork.label}"
        }

    val bluetoothStatusSummary: String
        get() = when {
            isAirplaneMode -> "Off (Airplane Mode)"
            !isBluetoothEnabled -> "Off"
            connectedBluetoothDeviceIds.isEmpty() -> "On • Ready to pair"
            else -> "On • ${connectedBluetoothDeviceIds.size} connected"
        }

    /**
     * Effective radio status shown in the virtual status bar and Quick Settings,
     * layering user Quick Settings toggles (Airplane Mode / Wi-Fi) over live device telemetry.
     */
    val effectiveNetwork: NetworkStatus
        get() = when {
            isAirplaneMode -> NetworkStatus(
                isConnected = false,
                isValidated = false,
                transportType = NetworkTransportType.OFFLINE,
                isVpnActive = false,
                label = "Airplane Mode",
                signalLevel = 0
            )
            !isWifiEnabled && network.transportType == NetworkTransportType.WIFI -> NetworkStatus(
                isConnected = false,
                isValidated = false,
                transportType = NetworkTransportType.OFFLINE,
                isVpnActive = false,
                label = "Wi-Fi Off",
                signalLevel = 0
            )
            else -> network
        }
}
