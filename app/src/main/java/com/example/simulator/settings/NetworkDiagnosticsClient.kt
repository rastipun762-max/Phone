package com.example.simulator.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.InetAddress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed interface DiagnosticsRunOutcome {
    data class Success(val info: PublicIpInfo) : DiagnosticsRunOutcome
    data class Failure(
        val dnsOk: Boolean,
        val dnsLatencyMs: Long,
        val httpsOk: Boolean,
        val httpsLatencyMs: Long,
        val message: String
    ) : DiagnosticsRunOutcome
}

class NetworkDiagnosticsClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()
) {
    suspend fun runDiagnostics(localeTag: String): DiagnosticsRunOutcome = withContext(Dispatchers.IO) {
        val dnsStart = System.currentTimeMillis()
        val dnsOk = runCatching {
            InetAddress.getByName("www.google.com").hostAddress?.isNotBlank() == true
        }.getOrDefault(false)
        val dnsLatency = (System.currentTimeMillis() - dnsStart).coerceAtLeast(1L)

        val httpsStart = System.currentTimeMillis()
        val httpsOk = runCatching {
            val req = Request.Builder()
                .url("https://www.google.com/generate_204")
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                resp.code == 204 || resp.isSuccessful
            }
        }.getOrDefault(false)
        val httpsLatency = (System.currentTimeMillis() - httpsStart).coerceAtLeast(1L)

        if (!dnsOk || !httpsOk) {
            return@withContext DiagnosticsRunOutcome.Failure(
                dnsOk = dnsOk,
                dnsLatencyMs = dnsLatency,
                httpsOk = httpsOk,
                httpsLatencyMs = httpsLatency,
                message = when {
                    !dnsOk -> "DNS resolution failed. Check active Wi-Fi, cellular, or VPN connection."
                    else -> "HTTPS connectivity check failed. Upstream network may be restricted."
                }
            )
        }

        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.forLanguageTag(localeTag)).format(Date())

        val primaryIp = fetchIpFromIpWhoIs(dnsOk, dnsLatency, httpsOk, httpsLatency, timestamp)
        if (primaryIp != null) {
            return@withContext DiagnosticsRunOutcome.Success(primaryIp)
        }

        val fallbackIp = fetchIpFromIpApiCo(dnsOk, dnsLatency, httpsOk, httpsLatency, timestamp)
        if (fallbackIp != null) {
            return@withContext DiagnosticsRunOutcome.Success(fallbackIp)
        }

        DiagnosticsRunOutcome.Failure(
            dnsOk = dnsOk,
            dnsLatencyMs = dnsLatency,
            httpsOk = httpsOk,
            httpsLatencyMs = httpsLatency,
            message = "DNS and HTTPS succeeded, but public IP lookup endpoints were unreachable or rate-limited."
        )
    }

    private fun fetchIpFromIpWhoIs(
        dnsOk: Boolean,
        dnsLatencyMs: Long,
        httpsOk: Boolean,
        httpsLatencyMs: Long,
        checkedAt: String
    ): PublicIpInfo? {
        return runCatching {
            val req = Request.Builder()
                .url("https://ipwho.is/")
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string() ?: return@use null
                parseIpWhoIsJson(
                    rawJson = body,
                    dnsOk = dnsOk,
                    dnsLatencyMs = dnsLatencyMs,
                    httpsOk = httpsOk,
                    httpsLatencyMs = httpsLatencyMs,
                    checkedAt = checkedAt
                )
            }
        }.getOrNull()
    }

    private fun fetchIpFromIpApiCo(
        dnsOk: Boolean,
        dnsLatencyMs: Long,
        httpsOk: Boolean,
        httpsLatencyMs: Long,
        checkedAt: String
    ): PublicIpInfo? {
        return runCatching {
            val req = Request.Builder()
                .url("https://ipapi.co/json/")
                .header("Accept", "application/json")
                .header("User-Agent", "ProEduAndroidSimulator/1.0")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string() ?: return@use null
                parseIpApiCoJson(
                    rawJson = body,
                    dnsOk = dnsOk,
                    dnsLatencyMs = dnsLatencyMs,
                    httpsOk = httpsOk,
                    httpsLatencyMs = httpsLatencyMs,
                    checkedAt = checkedAt
                )
            }
        }.getOrNull()
    }

    companion object {
        internal fun parseIpWhoIsJson(
            rawJson: String,
            dnsOk: Boolean,
            dnsLatencyMs: Long,
            httpsOk: Boolean,
            httpsLatencyMs: Long,
            checkedAt: String
        ): PublicIpInfo? {
            return runCatching {
                val json = JSONObject(rawJson)
                if (!json.optBoolean("success", true)) return null
                val ip = json.optString("ip").trim()
                if (ip.isBlank()) return null

                val connection = json.optJSONObject("connection")
                val ispName = connection?.optString("isp")?.takeIf { it.isNotBlank() }
                    ?: connection?.optString("org")?.takeIf { it.isNotBlank() }
                    ?: "Unknown ISP"

                PublicIpInfo(
                    ip = ip,
                    country = json.optString("country", "Unknown"),
                    countryCode = json.optString("country_code", "--"),
                    regionName = json.optString("region", ""),
                    city = json.optString("city", ""),
                    isp = ispName,
                    dnsOk = dnsOk,
                    dnsLatencyMs = dnsLatencyMs,
                    httpsOk = httpsOk,
                    httpsLatencyMs = httpsLatencyMs,
                    checkedAtLabel = checkedAt
                )
            }.getOrNull()
        }

        internal fun parseIpApiCoJson(
            rawJson: String,
            dnsOk: Boolean,
            dnsLatencyMs: Long,
            httpsOk: Boolean,
            httpsLatencyMs: Long,
            checkedAt: String
        ): PublicIpInfo? {
            return runCatching {
                val json = JSONObject(rawJson)
                if (json.optBoolean("error", false)) return null
                val ip = json.optString("ip").trim()
                if (ip.isBlank()) return null

                val ispName = json.optString("org").takeIf { it.isNotBlank() } ?: "Unknown ISP"

                PublicIpInfo(
                    ip = ip,
                    country = json.optString("country_name", "Unknown"),
                    countryCode = json.optString("country_code", "--"),
                    regionName = json.optString("region", ""),
                    city = json.optString("city", ""),
                    isp = ispName,
                    dnsOk = dnsOk,
                    dnsLatencyMs = dnsLatencyMs,
                    httpsOk = httpsOk,
                    httpsLatencyMs = httpsLatencyMs,
                    checkedAtLabel = checkedAt
                )
            }.getOrNull()
        }
    }
}
