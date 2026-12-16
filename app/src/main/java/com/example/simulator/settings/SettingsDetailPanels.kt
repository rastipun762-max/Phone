package com.example.simulator.settings

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.RegionalConfig
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.ThemePreferenceMode
import com.example.simulator.ui.WallpaperBackgroundLayer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianWallpaperBottom
import com.example.ui.theme.ObsidianWallpaperMid
import com.example.ui.theme.ObsidianWallpaperTop
import com.example.ui.theme.ProEduSky
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RegionLocaleSettingsPanel(
    state: SmartphoneUiState,
    onApplyPreset: (RegionPreset) -> Unit,
    onUpdateRegion: (RegionalConfig, String) -> Unit
) {
    val region = state.region
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_region_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Format Preview Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Live Virtual Device Format",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${state.clockTimeFormatted}:${state.clockSecondsFormatted} ${state.timezoneAbbr}  •  ${state.dateFormatted}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(
                    text = "${region.countryName} (${region.localeTag}) • ${region.currencyCode} • ${region.temperatureUnit} • ${region.measurementSystem}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        NoticeCard(
            title = "Virtual Region vs. Network IP",
            body = "Device region controls system clock, calendar, currency, and unit formatting only. It never alters your real public IP address."
        )

        SectionTitle("Country & Region Presets")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RegionOptions.presets.forEach { preset ->
                val selected = preset.region.countryCode == region.countryCode &&
                    preset.region.localeTag == region.localeTag
                FilterChip(
                    selected = selected,
                    onClick = { onApplyPreset(preset) },
                    label = { Text("${preset.region.countryCode} • ${preset.region.countryName}", fontSize = 12.sp) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("region_preset_${preset.id}")
                )
            }
        }

        SectionTitle("Time Zone")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            RegionOptions.timeZones.forEach { tz ->
                FilterChip(
                    selected = region.timeZoneId == tz.id,
                    onClick = {
                        onUpdateRegion(
                            region.copy(timeZoneId = tz.id),
                            "Timezone: ${tz.id}"
                        )
                    },
                    label = { Text(tz.displayLabel, fontSize = 11.sp) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }

        SectionTitle("Time & Date Formatting")
        SettingsSwitchRow(
            title = "24-Hour Clock",
            subtitle = if (region.use24HourFormat) "Using 24-hour format (14:30)" else "Using 12-hour US format (2:30 PM)",
            checked = region.use24HourFormat,
            onCheckedChange = { use24 ->
                onUpdateRegion(
                    region.copy(use24HourFormat = use24),
                    if (use24) "24-hour clock" else "12-hour clock"
                )
            },
            testTagName = "settings_24h_switch"
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RegionOptions.dateFormats.forEach { pattern ->
                FilterChip(
                    selected = region.dateFormatPattern == pattern,
                    onClick = {
                        onUpdateRegion(
                            region.copy(dateFormatPattern = pattern),
                            "Date format: $pattern"
                        )
                    },
                    label = { Text(pattern, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }

        SectionTitle("Currency, Temperature & Units")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RegionOptions.currencies.forEach { currency ->
                FilterChip(
                    selected = region.currencyCode == currency,
                    onClick = {
                        onUpdateRegion(
                            region.copy(currencyCode = currency),
                            "Currency: $currency"
                        )
                    },
                    label = { Text(currency, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RegionOptions.temperatureUnits.forEach { unit ->
                FilterChip(
                    selected = region.temperatureUnit == unit,
                    onClick = {
                        onUpdateRegion(
                            region.copy(temperatureUnit = unit),
                            "Temperature: $unit"
                        )
                    },
                    label = { Text(if (unit == "°F") "Fahrenheit (°F)" else "Celsius (°C)", fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RegionOptions.measurementSystems.forEach { sys ->
                FilterChip(
                    selected = region.measurementSystem == sys,
                    onClick = {
                        onUpdateRegion(
                            region.copy(measurementSystem = sys),
                            "Units: $sys"
                        )
                    },
                    label = { Text(sys, fontSize = 12.sp) },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                )
            }
        }
    }
}

@Composable
fun WallpaperDisplaySettingsPanel(
    state: SmartphoneUiState,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onToggleDarkDisplay: () -> Unit,
    onUpdateBrightness: (Float) -> Unit,
    onToggleFrameMode: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    onSetThemeMode: (ThemePreferenceMode) -> Unit = {},
    onToggleOledDark: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_display_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle("System-Wide Dark Mode")
        SettingsSwitchRow(
            title = "Dark Mode",
            subtitle = if (state.isDarkDisplay) {
                if (state.isOledDarkEnabled) "Pure Black AMOLED surfaces active across all apps"
                else "Dark system surfaces active across all apps"
            } else {
                "Light system surfaces active across all apps"
            },
            checked = state.isDarkDisplay,
            onCheckedChange = { onToggleDarkDisplay() },
            testTagName = "settings_dark_theme_switch"
        )

        // 3-Way Theme Mode Selector (Dark / Light / Follow System)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemePreferenceMode.entries.forEach { mode ->
                val isSelected = state.themePreferenceMode == mode
                val previewBg = when (mode) {
                    ThemePreferenceMode.DARK -> Color(0xFF0E1525)
                    ThemePreferenceMode.LIGHT -> Color(0xFFF8FAFC)
                    ThemePreferenceMode.SYSTEM -> if (state.isDarkDisplay) Color(0xFF152036) else Color(0xFFE2E8F0)
                }
                val previewAccent = when (mode) {
                    ThemePreferenceMode.DARK -> ProEduSky
                    ThemePreferenceMode.LIGHT -> Color(0xFF2563EB)
                    ThemePreferenceMode.SYSTEM -> MaterialTheme.colorScheme.primary
                }
                val iconVector = when (mode) {
                    ThemePreferenceMode.DARK -> Icons.Rounded.DarkMode
                    ThemePreferenceMode.LIGHT -> Icons.Rounded.LightMode
                    ThemePreferenceMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (state.isDarkDisplay) 0.35f else 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSetThemeMode(mode) }
                        .testTag("theme_mode_${mode.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 86.dp)
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(previewBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = iconVector,
                                contentDescription = mode.label,
                                tint = previewAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        SettingsSwitchRow(
            title = "Pure Black (AMOLED) Dark",
            subtitle = if (state.isOledDarkEnabled) {
                "True #000000 backgrounds active in Dark Mode"
            } else {
                "Standard deep slate dark surfaces"
            },
            checked = state.isOledDarkEnabled,
            onCheckedChange = { onToggleOledDark() },
            testTagName = "settings_oled_dark_switch"
        )

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Screen Brightness", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${(state.screenBrightness * 100).toInt()}%",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = state.screenBrightness,
                    onValueChange = onUpdateBrightness,
                    valueRange = 0.35f..1.0f,
                    modifier = Modifier.testTag("settings_brightness_slider")
                )
            }
        }

        SectionTitle("Home Screen Wallpapers")
        val pairs = WallpaperOption.entries.chunked(2)
        pairs.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { option ->
                    WallpaperCard(
                        option = option,
                        selected = state.selectedWallpaper == option,
                        onClick = { onSelectWallpaper(option) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        SectionTitle("Virtual Frame & Navigation")
        SettingsSwitchRow(
            title = "Realistic Device Bezel Frame",
            subtitle = if (state.isFramedMode) "Titanium chassis & side hardware buttons visible" else "Full-screen edge-to-edge display",
            checked = state.isFramedMode,
            onCheckedChange = { onToggleFrameMode() },
            testTagName = "settings_frame_switch"
        )

        SettingsSwitchRow(
            title = "Landscape Orientation",
            subtitle = if (state.orientation == DeviceOrientation.LANDSCAPE) "19:9 Landscape active" else "9:19 Portrait active",
            checked = state.orientation == DeviceOrientation.LANDSCAPE,
            onCheckedChange = { onToggleOrientation() },
            testTagName = "settings_orientation_switch"
        )

        SettingsSwitchRow(
            title = "Gesture Navigation Pill",
            subtitle = if (state.navigationMode == NavigationMode.GESTURE) "Modern gesture bar enabled" else "Classic 3-button Android bar",
            checked = state.navigationMode == NavigationMode.GESTURE,
            onCheckedChange = { onToggleNavigationMode() },
            testTagName = "settings_gesture_nav_switch"
        )
    }
}

@Composable
private fun WallpaperCard(
    option: WallpaperOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("wallpaper_option_${option.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(88.dp)
            ) {
                WallpaperBackgroundLayer(
                    option = option,
                    contentDescription = "${option.label} wallpaper preview",
                    modifier = Modifier.fillMaxSize()
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected wallpaper",
                        tint = ProEduSky,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SoundSettingsPanel(
    state: SmartphoneUiState,
    onToggleDoNotDisturb: () -> Unit,
    onUpdateSoundProfile: ((SoundProfile) -> SoundProfile) -> Unit
) {
    val scope = rememberCoroutineScope()
    var toneFeedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_sound_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsSwitchRow(
            title = "Do Not Disturb",
            subtitle = if (state.isDoNotDisturb) "Alerts silenced in virtual status bar" else "Normal notifications and alerts enabled",
            checked = state.isDoNotDisturb,
            onCheckedChange = { onToggleDoNotDisturb() },
            leadingIcon = Icons.Rounded.DoNotDisturbOn,
            testTagName = "settings_dnd_switch"
        )

        VolumeSliderCard(
            title = "Media Volume",
            subtitle = "Synced with physical side volume buttons",
            value = state.mediaVolume,
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            onValueChange = { vol -> onUpdateSoundProfile { it.copy(mediaVolume = vol) } },
            testTagName = "settings_media_volume_slider"
        )

        VolumeSliderCard(
            title = "Ring Volume",
            subtitle = "Incoming calls and alerts",
            value = state.soundProfile.ringVolume,
            icon = Icons.Rounded.RingVolume,
            onValueChange = { vol -> onUpdateSoundProfile { it.copy(ringVolume = vol) } },
            testTagName = "settings_ring_volume_slider"
        )

        VolumeSliderCard(
            title = "Notification Volume",
            subtitle = "App badges and system banners",
            value = state.soundProfile.notificationVolume,
            icon = Icons.Rounded.NotificationsActive,
            onValueChange = { vol -> onUpdateSoundProfile { it.copy(notificationVolume = vol) } },
            testTagName = "settings_notif_volume_slider"
        )

        SettingsSwitchRow(
            title = "Touch Haptics",
            subtitle = "Subtle vibration on button taps and edge-swipe gestures",
            checked = state.soundProfile.hapticsEnabled,
            onCheckedChange = { enabled -> onUpdateSoundProfile { it.copy(hapticsEnabled = enabled) } },
            testTagName = "settings_haptics_switch"
        )

        SettingsSwitchRow(
            title = "Touch Click Sounds",
            subtitle = "Crisp click audio on buttons and gesture navigation",
            checked = state.soundProfile.touchSoundsEnabled,
            onCheckedChange = { enabled -> onUpdateSoundProfile { it.copy(touchSoundsEnabled = enabled) } },
            testTagName = "settings_touch_sounds_switch"
        )

        SettingsSwitchRow(
            title = "Charging Feedback Sound",
            subtitle = "Chime when USB or wireless power connects",
            checked = state.soundProfile.chargingSoundEnabled,
            onCheckedChange = { enabled -> onUpdateSoundProfile { it.copy(chargingSoundEnabled = enabled) } },
            testTagName = "settings_charging_sound_switch"
        )

        Button(
            onClick = {
                val vol = if (state.isDoNotDisturb) 0 else state.mediaVolume.coerceIn(10, 100)
                val played = runCatching {
                    val generator = ToneGenerator(AudioManager.STREAM_MUSIC, vol)
                    generator.startTone(ToneGenerator.TONE_PROP_BEEP2, 260)
                    scope.launch {
                        delay(350L)
                        runCatching { generator.release() }
                    }
                    true
                }.getOrDefault(false)
                toneFeedback = when {
                    state.isDoNotDisturb -> "Do Not Disturb is active — test chime muted."
                    played -> "Played audio test chime at ${state.mediaVolume}% media volume."
                    else -> "Audio hardware unavailable in current environment."
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("play_test_tone_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text("Play Audio Test Tone")
        }

        if (toneFeedback != null) {
            Text(
                text = toneFeedback!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun NetworkSettingsPanel(
    state: SmartphoneUiState,
    onRunDiagnostics: () -> Unit
) {
    val context = LocalContext.current
    val diag = state.networkDiagnostics

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_network_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        NoticeCard(
            title = "Strict Network Separation",
            body = "Virtual Device Region (${state.region.countryName}) is independent from your Actual Public IP Location. A USA public IP only displays when your real network or VPN routes through a USA exit node."
        )

        // Real ConnectivityManager Telemetry
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = null,
                        tint = if (state.network.isConnected) StatusOnlineGreen else StatusOfflineRed
                    )
                    Text("Live Transport Telemetry", style = MaterialTheme.typography.titleSmall)
                }
                InfoRow("Transport", state.network.label)
                InfoRow("Connected", if (state.network.isConnected) "Yes" else "No")
                InfoRow("Internet Validated", if (state.network.isValidated) "Validated" else "Unverified")
                InfoRow("VPN Interface", if (state.network.isVpnActive) "Active (System VPN)" else "None detected")
                InfoRow("Virtual Device Region", "${state.region.countryName} (${state.region.countryCode})")
            }
        }

        // Real Public IP, DNS & HTTPS Diagnostics
        Card(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Dns,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Public IP & DNS Diagnostics", style = MaterialTheme.typography.titleSmall)
                    }
                    if (diag.isRunning) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                }

                if (diag.dnsOk != null && diag.httpsOk != null) {
                    InfoRow(
                        "DNS Resolution",
                        if (diag.dnsOk) "OK (${diag.dnsLatencyMs} ms)" else "Failed (${diag.dnsLatencyMs} ms)"
                    )
                    InfoRow(
                        "HTTPS Connectivity",
                        if (diag.httpsOk) "OK (${diag.httpsLatencyMs} ms)" else "Failed (${diag.httpsLatencyMs} ms)"
                    )
                }

                val ipInfo = diag.result
                if (ipInfo != null) {
                    HorizontalDivider()
                    InfoRow("Actual Public IP", ipInfo.ip)
                    InfoRow("Detected Country", "${ipInfo.country} (${ipInfo.countryCode})")
                    if (ipInfo.city.isNotBlank() || ipInfo.regionName.isNotBlank()) {
                        InfoRow("IP Region / City", listOf(ipInfo.city, ipInfo.regionName).filter { it.isNotBlank() }.joinToString(", "))
                    }
                    InfoRow("ISP / Network", ipInfo.isp)
                    InfoRow("Verified At", ipInfo.checkedAtLabel)

                    val isUsExit = ipInfo.countryCode.equals("US", ignoreCase = true)
                    Surface(
                        color = (if (isUsExit) StatusOnlineGreen else StatusWarningAmber).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isUsExit) {
                                "Verified USA network exit IP detected."
                            } else {
                                "Actual exit IP is ${ipInfo.country} (${ipInfo.countryCode}), independent of virtual ${state.region.countryCode} region."
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else if (!diag.isRunning && diag.errorMessage == null) {
                    Text(
                        text = "Run a live check to verify DNS resolution, HTTPS reachability, actual public IP, country, and ISP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (diag.errorMessage != null) {
                    Surface(
                        color = StatusOfflineRed.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = diag.errorMessage,
                            fontSize = 12.sp,
                            color = StatusOfflineRed,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = onRunDiagnostics,
                    enabled = !diag.isRunning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("run_network_diagnostics_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(if (diag.isRunning) "Checking Network..." else "Run Public IP & DNS Test")
                }
            }
        }

        SectionTitle("External Network & VPN Settings")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { launchSystemSettingsIntent(context, Settings.ACTION_WIFI_SETTINGS) },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_system_wifi_button")
            ) {
                Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Wi-Fi", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { launchSystemSettingsIntent(context, Settings.ACTION_VPN_SETTINGS) },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_system_vpn_button")
            ) {
                Icon(Icons.Rounded.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("VPN Client", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AboutDevicePanel(
    state: SmartphoneUiState,
    onResetDefaults: () -> Unit
) {
    var resetConfirmed by remember { mutableStateOf(false) }
    val tempDisplay = if (state.region.temperatureUnit == "°F") {
        val tempF = (state.battery.temperatureCelsius * 9f / 5f) + 32f
        "${"%.1f".format(tempF)}°F"
    } else {
        "${"%.1f".format(state.battery.temperatureCelsius)}°C"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_about_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text("Pro Edu Virtual Smartphone", style = MaterialTheme.typography.titleMedium)
                }
                HorizontalDivider()
                InfoRow("Developer", "Pro Edu")
                InfoRow("Device Model", "${Build.MANUFACTURER} ${Build.MODEL}")
                InfoRow("Android OS", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                InfoRow("Active Region", "${state.region.countryName} (${state.region.localeTag})")
                InfoRow("Battery Telemetry", "${state.battery.levelPercent}% • ${state.battery.healthLabel} • $tempDisplay")
                InfoRow("Network Status", state.network.label)
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Restore Default Configuration", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Resets region & locale back to United States (en-US, America/New_York, 12-hour, USD, °F), restores Aurora wallpaper, and resets sound levels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        onResetDefaults()
                        resetConfirmed = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("reset_settings_defaults_button")
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Reset to USA Defaults")
                }
                if (resetConfirmed) {
                    Text(
                        text = "Restored USA regional defaults, Aurora wallpaper, and default sound profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusOnlineGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun NoticeCard(title: String, body: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    testTagName: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onCheckedChange(!checked) }
            .testTag(testTagName)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
private fun VolumeSliderCard(
    title: String,
    subtitle: String,
    value: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onValueChange: (Int) -> Unit,
    testTagName: String
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall)
                        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    text = "$value%",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange(it.toInt().coerceIn(0, 100)) },
                valueRange = 0f..100f,
                modifier = Modifier.testTag(testTagName)
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun launchSystemSettingsIntent(context: Context, action: String) {
    val primary = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    val started = runCatching { context.startActivity(primary); true }.getOrDefault(false)
    if (!started) {
        val fallback = Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(fallback) }
    }
}
