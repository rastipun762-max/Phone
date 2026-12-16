package com.example.simulator.settings

import androidx.annotation.DrawableRes
import com.example.R
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.RegionalConfig
import com.example.simulator.model.ThemePreferenceMode

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ObsidianWallpaperBottom
import com.example.ui.theme.ObsidianWallpaperMid
import com.example.ui.theme.ObsidianWallpaperTop

enum class WallpaperOption(
    val id: String,
    val label: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int?,
    val gradientColors: List<Color> = emptyList()
) {
    AURORA(
        id = "aurora",
        label = "Aurora",
        subtitle = "Deep sapphire wave",
        drawableRes = R.drawable.img_wallpaper_aurora_1796819873923
    ),
    HORIZON(
        id = "horizon",
        label = "Horizon",
        subtitle = "Twilight cobalt dusk",
        drawableRes = R.drawable.img_wallpaper_horizon_1796822273446
    ),
    EMERALD(
        id = "emerald",
        label = "Emerald",
        subtitle = "Botanical teal glass",
        drawableRes = R.drawable.img_wallpaper_emerald_1796822275975
    ),
    OBSIDIAN(
        id = "obsidian",
        label = "Obsidian",
        subtitle = "Minimalist OLED dark",
        drawableRes = null,
        gradientColors = listOf(ObsidianWallpaperTop, ObsidianWallpaperMid, ObsidianWallpaperBottom)
    ),
    SUNSET_SOLAR(
        id = "sunset_solar",
        label = "Solar Dusk",
        subtitle = "Warm coral amber glow",
        drawableRes = null,
        gradientColors = listOf(Color(0xFFE11D48), Color(0xFFF97316), Color(0xFF1E1B4B))
    ),
    CYBER_VIOLET(
        id = "cyber_violet",
        label = "Cyber Violet",
        subtitle = "Neon indigo & prism",
        drawableRes = null,
        gradientColors = listOf(Color(0xFF0F172A), Color(0xFF5B21B6), Color(0xFFEC4899))
    ),
    SAKURA_MIST(
        id = "sakura_mist",
        label = "Sakura Mist",
        subtitle = "Soft quartz & sky silk",
        drawableRes = null,
        gradientColors = listOf(Color(0xFFF472B6), Color(0xFFA78BFA), Color(0xFF38BDF8))
    ),
    FOREST_SLATE(
        id = "forest_slate",
        label = "Pine Slate",
        subtitle = "Deep alpine teal mist",
        drawableRes = null,
        gradientColors = listOf(Color(0xFF064E3B), Color(0xFF0D9488), Color(0xFF0F172A))
    );

    companion object {
        fun fromId(id: String?): WallpaperOption =
            entries.firstOrNull { it.id == id } ?: AURORA
    }
}

data class SoundProfile(
    val mediaVolume: Int = 70,
    val ringVolume: Int = 80,
    val notificationVolume: Int = 65,
    val hapticsEnabled: Boolean = true,
    val touchSoundsEnabled: Boolean = true,
    val chargingSoundEnabled: Boolean = true
)

enum class BatteryPercentagePosition(val label: String) {
    BESIDE_ICON("Beside Icon"),
    INSIDE_ICON("Inside Icon"),
    HIDDEN("Hidden")
}

data class BatterySettings(
    val percentagePosition: BatteryPercentagePosition = BatteryPercentagePosition.BESIDE_ICON,
    val isPowerSaverEnabled: Boolean = false,
    val showChargingAnimation: Boolean = true,
    val lowBatteryThreshold: Int = 20
)

data class PersistedSettings(
    val region: RegionalConfig = RegionalConfig(),
    val selectedWallpaper: WallpaperOption = WallpaperOption.AURORA,
    val isDarkDisplay: Boolean = true,
    val themePreferenceMode: ThemePreferenceMode = ThemePreferenceMode.DARK,
    val isOledDarkEnabled: Boolean = false,
    val isDoNotDisturb: Boolean = false,
    val isWifiEnabled: Boolean = true,
    val isBluetoothEnabled: Boolean = true,
    val selectedWifiSsid: String = "ProEdu-5G",
    val screenBrightness: Float = 0.92f,
    val navigationMode: NavigationMode = NavigationMode.THREE_BUTTON,
    val isFramedMode: Boolean = true,
    val soundProfile: SoundProfile = SoundProfile(),
    val batterySettings: BatterySettings = BatterySettings(),
    val homeLayout: HomeScreenLayoutState = HomeScreenLayoutState()
)

data class RegionPreset(
    val id: String,
    val label: String,
    val region: RegionalConfig
)

data class TimeZoneChoice(
    val id: String,
    val displayLabel: String
)

object RegionOptions {
    val presets: List<RegionPreset> = listOf(
        RegionPreset(
            id = "us",
            label = "United States (Default)",
            region = RegionalConfig(
                countryName = "United States",
                countryCode = "US",
                localeTag = "en-US",
                timeZoneId = "America/New_York",
                dateFormatPattern = "MM/dd/yyyy",
                use24HourFormat = false,
                currencyCode = "USD",
                temperatureUnit = "°F",
                measurementSystem = "US Customary"
            )
        ),
        RegionPreset(
            id = "gb",
            label = "United Kingdom",
            region = RegionalConfig(
                countryName = "United Kingdom",
                countryCode = "GB",
                localeTag = "en-GB",
                timeZoneId = "Europe/London",
                dateFormatPattern = "dd/MM/yyyy",
                use24HourFormat = true,
                currencyCode = "GBP",
                temperatureUnit = "°C",
                measurementSystem = "Metric"
            )
        ),
        RegionPreset(
            id = "ca",
            label = "Canada",
            region = RegionalConfig(
                countryName = "Canada",
                countryCode = "CA",
                localeTag = "en-CA",
                timeZoneId = "America/Toronto",
                dateFormatPattern = "yyyy-MM-dd",
                use24HourFormat = false,
                currencyCode = "CAD",
                temperatureUnit = "°C",
                measurementSystem = "Metric"
            )
        ),
        RegionPreset(
            id = "de",
            label = "Germany",
            region = RegionalConfig(
                countryName = "Germany",
                countryCode = "DE",
                localeTag = "de-DE",
                timeZoneId = "Europe/Berlin",
                dateFormatPattern = "dd.MM.yyyy",
                use24HourFormat = true,
                currencyCode = "EUR",
                temperatureUnit = "°C",
                measurementSystem = "Metric"
            )
        ),
        RegionPreset(
            id = "jp",
            label = "Japan",
            region = RegionalConfig(
                countryName = "Japan",
                countryCode = "JP",
                localeTag = "ja-JP",
                timeZoneId = "Asia/Tokyo",
                dateFormatPattern = "yyyy/MM/dd",
                use24HourFormat = true,
                currencyCode = "JPY",
                temperatureUnit = "°C",
                measurementSystem = "Metric"
            )
        ),
        RegionPreset(
            id = "au",
            label = "Australia",
            region = RegionalConfig(
                countryName = "Australia",
                countryCode = "AU",
                localeTag = "en-AU",
                timeZoneId = "Australia/Sydney",
                dateFormatPattern = "dd/MM/yyyy",
                use24HourFormat = false,
                currencyCode = "AUD",
                temperatureUnit = "°C",
                measurementSystem = "Metric"
            )
        ),
        RegionPreset(
            id = "in",
            label = "India",
            region = RegionalConfig(
                countryName = "India",
                countryCode = "IN",
                localeTag = "en-IN",
                timeZoneId = "Asia/Kolkata",
                dateFormatPattern = "dd/MM/yyyy",
                use24HourFormat = false,
                currencyCode = "INR",
                temperatureUnit = "°C",
                measurementSystem = "Metric"
            )
        )
    )

    val timeZones: List<TimeZoneChoice> = listOf(
        TimeZoneChoice("America/New_York", "New York (Eastern)"),
        TimeZoneChoice("America/Chicago", "Chicago (Central)"),
        TimeZoneChoice("America/Denver", "Denver (Mountain)"),
        TimeZoneChoice("America/Los_Angeles", "Los Angeles (Pacific)"),
        TimeZoneChoice("America/Anchorage", "Anchorage (Alaska)"),
        TimeZoneChoice("Pacific/Honolulu", "Honolulu (Hawaii)"),
        TimeZoneChoice("America/Toronto", "Toronto (Eastern CA)"),
        TimeZoneChoice("Europe/London", "London (UK)"),
        TimeZoneChoice("Europe/Berlin", "Berlin (CET)"),
        TimeZoneChoice("Asia/Tokyo", "Tokyo (JST)"),
        TimeZoneChoice("Australia/Sydney", "Sydney (AEST)"),
        TimeZoneChoice("Asia/Kolkata", "Kolkata (IST)"),
        TimeZoneChoice("UTC", "Coordinated Universal Time")
    )

    val dateFormats: List<String> = listOf(
        "MM/dd/yyyy",
        "dd/MM/yyyy",
        "yyyy-MM-dd",
        "dd.MM.yyyy",
        "yyyy/MM/dd"
    )

    val currencies: List<String> = listOf("USD", "EUR", "GBP", "CAD", "JPY", "AUD", "INR")
    val temperatureUnits: List<String> = listOf("°F", "°C")
    val measurementSystems: List<String> = listOf("US Customary", "Metric", "Imperial")
}

enum class SettingsSubScreen(val title: String) {
    MAIN("Settings"),
    HOME_PERSONALIZATION("Home Screen & Icons"),
    REGION_LOCALE("Region & Locale"),
    WALLPAPER_DISPLAY("Wallpaper & Display"),
    BATTERY("Battery & Power"),
    SOUND("Sound & Vibration"),
    NETWORK("Wi-Fi & Network"),
    BLUETOOTH("Bluetooth & Devices"),
    ABOUT("Device Info")
}

data class WifiNetworkOption(
    val ssid: String,
    val bandLabel: String,
    val securityLabel: String,
    val signalBars: Int
)

data class BluetoothAccessoryOption(
    val id: String,
    val name: String,
    val typeLabel: String,
    val batteryPercent: Int
)

object ConnectivityCatalog {
    val wifiNetworks: List<WifiNetworkOption> = listOf(
        WifiNetworkOption("ProEdu-5G", "5 GHz • Wi-Fi 6E", "WPA3 Personal", 4),
        WifiNetworkOption("Campus-Guest", "2.4 / 5 GHz", "WPA2 Enterprise", 3),
        WifiNetworkOption("Studio-Fiber", "6 GHz • Wi-Fi 7", "WPA3 Personal", 4),
        WifiNetworkOption("Mobile-Hotspot", "2.4 GHz", "WPA2 Personal", 2)
    )

    val bluetoothAccessories: List<BluetoothAccessoryOption> = listOf(
        BluetoothAccessoryOption("bt_buds", "Pro Edu Buds Pro", "Audio • AAC / Spatial", 88),
        BluetoothAccessoryOption("bt_watch", "Pro Watch Ultra", "Wearable • Health Sync", 74),
        BluetoothAccessoryOption("bt_keyboard", "Keychron K3 Wireless", "Input • HID Keyboard", 95),
        BluetoothAccessoryOption("bt_speaker", "Studio Mini Speaker", "Media Audio", 62)
    )
}

data class PublicIpInfo(
    val ip: String,
    val country: String,
    val countryCode: String,
    val regionName: String,
    val city: String,
    val isp: String,
    val dnsOk: Boolean,
    val dnsLatencyMs: Long,
    val httpsOk: Boolean,
    val httpsLatencyMs: Long,
    val checkedAtLabel: String
)

data class NetworkDiagnosticsState(
    val isRunning: Boolean = false,
    val result: PublicIpInfo? = null,
    val dnsOk: Boolean? = null,
    val dnsLatencyMs: Long? = null,
    val httpsOk: Boolean? = null,
    val httpsLatencyMs: Long? = null,
    val errorMessage: String? = null
)
