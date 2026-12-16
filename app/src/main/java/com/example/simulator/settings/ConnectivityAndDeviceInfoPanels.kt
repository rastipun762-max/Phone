package com.example.simulator.settings

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeveloperMode
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.DeviceOrientation
import com.example.simulator.model.NavigationMode
import com.example.simulator.model.SmartphoneUiState
import com.example.ui.theme.AppIconBlue
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WifiAndNetworkPanel(
    state: SmartphoneUiState,
    onToggleWifi: () -> Unit,
    onToggleAirplaneMode: () -> Unit,
    onSelectWifiSsid: (String) -> Unit,
    onRunDiagnostics: () -> Unit
) {
    val context = LocalContext.current
    val diag = state.networkDiagnostics
    val effectiveNet = state.effectiveNetwork
    val wifiRadioActive = state.isWifiEnabled && !state.isAirplaneMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_network_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioSwitchCard(
            title = "Wi-Fi",
            subtitle = state.wifiStatusSummary,
            icon = if (wifiRadioActive) Icons.Rounded.Wifi else Icons.Rounded.SignalWifiOff,
            accent = if (wifiRadioActive) AppIconEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            checked = state.isWifiEnabled,
            onToggle = onToggleWifi,
            cardTag = "settings_wifi_panel_row",
            switchTag = "settings_wifi_panel_switch"
        )

        RadioSwitchCard(
            title = "Airplane Mode",
            subtitle = if (state.isAirplaneMode) "All virtual wireless radios paused" else "Wireless radios enabled",
            icon = Icons.Rounded.AirplanemodeActive,
            accent = if (state.isAirplaneMode) StatusWarningAmber else AppIconBlue,
            checked = state.isAirplaneMode,
            onToggle = onToggleAirplaneMode,
            cardTag = "settings_airplane_panel_row",
            switchTag = "settings_airplane_panel_switch"
        )

        AnimatedVisibility(visible = wifiRadioActive) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Available Wi-Fi Networks",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                ConnectivityCatalog.wifiNetworks.forEach { net ->
                    val isSelected = state.selectedWifiSsid == net.ssid
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectWifiSsid(net.ssid) }
                            .testTag("wifi_network_${net.ssid}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 56.dp)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = if (isSelected) StatusOnlineGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = net.ssid,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${net.bandLabel} • ${net.securityLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Surface(
                                    color = StatusOnlineGreen.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "Connected",
                                        color = StatusOnlineGreen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Secured network",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live ConnectivityManager Telemetry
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
                        imageVector = if (effectiveNet.isConnected) Icons.Rounded.Wifi else Icons.Rounded.SignalWifiOff,
                        contentDescription = null,
                        tint = if (effectiveNet.isConnected) StatusOnlineGreen else StatusOfflineRed
                    )
                    Text("Live Transport Telemetry", style = MaterialTheme.typography.titleSmall)
                }
                PanelInfoRow("Effective Status", effectiveNet.label)
                PanelInfoRow("Connected", if (effectiveNet.isConnected) "Yes" else "No")
                PanelInfoRow("Internet Validated", if (effectiveNet.isValidated) "Validated" else "Unverified")
                PanelInfoRow("VPN Interface", if (state.network.isVpnActive) "Active (System VPN)" else "None detected")
                PanelInfoRow("Virtual Device Region", "${state.region.countryName} (${state.region.countryCode})")
            }
        }

        // Public IP & DNS Diagnostics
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
                    PanelInfoRow(
                        "DNS Resolution",
                        if (diag.dnsOk) "OK (${diag.dnsLatencyMs} ms)" else "Failed (${diag.dnsLatencyMs} ms)"
                    )
                    PanelInfoRow(
                        "HTTPS Connectivity",
                        if (diag.httpsOk) "OK (${diag.httpsLatencyMs} ms)" else "Failed (${diag.httpsLatencyMs} ms)"
                    )
                }

                val ipInfo = diag.result
                if (ipInfo != null) {
                    HorizontalDivider()
                    PanelInfoRow("Actual Public IP", ipInfo.ip)
                    PanelInfoRow("Detected Country", "${ipInfo.country} (${ipInfo.countryCode})")
                    if (ipInfo.city.isNotBlank() || ipInfo.regionName.isNotBlank()) {
                        PanelInfoRow(
                            "IP Region / City",
                            listOf(ipInfo.city, ipInfo.regionName).filter { it.isNotBlank() }.joinToString(", ")
                        )
                    }
                    PanelInfoRow("ISP / Network", ipInfo.isp)
                    PanelInfoRow("Verified At", ipInfo.checkedAtLabel)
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
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(if (diag.isRunning) "Checking Network..." else "Run Public IP & DNS Test")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { launchSystemIntent(context, Settings.ACTION_WIFI_SETTINGS) },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("open_system_wifi_button")
            ) {
                Icon(Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Host Wi-Fi", fontSize = 12.sp)
            }
            OutlinedButton(
                onClick = { launchSystemIntent(context, Settings.ACTION_VPN_SETTINGS) },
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
fun BluetoothDevicesPanel(
    state: SmartphoneUiState,
    onToggleBluetooth: () -> Unit,
    onToggleBluetoothDevice: (String, String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isScanning by remember { mutableStateOf(false) }
    var scanMessage by remember { mutableStateOf<String?>(null) }
    val btActive = state.isBluetoothEnabled && !state.isAirplaneMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_bluetooth_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        RadioSwitchCard(
            title = "Bluetooth",
            subtitle = state.bluetoothStatusSummary,
            icon = if (btActive) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
            accent = if (btActive) AppIconIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
            checked = state.isBluetoothEnabled,
            onToggle = onToggleBluetooth,
            cardTag = "settings_bluetooth_panel_row",
            switchTag = "settings_bluetooth_panel_switch"
        )

        if (state.isAirplaneMode) {
            Surface(
                color = StatusWarningAmber.copy(alpha = 0.14f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Airplane Mode is on. Turn off Airplane Mode in Wi-Fi & Network or Quick Settings to connect Bluetooth accessories.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PanelInfoRow("Device Visibility", if (btActive) "Visible as Pro Edu Phone" else "Hidden")
                PanelInfoRow("Paired Accessories", "${ConnectivityCatalog.bluetoothAccessories.size} saved")
                PanelInfoRow(
                    "Active Connections",
                    if (btActive) "${state.connectedBluetoothDeviceIds.size} connected" else "Radio off"
                )
            }
        }

        if (btActive) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Paired & Nearby Devices",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = {
                        if (!isScanning) {
                            scope.launch {
                                isScanning = true
                                scanMessage = null
                                delay(900L)
                                isScanning = false
                                scanMessage = "${ConnectivityCatalog.bluetoothAccessories.size} nearby Bluetooth devices ready"
                            }
                        }
                    },
                    enabled = !isScanning,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 40.dp)
                        .testTag("bluetooth_scan_button")
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Scanning...", fontSize = 11.sp)
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Scan Nearby", fontSize = 11.sp)
                    }
                }
            }

            if (scanMessage != null) {
                Text(
                    text = scanMessage!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = StatusOnlineGreen
                )
            }

            ConnectivityCatalog.bluetoothAccessories.forEach { device ->
                val isConnected = device.id in state.connectedBluetoothDeviceIds
                val icon = when (device.id) {
                    "bt_buds" -> Icons.Rounded.Headphones
                    "bt_watch" -> Icons.Rounded.Watch
                    "bt_keyboard" -> Icons.Rounded.Keyboard
                    else -> Icons.Rounded.Speaker
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isConnected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        width = if (isConnected) 1.5.dp else 1.dp,
                        color = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleBluetoothDevice(device.id, device.name) }
                        .testTag("bluetooth_device_${device.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 60.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isConnected) AppIconIndigo.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isConnected) Icons.Rounded.BluetoothConnected else icon,
                                contentDescription = null,
                                tint = if (isConnected) AppIconIndigo else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isConnected) {
                                    "Connected • ${device.batteryPercent}% battery • ${device.typeLabel}"
                                } else {
                                    "Saved • Tap to connect (${device.typeLabel})"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isConnected) StatusOnlineGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = if (isConnected) {
                                StatusOnlineGreen.copy(alpha = 0.16f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (isConnected) "Active" else "Pair",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isConnected) StatusOnlineGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        } else if (!state.isBluetoothEnabled) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Turn on Bluetooth to view and connect your paired headphones, watch, keyboard, and speakers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        OutlinedButton(
            onClick = { launchSystemIntent(context, Settings.ACTION_BLUETOOTH_SETTINGS) },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("open_system_bluetooth_button")
        ) {
            Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("Host Android Bluetooth Settings", fontSize = 12.sp)
        }
    }
}

@Composable
fun DeviceInfoPanel(
    state: SmartphoneUiState,
    onTapBuildNumber: () -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onResetDefaults: () -> Unit
) {
    var resetConfirmed by remember { mutableStateOf(false) }
    val tempDisplay = if (state.region.temperatureUnit == "°F") {
        val tempF = (state.battery.temperatureCelsius * 9f / 5f) + 32f
        "${"%.1f".format(tempF)}°F"
    } else {
        "${"%.1f".format(state.battery.temperatureCelsius)}°C"
    }
    val buildNumber = "PROEDU.15.20261212"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_about_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Device Identity Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Smartphone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pro Edu Virtual Smartphone",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Android ${Build.VERSION.RELEASE} • ${state.installedAppIds.size} apps • ${if (state.isDarkDisplay) "Dark" else "Light"} Theme",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Hardware & Software Specs Card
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
                    Text("Hardware & OS Information", style = MaterialTheme.typography.titleSmall)
                }
                HorizontalDivider()
                PanelInfoRow("Device Name", "Pro Edu Phone")
                PanelInfoRow("Model", "${Build.MANUFACTURER} ${Build.MODEL}")
                PanelInfoRow("Android Version", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                PanelInfoRow("Architecture", Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a")
                PanelInfoRow(
                    "Display Mode",
                    "${if (state.orientation == DeviceOrientation.PORTRAIT) "Portrait" else "Landscape"} • ${state.themePreferenceMode.label}"
                )
                PanelInfoRow(
                    "Navigation Style",
                    if (state.navigationMode == NavigationMode.GESTURE) "Full-Screen Gestures" else "3-Button Navigation"
                )
                PanelInfoRow("Active Region", "${state.region.countryName} (${state.region.localeTag})")
            }
        }

        // Live Radio & Battery Status Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = AppIconEmerald)
                    Text("Live Radios & Battery Telemetry", style = MaterialTheme.typography.titleSmall)
                }
                HorizontalDivider()
                PanelInfoRow("Wi-Fi Status", state.wifiStatusSummary)
                PanelInfoRow("Bluetooth Status", state.bluetoothStatusSummary)
                PanelInfoRow("Network Transport", state.effectiveNetwork.label)
                PanelInfoRow("Battery Level", "${state.battery.levelPercent}% (${state.battery.pluggedSource})")
                PanelInfoRow("Battery Health & Temp", "${state.battery.healthLabel} • $tempDisplay")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenNetworkSettings,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                    ) {
                        Text("Wi-Fi Settings", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenBluetoothSettings,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                    ) {
                        Text("Bluetooth", fontSize = 11.sp)
                    }
                }
            }
        }

        // Interactive Build Number Card (Android Easter Egg)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                width = 1.dp,
                color = if (state.isDeveloperModeUnlocked) StatusOnlineGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onTapBuildNumber)
                .testTag("device_info_build_number_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (state.isDeveloperModeUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.DeveloperMode,
                        contentDescription = null,
                        tint = if (state.isDeveloperModeUnlocked) StatusOnlineGreen else MaterialTheme.colorScheme.primary
                    )
                    Column {
                        Text("Build Number", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = when {
                                state.isDeveloperModeUnlocked -> "$buildNumber • Developer mode unlocked"
                                state.developerModeTapCount > 0 ->
                                    "$buildNumber • Tap ${5 - state.developerModeTapCount} more times"
                                else -> "$buildNumber • Tap 5 times for Developer mode"
                            },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = if (state.isDeveloperModeUnlocked) StatusOnlineGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Reset Defaults Card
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
                    text = "Resets region & locale back to United States (en-US, America/New_York, 12-hour, USD, °F), restores Wi-Fi/Bluetooth/Dark Mode defaults, Aurora wallpaper, and sound levels.",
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
                        text = "Restored USA regional defaults, radio toggles, Aurora wallpaper, and sound profile.",
                        style = MaterialTheme.typography.bodySmall,
                        color = StatusOnlineGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun RadioSwitchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    checked: Boolean,
    onToggle: () -> Unit,
    cardTag: String,
    switchTag: String
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (checked) accent.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(role = Role.Switch, onClick = onToggle)
            .testTag(cardTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 62.dp)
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
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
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

@Composable
private fun PanelInfoRow(label: String, value: String) {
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

private fun launchSystemIntent(context: Context, action: String) {
    val primary = Intent(action).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    val started = runCatching { context.startActivity(primary); true }.getOrDefault(false)
    if (!started) {
        val fallback = Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        runCatching { context.startActivity(fallback) }
    }
}
