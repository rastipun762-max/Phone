package com.example.simulator.browser

import java.util.UUID

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "https://www.google.com",
    val title: String = "Google",
    val isPrivate: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isSecureHttps: Boolean = true,
    val errorMessage: String? = null,
    val reloadTrigger: Int = 0,
    val navigateTrigger: Int = 0
)

data class BrowserBookmark(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class BrowserHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val url: String,
    val visitedAtMillis: Long = System.currentTimeMillis()
)

enum class BrowserPanel {
    WEBVIEW,
    TABS,
    BOOKMARKS,
    HISTORY,
    SECURITY_INFO
}

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab()),
    val activeTabId: String = "",
    val addressInput: String = "https://www.google.com",
    val bookmarks: List<BrowserBookmark> = emptyList(),
    val history: List<BrowserHistoryEntry> = emptyList(),
    val activePanel: BrowserPanel = BrowserPanel.WEBVIEW,
    val statusBanner: String? = null
) {
    val activeTab: BrowserTab
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
}
