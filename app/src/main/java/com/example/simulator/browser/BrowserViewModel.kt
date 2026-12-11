package com.example.simulator.browser

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface BrowserCommand {
    data class LoadUrl(val tabId: String, val url: String) : BrowserCommand
    data class GoBack(val tabId: String) : BrowserCommand
    data class GoForward(val tabId: String) : BrowserCommand
    data class Reload(val tabId: String) : BrowserCommand
    data class StopLoading(val tabId: String) : BrowserCommand
    data class DestroyTabWebView(val tabId: String, val wasPrivate: Boolean) : BrowserCommand
}

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BrowserRepository(application)

    private val initialTab = BrowserTab()
    private val _uiState = MutableStateFlow(
        BrowserUiState(
            tabs = listOf(initialTab),
            activeTabId = initialTab.id,
            addressInput = initialTab.url
        )
    )
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<BrowserCommand>(extraBufferCapacity = 16)
    val commands: SharedFlow<BrowserCommand> = _commands.asSharedFlow()

    init {
        viewModelScope.launch {
            val savedBookmarks = repository.bookmarksFlow.first()
            val savedHistory = repository.historyFlow.first()
            _uiState.update { state ->
                state.copy(
                    bookmarks = savedBookmarks,
                    history = savedHistory
                )
            }
        }
    }

    fun updateAddressInput(text: String) {
        _uiState.update { it.copy(addressInput = text, statusBanner = null) }
    }

    fun submitAddress() {
        val current = _uiState.value
        val activeTab = current.activeTab
        when (val resolved = BrowserUrlHelper.resolveInput(current.addressInput)) {
            is BrowserInputResult.BlockedScheme -> {
                _uiState.update { it.copy(statusBanner = resolved.reason) }
            }
            is BrowserInputResult.ValidWebUrl -> {
                navigateActiveTab(resolved.url)
            }
            is BrowserInputResult.SearchQueryUrl -> {
                navigateActiveTab(resolved.searchUrl)
            }
        }
        _uiState.update { it.copy(activePanel = BrowserPanel.WEBVIEW) }
    }

    fun navigateActiveTab(url: String) {
        val activeTab = _uiState.value.activeTab
        val isHttps = BrowserUrlHelper.isHttpsUrl(url)
        _uiState.update { state ->
            val updatedTabs = state.tabs.map { tab ->
                if (tab.id == activeTab.id) {
                    tab.copy(
                        url = url,
                        isSecureHttps = isHttps,
                        errorMessage = null,
                        navigateTrigger = tab.navigateTrigger + 1
                    )
                } else {
                    tab
                }
            }
            state.copy(
                tabs = updatedTabs,
                addressInput = url,
                activePanel = BrowserPanel.WEBVIEW,
                statusBanner = null
            )
        }
        _commands.tryEmit(BrowserCommand.LoadUrl(activeTab.id, url))
    }

    fun openNewTab(url: String = "https://www.google.com", isPrivate: Boolean = false) {
        val newTab = BrowserTab(
            url = url,
            title = if (isPrivate) "Private Tab" else BrowserUrlHelper.extractDisplayHost(url),
            isPrivate = isPrivate,
            isSecureHttps = BrowserUrlHelper.isHttpsUrl(url)
        )
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs + newTab,
                activeTabId = newTab.id,
                addressInput = url,
                activePanel = BrowserPanel.WEBVIEW,
                statusBanner = if (isPrivate) "Private tab opened — history is not recorded." else null
            )
        }
    }

    fun selectTab(tabId: String) {
        _uiState.update { state ->
            val target = state.tabs.firstOrNull { it.id == tabId } ?: return@update state
            state.copy(
                activeTabId = target.id,
                addressInput = target.url,
                activePanel = BrowserPanel.WEBVIEW,
                statusBanner = null
            )
        }
    }

    fun closeTab(tabId: String) {
        val current = _uiState.value
        val closingTab = current.tabs.firstOrNull { it.id == tabId } ?: return
        _commands.tryEmit(BrowserCommand.DestroyTabWebView(tabId, closingTab.isPrivate))

        val remaining = current.tabs.filterNot { it.id == tabId }
        if (remaining.isEmpty()) {
            val replacement = BrowserTab()
            _uiState.update {
                it.copy(
                    tabs = listOf(replacement),
                    activeTabId = replacement.id,
                    addressInput = replacement.url,
                    activePanel = BrowserPanel.WEBVIEW
                )
            }
        } else {
            val nextActive = if (current.activeTabId == tabId) remaining.last() else current.activeTab
            _uiState.update {
                it.copy(
                    tabs = remaining,
                    activeTabId = nextActive.id,
                    addressInput = nextActive.url
                )
            }
        }
    }

    fun closeAllPrivateTabs() {
        val current = _uiState.value
        val privateTabs = current.tabs.filter { it.isPrivate }
        privateTabs.forEach { tab ->
            _commands.tryEmit(BrowserCommand.DestroyTabWebView(tab.id, wasPrivate = true))
        }
        val standardTabs = current.tabs.filterNot { it.isPrivate }
        if (standardTabs.isEmpty()) {
            val replacement = BrowserTab()
            _uiState.update {
                it.copy(
                    tabs = listOf(replacement),
                    activeTabId = replacement.id,
                    addressInput = replacement.url,
                    activePanel = BrowserPanel.WEBVIEW,
                    statusBanner = "Private tabs closed & session data cleared."
                )
            }
        } else {
            val nextActive = if (current.activeTab.isPrivate) standardTabs.last() else current.activeTab
            _uiState.update {
                it.copy(
                    tabs = standardTabs,
                    activeTabId = nextActive.id,
                    addressInput = nextActive.url,
                    statusBanner = "Private tabs closed & session data cleared."
                )
            }
        }
    }

    fun setPanel(panel: BrowserPanel) {
        _uiState.update { it.copy(activePanel = panel) }
    }

    fun goBackInActiveTab() {
        val active = _uiState.value.activeTab
        if (active.canGoBack) {
            _commands.tryEmit(BrowserCommand.GoBack(active.id))
        }
    }

    fun goForwardInActiveTab() {
        val active = _uiState.value.activeTab
        if (active.canGoForward) {
            _commands.tryEmit(BrowserCommand.GoForward(active.id))
        }
    }

    fun reloadOrStopActiveTab() {
        val active = _uiState.value.activeTab
        if (active.isLoading) {
            _commands.tryEmit(BrowserCommand.StopLoading(active.id))
        } else {
            _commands.tryEmit(BrowserCommand.Reload(active.id))
        }
    }

    fun toggleBookmarkCurrentPage() {
        val current = _uiState.value
        val active = current.activeTab
        val existing = current.bookmarks.firstOrNull { it.url.equals(active.url, ignoreCase = true) }
        val updatedBookmarks = if (existing != null) {
            current.bookmarks.filterNot { it.id == existing.id }
        } else {
            val cleanTitle = active.title.ifBlank { BrowserUrlHelper.extractDisplayHost(active.url) }
            listOf(BrowserBookmark(title = cleanTitle, url = active.url)) + current.bookmarks
        }
        _uiState.update {
            it.copy(
                bookmarks = updatedBookmarks,
                statusBanner = if (existing != null) "Bookmark removed" else "Bookmarked ${active.title}"
            )
        }
        viewModelScope.launch {
            repository.saveBookmarks(updatedBookmarks)
        }
    }

    fun deleteBookmark(id: String) {
        val updated = _uiState.value.bookmarks.filterNot { it.id == id }
        _uiState.update { it.copy(bookmarks = updated) }
        viewModelScope.launch {
            repository.saveBookmarks(updated)
        }
    }

    fun clearHistory() {
        _uiState.update {
            it.copy(
                history = emptyList(),
                statusBanner = "Browsing history cleared"
            )
        }
        viewModelScope.launch {
            repository.saveHistory(emptyList())
        }
    }

    fun onWebPageProgress(tabId: String, progress: Int) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            progress = progress.coerceIn(0, 100),
                            isLoading = progress in 1..99
                        )
                    } else tab
                }
            )
        }
    }

    fun onWebPageTitle(tabId: String, title: String) {
        if (title.isBlank()) return
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) tab.copy(title = title) else tab
                }
            )
        }
    }

    fun onWebPageStarted(tabId: String, url: String, canGoBack: Boolean, canGoForward: Boolean) {
        val isHttps = BrowserUrlHelper.isHttpsUrl(url)
        _uiState.update { state ->
            val updatedTabs = state.tabs.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = url,
                        isLoading = true,
                        progress = 15,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        isSecureHttps = isHttps,
                        errorMessage = null
                    )
                } else tab
            }
            val shouldSyncAddress = state.activeTabId == tabId
            state.copy(
                tabs = updatedTabs,
                addressInput = if (shouldSyncAddress) url else state.addressInput
            )
        }
    }

    fun onWebPageFinished(
        tabId: String,
        url: String,
        title: String,
        canGoBack: Boolean,
        canGoForward: Boolean
    ) {
        val isHttps = BrowserUrlHelper.isHttpsUrl(url)
        var shouldPersistHistory = false
        var updatedHistory: List<BrowserHistoryEntry> = emptyList()

        _uiState.update { state ->
            val targetTab = state.tabs.firstOrNull { it.id == tabId }
            val resolvedTitle = title.ifBlank { BrowserUrlHelper.extractDisplayHost(url) }
            val updatedTabs = state.tabs.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = url,
                        title = resolvedTitle,
                        isLoading = false,
                        progress = 100,
                        canGoBack = canGoBack,
                        canGoForward = canGoForward,
                        isSecureHttps = isHttps
                    )
                } else tab
            }

            if (targetTab != null && !targetTab.isPrivate && !url.startsWith("about:")) {
                val top = state.history.firstOrNull()
                if (top?.url != url) {
                    shouldPersistHistory = true
                    updatedHistory = listOf(
                        BrowserHistoryEntry(title = resolvedTitle, url = url)
                    ) + state.history.take(99)
                } else {
                    updatedHistory = state.history
                }
            } else {
                updatedHistory = state.history
            }

            val shouldSyncAddress = state.activeTabId == tabId
            state.copy(
                tabs = updatedTabs,
                addressInput = if (shouldSyncAddress) url else state.addressInput,
                history = updatedHistory
            )
        }

        if (shouldPersistHistory) {
            viewModelScope.launch {
                repository.saveHistory(updatedHistory)
            }
        }
    }

    fun onWebPageError(tabId: String, message: String) {
        _uiState.update { state ->
            state.copy(
                tabs = state.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(
                            isLoading = false,
                            errorMessage = message
                        )
                    } else tab
                }
            )
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun handleVirtualBack(): Boolean {
        val state = _uiState.value
        if (state.activePanel != BrowserPanel.WEBVIEW) {
            _uiState.update { it.copy(activePanel = BrowserPanel.WEBVIEW) }
            return true
        }
        val active = state.activeTab
        if (active.canGoBack) {
            _commands.tryEmit(BrowserCommand.GoBack(active.id))
            return true
        }
        return false
    }
}
