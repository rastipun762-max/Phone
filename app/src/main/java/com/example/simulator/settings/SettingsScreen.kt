package com.example.simulator.settings

import android.os.Build
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.simulator.model.HomeScreenLayoutState
import com.example.simulator.model.RegionalConfig
import com.example.simulator.model.SmartphoneUiState
import com.example.simulator.model.ThemePreferenceMode
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconOrange
import com.example.ui.theme.AppIconSlate
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun SettingsScreen(
    state: SmartphoneUiState,
    onNavigateSubScreen: (SettingsSubScreen) -> Unit,
    onExitToHome: () -> Unit,
    onApplyRegionPreset: (RegionPreset) -> Unit,
    onUpdateRegion: (RegionalConfig, String) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onToggleDarkDisplay: () -> Unit,
    onUpdateBrightness: (Float) -> Unit,
    onToggleFrameMode: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleNavigationMode: () -> Unit,
    onToggleDoNotDisturb: () -> Unit,
    onUpdateSoundProfile: ((SoundProfile) -> SoundProfile) -> Unit,
    onUpdateBatterySettings: ((BatterySettings) -> BatterySettings) -> Unit,
    onRunNetworkDiagnostics: () -> Unit,
    onResetAllDefaults: () -> Unit,
    onUpdateHomeLayout: (String, (HomeScreenLayoutState) -> HomeScreenLayoutState) -> Unit = { _, _ -> },
    onResetHomeLayout: () -> Unit = {},
    onSetThemeMode: (ThemePreferenceMode) -> Unit = {},
    onToggleOledDark: () -> Unit = {},
    onToggleWifi: () -> Unit = {},
    onToggleBluetooth: () -> Unit = {},
    onToggleAirplaneMode: () -> Unit = {},
    onSelectWifiSsid: (String) -> Unit = {},
    onToggleBluetoothDevice: (String, String) -> Unit = { _, _ -> },
    onTapBuildNumber: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = state.settingsSubScreen != SettingsSubScreen.MAIN) {
        onNavigateSubScreen(SettingsSubScreen.MAIN)
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .testTag("launched_app_settings")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Settings Navigation Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                if (state.settingsSubScreen != SettingsSubScreen.MAIN) {
                                    onNavigateSubScreen(SettingsSubScreen.MAIN)
                                } else {
                                    onExitToHome()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = if (state.settingsSubScreen != SettingsSubScreen.MAIN) {
                                    "Back to Settings"
                                } else {
                                    "Return Home"
                                }
                            )
                        }
                        Column {
                            Text(
                                text = state.settingsSubScreen.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.region.countryCode} • ${state.clockTimeFormatted}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onExitToHome,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Settings"
                        )
                    }
                }
            }

            HorizontalDivider()

            AnimatedContent(
                targetState = state.settingsSubScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "settings_subscreen_transition",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { subScreen ->
                when (subScreen) {
                    SettingsSubScreen.MAIN -> SettingsMainIndex(
                        state = state,
                        onOpenSubScreen = onNavigateSubScreen,
                        onToggleDarkDisplay = onToggleDarkDisplay,
                        onToggleWifi = onToggleWifi,
                        onToggleBluetooth = onToggleBluetooth
                    )
                    SettingsSubScreen.REGION_LOCALE -> RegionLocaleSettingsPanel(
                        state = state,
                        onApplyPreset = onApplyRegionPreset,
                        onUpdateRegion = onUpdateRegion
                    )
                    SettingsSubScreen.HOME_PERSONALIZATION -> HomePersonalizationSettingsPanel(
                        state = state,
                        onSelectWallpaper = onSelectWallpaper,
                        onUpdateHomeLayout = onUpdateHomeLayout,
                        onResetHomeLayout = onResetHomeLayout
                    )
                    SettingsSubScreen.WALLPAPER_DISPLAY -> WallpaperDisplaySettingsPanel(
                        state = state,
                        onSelectWallpaper = onSelectWallpaper,
                        onToggleDarkDisplay = onToggleDarkDisplay,
                        onUpdateBrightness = onUpdateBrightness,
                        onToggleFrameMode = onToggleFrameMode,
                        onToggleOrientation = onToggleOrientation,
                        onToggleNavigationMode = onToggleNavigationMode,
                        onSetThemeMode = onSetThemeMode,
                        onToggleOledDark = onToggleOledDark
                    )
                    SettingsSubScreen.BATTERY -> BatterySettingsPanel(
                        state = state,
                        onUpdateBatterySettings = onUpdateBatterySettings,
                        onUpdateSoundProfile = onUpdateSoundProfile
                    )
                    SettingsSubScreen.SOUND -> SoundSettingsPanel(
                        state = state,
                        onToggleDoNotDisturb = onToggleDoNotDisturb,
                        onUpdateSoundProfile = onUpdateSoundProfile
                    )
                    SettingsSubScreen.NETWORK -> WifiAndNetworkPanel(
                        state = state,
                        onToggleWifi = onToggleWifi,
                        onToggleAirplaneMode = onToggleAirplaneMode,
                        onSelectWifiSsid = onSelectWifiSsid,
                        onRunDiagnostics = onRunNetworkDiagnostics
                    )
                    SettingsSubScreen.BLUETOOTH -> BluetoothDevicesPanel(
                        state = state,
                        onToggleBluetooth = onToggleBluetooth,
                        onToggleBluetoothDevice = onToggleBluetoothDevice
                    )
                    SettingsSubScreen.ABOUT -> DeviceInfoPanel(
                        state = state,
                        onTapBuildNumber = onTapBuildNumber,
                        onOpenNetworkSettings = { onNavigateSubScreen(SettingsSubScreen.NETWORK) },
                        onOpenBluetoothSettings = { onNavigateSubScreen(SettingsSubScreen.BLUETOOTH) },
                        onResetDefaults = onResetAllDefaults
                    )
                }
            }
        }
    }
}

private data class SettingsCategoryItem(
    val subScreen: SettingsSubScreen,
    val title: String,
    val subtitle: String,
    val keywords: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun SettingsMainIndex(
    state: SmartphoneUiState,
    onOpenSubScreen: (SettingsSubScreen) -> Unit,
    onToggleDarkDisplay: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val categories = listOf(
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.REGION_LOCALE,
            title = "Device Region & Locale",
            subtitle = "${state.region.countryName} (${state.region.localeTag}) • ${state.timezoneAbbr} • ${state.region.temperatureUnit}",
            keywords = "country region language locale timezone date clock 12h 24h currency fahrenheit celsius units usa",
            icon = Icons.Rounded.Public,
            accent = AppIconBlue
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.HOME_PERSONALIZATION,
            title = "Home Screen & Icon Packs",
            subtitle = "${state.homeLayout.iconPack.label} icons • ${state.homeLayout.gridColumns}×${state.homeLayout.gridRows} grid • ${state.selectedWallpaper.label}",
            keywords = "home screen icon pack shape squircle circle material glass neon minimal grid size layout columns rows labels wallpaper background dock",
            icon = Icons.Rounded.Palette,
            accent = AppIconIndigo
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.WALLPAPER_DISPLAY,
            title = "Wallpaper & Display",
            subtitle = "${state.selectedWallpaper.label} • ${if (state.isDarkDisplay) "Dark" else "Light"} • ${(state.screenBrightness * 100).toInt()}%",
            keywords = "wallpaper background aurora horizon emerald obsidian sunset cyber sakura forest dark light theme brightness frame orientation gesture",
            icon = Icons.Rounded.Wallpaper,
            accent = AppIconBlue
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.BATTERY,
            title = "Battery & Power",
            subtitle = buildString {
                append("${state.battery.levelPercent}% • ")
                append(if (state.battery.isCharging) "Charging (${state.battery.pluggedSource})" else state.battery.healthLabel)
                if (state.batterySettings.isPowerSaverEnabled) append(" • Saver On")
            },
            keywords = "battery charging percentage power saver threshold status bar indicator",
            icon = Icons.Rounded.BatteryChargingFull,
            accent = AppIconEmerald
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.SOUND,
            title = "Sound & Vibration",
            subtitle = if (state.isDoNotDisturb) "Do Not Disturb active • Media ${state.mediaVolume}%" else "Media ${state.mediaVolume}% • Ring ${state.soundProfile.ringVolume}%",
            keywords = "sound volume media ring notification do not disturb dnd haptics vibration tone",
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            accent = AppIconOrange
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.NETWORK,
            title = "Wi-Fi & Network",
            subtitle = state.networkDiagnostics.result?.let {
                "${state.wifiStatusSummary} • IP ${it.ip}"
            } ?: "${state.wifiStatusSummary} • Airplane mode & IP test",
            keywords = "network wifi wi-fi internet airplane mode ssid ip address public dns https isp vpn diagnostics",
            icon = Icons.Rounded.Wifi,
            accent = AppIconEmerald
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.BLUETOOTH,
            title = "Bluetooth & Devices",
            subtitle = state.bluetoothStatusSummary,
            keywords = "bluetooth bt wireless headphones earbuds watch keyboard speaker pair connect",
            icon = Icons.Rounded.Bluetooth,
            accent = AppIconIndigo
        ),
        SettingsCategoryItem(
            subScreen = SettingsSubScreen.ABOUT,
            title = "Device Info",
            subtitle = "Android ${Build.VERSION.RELEASE} • ${Build.MODEL} • ${state.battery.levelPercent}% battery",
            keywords = "device info about model hardware android version build number developer battery reset defaults pro edu",
            icon = Icons.Rounded.Info,
            accent = AppIconSlate
        )
    )

    val filtered = if (searchQuery.isBlank()) {
        categories
    } else {
        val q = searchQuery.trim().lowercase()
        categories.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.keywords.contains(q)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_main_index"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search settings...", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search settings"
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search"
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_search_input")
        )

        // Quick Interactive Controls: Wi-Fi, Bluetooth & Dark Mode
        if (searchQuery.isBlank()) {
            val wifiActive = state.isWifiEnabled && !state.isAirplaneMode
            SettingsQuickToggleCard(
                title = "Wi-Fi",
                subtitle = state.wifiStatusSummary,
                icon = if (wifiActive) Icons.Rounded.Wifi else Icons.Rounded.SignalWifiOff,
                accent = AppIconEmerald,
                checked = state.isWifiEnabled,
                onToggle = onToggleWifi,
                onCardClick = { onOpenSubScreen(SettingsSubScreen.NETWORK) },
                cardTag = "settings_main_wifi_card",
                switchTag = "settings_main_wifi_switch"
            )

            val btActive = state.isBluetoothEnabled && !state.isAirplaneMode
            SettingsQuickToggleCard(
                title = "Bluetooth",
                subtitle = state.bluetoothStatusSummary,
                icon = if (btActive) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                accent = AppIconIndigo,
                checked = state.isBluetoothEnabled,
                onToggle = onToggleBluetooth,
                onCardClick = { onOpenSubScreen(SettingsSubScreen.BLUETOOTH) },
                cardTag = "settings_main_bluetooth_card",
                switchTag = "settings_main_bluetooth_switch"
            )
        }

        // Instant System-Wide Dark Mode Toggle Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = if (state.isDarkDisplay) 0.40f else 0.22f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable(role = Role.Switch, onClick = onToggleDarkDisplay)
                .testTag("settings_main_dark_mode_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = state.isDarkDisplay,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "settings_main_dark_icon"
                        ) { dark ->
                            Icon(
                                imageVector = if (dark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.dark_mode_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = when {
                                state.isDarkDisplay && state.isOledDarkEnabled -> "AMOLED Pure Black • Instant toggle"
                                state.themePreferenceMode == ThemePreferenceMode.SYSTEM ->
                                    "Following System (${if (state.isDarkDisplay) "Dark" else "Light"})"
                                state.isDarkDisplay -> stringResource(R.string.dark_mode_subtitle_on)
                                else -> stringResource(R.string.dark_mode_subtitle_off)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Switch(
                    checked = state.isDarkDisplay,
                    onCheckedChange = { onToggleDarkDisplay() },
                    modifier = Modifier.testTag("settings_main_dark_mode_switch")
                )
            }
        }

        // Device Summary Card (tappable to open Device Info)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .clickable { onOpenSubScreen(SettingsSubScreen.ABOUT) }
                .testTag("settings_device_summary_card")
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Smartphone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pro Edu Smartphone", style = MaterialTheme.typography.titleSmall)
                    Text(
                        text = "${state.region.countryName} • ${state.effectiveNetwork.label} • ${state.battery.levelPercent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open Device Info",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (filtered.isEmpty()) {
            Text(
                text = "No matching settings found for \"$searchQuery\".",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            filtered.forEach { item ->
                SettingsCategoryCard(
                    item = item,
                    onClick = { onOpenSubScreen(item.subScreen) }
                )
            }
        }
    }
}

@Composable
private fun SettingsCategoryCard(
    item: SettingsCategoryItem,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("settings_category_${item.subScreen.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(item.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open ${item.title}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsQuickToggleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    onToggle: () -> Unit,
    onCardClick: () -> Unit,
    cardTag: String,
    switchTag: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) accent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
            .testTag(cardTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 64.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = if (checked) 0.18f else 0.10f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() },
                modifier = Modifier.testTag(switchTag)
            )
        }
    }
}
