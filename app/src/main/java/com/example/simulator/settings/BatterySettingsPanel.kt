package com.example.simulator.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulator.model.SmartphoneUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusChargingTeal
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusOnlineGreen
import com.example.ui.theme.StatusWarningAmber
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatterySettingsPanel(
    state: SmartphoneUiState,
    onUpdateBatterySettings: ((BatterySettings) -> BatterySettings) -> Unit,
    onUpdateSoundProfile: ((SoundProfile) -> SoundProfile) -> Unit
) {
    val context = LocalContext.current
    val battery = state.battery
    val settings = state.batterySettings

    val animatedLevel by animateFloatAsState(
        targetValue = (battery.levelPercent.coerceIn(0, 100) / 100f),
        label = "battery_hero_level"
    )
    val accentColor = when {
        battery.isCharging -> StatusChargingTeal
        settings.isPowerSaverEnabled -> StatusWarningAmber
        battery.levelPercent <= settings.lowBatteryThreshold -> StatusOfflineRed
        else -> StatusOnlineGreen
    }
    val tempDisplay = if (state.region.temperatureUnit == "°F") {
        val tempF = (battery.temperatureCelsius * 9f / 5f) + 32f
        "${"%.1f".format(tempF)}°F"
    } else {
        "${"%.1f".format(battery.temperatureCelsius)}°C"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp)
            .testTag("settings_battery_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live Battery Hero Card
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accentColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull
                                else if (settings.isPowerSaverEnabled) Icons.Rounded.BatterySaver
                                else Icons.Rounded.BatteryStd,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "${battery.levelPercent}%",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = accentColor
                            )
                            Text(
                                text = when {
                                    battery.isCharging && battery.levelPercent == 100 -> "Fully Charged (${battery.pluggedSource})"
                                    battery.isCharging -> "Charging via ${battery.pluggedSource}"
                                    settings.isPowerSaverEnabled -> "Discharging • Battery Saver Active"
                                    else -> "Discharging • ${battery.healthLabel} Health"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (battery.isCharging) {
                        Surface(
                            color = StatusChargingTeal.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = StatusChargingTeal,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = battery.pluggedSource,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = StatusChargingTeal
                                )
                            }
                        }
                    }
                }

                // Segmented Live Charge Progress Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = animatedLevel.coerceAtLeast(0.03f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricPill("Health", battery.healthLabel)
                    MetricPill("Temp", tempDisplay)
                    MetricPill("Voltage", "${battery.voltageMv} mV")
                    if (battery.currentMa != null) {
                        MetricPill("Current", "${abs(battery.currentMa)} mA")
                    }
                }

                if (battery.chargeTimeRemainingMinutes != null) {
                    Text(
                        text = "Estimated ${battery.chargeTimeRemainingMinutes} min until full charge",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = StatusChargingTeal
                    )
                }
            }
        }

        // Interactive Status Bar Battery Percentage Position
        Text(
            text = "Status Bar Battery Percentage",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            BatteryPercentagePosition.entries.forEach { position ->
                FilterChip(
                    selected = settings.percentagePosition == position,
                    onClick = {
                        onUpdateBatterySettings { it.copy(percentagePosition = position) }
                    },
                    label = { Text(position.label, fontSize = 12.sp) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("battery_pos_${position.name.lowercase()}")
                )
            }
        }

        // Interactive Power & Charging Toggles
        BatterySwitchCard(
            title = "Battery Saver Mode",
            subtitle = if (settings.isPowerSaverEnabled) "Status bar shows amber + saver indicator" else "Standard performance & display profile",
            checked = settings.isPowerSaverEnabled,
            onCheckedChange = { enabled ->
                onUpdateBatterySettings { it.copy(isPowerSaverEnabled = enabled) }
            },
            testTagName = "settings_battery_saver_switch"
        )

        BatterySwitchCard(
            title = "Animated Charging Indicator",
            subtitle = if (settings.showChargingAnimation) "Status bar battery pulses smoothly while charging" else "Static charging bolt indicator",
            checked = settings.showChargingAnimation,
            onCheckedChange = { enabled ->
                onUpdateBatterySettings { it.copy(showChargingAnimation = enabled) }
            },
            testTagName = "settings_charging_anim_switch"
        )

        BatterySwitchCard(
            title = "Charging Feedback Sound",
            subtitle = "Chime when USB, AC, or wireless charger connects",
            checked = state.soundProfile.chargingSoundEnabled,
            onCheckedChange = { enabled ->
                onUpdateSoundProfile { it.copy(chargingSoundEnabled = enabled) }
            },
            testTagName = "settings_battery_charging_sound_switch"
        )

        // Low-Battery Warning Threshold
        Text(
            text = "Low-Battery Alert Threshold",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(15, 20, 25).forEach { threshold ->
                FilterChip(
                    selected = settings.lowBatteryThreshold == threshold,
                    onClick = {
                        onUpdateBatterySettings { it.copy(lowBatteryThreshold = threshold) }
                    },
                    label = { Text("Below $threshold%", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("battery_threshold_$threshold")
                )
            }
        }

        OutlinedButton(
            onClick = {
                val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val launched = runCatching { context.startActivity(intent); true }.getOrDefault(false)
                if (!launched) {
                    val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching { context.startActivity(fallback) }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("open_system_battery_usage_button")
        ) {
            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text("Open System Battery Usage")
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun BatterySwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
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
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
