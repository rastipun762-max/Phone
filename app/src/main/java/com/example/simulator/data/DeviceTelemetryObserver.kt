package com.example.simulator.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import com.example.simulator.model.BatteryStatus
import com.example.simulator.model.NetworkStatus
import com.example.simulator.model.NetworkTransportType
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import java.util.Date

class DeviceTelemetryObserver(context: Context) {

    private val appContext = context.applicationContext

    fun observeTicker(intervalMillis: Long = 1000L): Flow<Date> = flow {
        while (true) {
            emit(Date())
            delay(intervalMillis)
        }
    }

    fun observeBattery(): Flow<BatteryStatus> = callbackFlow {
        val batteryManager = appContext.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager

        fun readBatteryFromIntent(intent: Intent?): BatteryStatus {
            val currentMicroAmps = runCatching {
                batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
            }.getOrNull()
            val currentMa = currentMicroAmps?.takeIf { it != Int.MIN_VALUE && it != 0 }?.let { it / 1000 }

            val chargeMins = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                runCatching { batteryManager?.computeChargeTimeRemaining() ?: -1L }
                    .getOrDefault(-1L)
                    .takeIf { it > 0L }
                    ?.let { (it / 60_000L).coerceAtLeast(1L) }
            } else null

            if (intent == null) {
                val fallbackLevel = batteryManager
                    ?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                    ?.takeIf { it in 0..100 } ?: 100
                val isCharging = batteryManager?.isCharging == true
                return BatteryStatus(
                    levelPercent = fallbackLevel,
                    isCharging = isCharging,
                    pluggedSource = if (isCharging) "USB / AC" else "Battery",
                    currentMa = currentMa,
                    chargeTimeRemainingMinutes = if (isCharging) chargeMins else null
                )
            }
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
            val percent = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val pluggedCode = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
            val pluggedSource = when (pluggedCode) {
                BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast"
                BatteryManager.BATTERY_PLUGGED_USB -> "USB"
                BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
                BatteryManager.BATTERY_PLUGGED_DOCK -> "Dock"
                else -> if (isCharging) "Power" else "Battery"
            }
            val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 250)
            val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 3950).coerceAtLeast(0)
            val healthCode = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
            val healthLabel = when (healthCode) {
                BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
                BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Warm"
                BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
                BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
                else -> "Normal"
            }
            return BatteryStatus(
                levelPercent = percent,
                isCharging = isCharging,
                healthLabel = healthLabel,
                temperatureCelsius = tempTenths / 10f,
                pluggedSource = pluggedSource,
                voltageMv = voltageMv,
                currentMa = currentMa,
                chargeTimeRemainingMinutes = if (isCharging && status != BatteryManager.BATTERY_STATUS_FULL) chargeMins else null
            )
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readBatteryFromIntent(intent))
            }
        }

        val initialIntent = appContext.registerReceiver(
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        trySend(readBatteryFromIntent(initialIntent))

        awaitClose {
            runCatching { appContext.unregisterReceiver(receiver) }
        }
    }

    fun observeNetwork(): Flow<NetworkStatus> = callbackFlow {
        val connectivityManager =
            appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        fun readCurrentNetwork(): NetworkStatus {
            val cm = connectivityManager ?: return NetworkStatus()
            return try {
                val activeNetwork = cm.activeNetwork
                val capabilities = activeNetwork?.let { cm.getNetworkCapabilities(it) }
                if (capabilities == null) {
                    NetworkStatus(
                        isConnected = false,
                        isValidated = false,
                        transportType = NetworkTransportType.OFFLINE,
                        isVpnActive = false,
                        label = "Offline"
                    )
                } else {
                    val hasInternet =
                        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    val isValidated =
                        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    val isVpn = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                    val transport = when {
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ->
                            NetworkTransportType.WIFI
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                            NetworkTransportType.CELLULAR
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ->
                            NetworkTransportType.ETHERNET
                        isVpn -> NetworkTransportType.VPN
                        else -> NetworkTransportType.OFFLINE
                    }
                    val label = when (transport) {
                        NetworkTransportType.WIFI -> "Wi-Fi"
                        NetworkTransportType.CELLULAR -> "5G"
                        NetworkTransportType.ETHERNET -> "Ethernet"
                        NetworkTransportType.VPN -> "VPN"
                        NetworkTransportType.OFFLINE -> "Offline"
                    }
                    val downlinkMbps = (capabilities.linkDownstreamBandwidthKbps / 1000).coerceAtLeast(0)
                    val uplinkMbps = (capabilities.linkUpstreamBandwidthKbps / 1000).coerceAtLeast(0)
                    val signalLevel = computeSignalLevel(
                        capabilities = capabilities,
                        isConnected = hasInternet && transport != NetworkTransportType.OFFLINE,
                        downlinkMbps = downlinkMbps
                    )
                    NetworkStatus(
                        isConnected = hasInternet && transport != NetworkTransportType.OFFLINE,
                        isValidated = isValidated,
                        transportType = transport,
                        isVpnActive = isVpn,
                        label = label,
                        signalLevel = signalLevel,
                        downlinkMbps = downlinkMbps,
                        uplinkMbps = uplinkMbps
                    )
                }
            } catch (_: SecurityException) {
                NetworkStatus(label = "Restricted", signalLevel = 0)
            }
        }

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(readCurrentNetwork())
            }

            override fun onLost(network: Network) {
                trySend(readCurrentNetwork())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(readCurrentNetwork())
            }
        }

        trySend(readCurrentNetwork())
        val registered = runCatching {
            connectivityManager?.registerDefaultNetworkCallback(callback)
        }.isSuccess

        awaitClose {
            if (registered) {
                runCatching { connectivityManager?.unregisterNetworkCallback(callback) }
            }
        }
    }

    private fun computeSignalLevel(
        capabilities: NetworkCapabilities,
        isConnected: Boolean,
        downlinkMbps: Int
    ): Int {
        if (!isConnected) return 0
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val dbm = capabilities.signalStrength
            if (dbm != NetworkCapabilities.SIGNAL_STRENGTH_UNSPECIFIED && dbm < 0) {
                return when {
                    dbm >= -55 -> 4
                    dbm >= -67 -> 3
                    dbm >= -78 -> 2
                    dbm >= -89 -> 1
                    else -> 1
                }
            }
        }
        return when {
            downlinkMbps >= 100 -> 4
            downlinkMbps >= 25 -> 3
            downlinkMbps >= 5 -> 2
            else -> 3
        }
    }
}
