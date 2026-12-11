package com.example.simulator.browser

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

sealed interface BrowserInputResult {
    data class ValidWebUrl(val url: String) : BrowserInputResult
    data class SearchQueryUrl(val query: String, val searchUrl: String) : BrowserInputResult
    data class BlockedScheme(val reason: String) : BrowserInputResult
}

object BrowserUrlHelper {

    private val blockedSchemes = setOf("javascript:", "file:", "content:", "data:", "vbscript:")

    fun resolveInput(rawInput: String): BrowserInputResult {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            return BrowserInputResult.ValidWebUrl("https://www.google.com")
        }

        val lowered = trimmed.lowercase()
        if (blockedSchemes.any { lowered.startsWith(it) }) {
            return BrowserInputResult.BlockedScheme("Unsupported or unsafe URL scheme blocked for security.")
        }

        if (lowered.startsWith("https://") || lowered.startsWith("http://")) {
            return BrowserInputResult.ValidWebUrl(trimmed)
        }

        val looksLikeDomain = !trimmed.contains(" ") &&
            trimmed.contains(".") &&
            !trimmed.startsWith(".") &&
            !trimmed.endsWith(".")

        return if (looksLikeDomain) {
            BrowserInputResult.ValidWebUrl("https://$trimmed")
        } else {
            val encoded = URLEncoder.encode(trimmed, StandardCharsets.UTF_8.name())
            BrowserInputResult.SearchQueryUrl(
                query = trimmed,
                searchUrl = "https://www.google.com/search?q=$encoded"
            )
        }
    }

    fun isHttpsUrl(url: String): Boolean = url.trim().lowercase().startsWith("https://")

    fun isSafeExternalScheme(url: String): Boolean {
        val lowered = url.trim().lowercase()
        return lowered.startsWith("https://") ||
            lowered.startsWith("http://") ||
            lowered.startsWith("mailto:") ||
            lowered.startsWith("tel:")
    }

    fun requiresExternalAuthBrowser(url: String): Boolean {
        val lowered = url.trim().lowercase()
        return lowered.startsWith("https://accounts.google.com/") ||
            lowered.startsWith("https://accounts.youtube.com/")
    }

    fun extractDisplayHost(url: String): String {
        val withoutScheme = url
            .removePrefix("https://")
            .removePrefix("http://")
            .substringBefore("/")
            .substringBefore("?")
        return withoutScheme.ifBlank { url }
    }
}
