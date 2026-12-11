package com.example.simulator.playstore

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.simulator.model.VirtualAppId
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PlayStoreWebCommand {
    data class LoadUrl(val url: String) : PlayStoreWebCommand
    data object GoBack : PlayStoreWebCommand
    data object GoForward : PlayStoreWebCommand
    data object Reload : PlayStoreWebCommand
}

class PlayStoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlayStoreRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PlayStoreUiState())
    val uiState: StateFlow<PlayStoreUiState> = _uiState.asStateFlow()

    private val _webCommands = MutableSharedFlow<PlayStoreWebCommand>(extraBufferCapacity = 16)
    val webCommands: SharedFlow<PlayStoreWebCommand> = _webCommands.asSharedFlow()

    private var updateAllJob: Job? = null
    private val activeInstallJobs = mutableMapOf<VirtualAppId, Job>()

    init {
        viewModelScope.launch {
            val saved = repository.loadState()
            val pending = PlayStoreCatalog.defaultPendingUpdates
                .filter { it in saved.installedAppIds && it !in saved.updatedAppIds }
                .toSet()
            _uiState.update {
                it.copy(
                    installedAppIds = saved.installedAppIds,
                    updatedAppIds = saved.updatedAppIds,
                    pendingUpdateIds = pending
                )
            }
        }
    }

    fun selectTab(tab: PlayStoreTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                selectedDetailAppId = null,
                statusBanner = null
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: PlayStoreFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun openDetails(appId: VirtualAppId) {
        _uiState.update { it.copy(selectedDetailAppId = appId) }
    }

    fun closeDetails() {
        _uiState.update { it.copy(selectedDetailAppId = null) }
    }

    fun installOrUpdateApp(appId: VirtualAppId) {
        if (_uiState.value.installTasks.containsKey(appId)) return
        val listing = PlayStoreCatalog.byId(appId)
        val isUpdate = appId in _uiState.value.installedAppIds

        val job = viewModelScope.launch {
            try {
                runMultiPhaseInstallSequence(listing = listing, isUpdate = isUpdate, isBatchItem = false)

                lateinit var savedInstalled: Set<VirtualAppId>
                lateinit var savedUpdated: Set<VirtualAppId>
                _uiState.update { state ->
                    val nextInstalled = state.installedAppIds + appId
                    val nextUpdated = if (isUpdate) state.updatedAppIds + appId else state.updatedAppIds
                    val nextPending = state.pendingUpdateIds - appId
                    savedInstalled = nextInstalled
                    savedUpdated = nextUpdated
                    state.copy(
                        installedAppIds = nextInstalled,
                        updatedAppIds = nextUpdated,
                        pendingUpdateIds = nextPending,
                        installTasks = state.installTasks - appId,
                        recentlyCompletedIds = state.recentlyCompletedIds + appId,
                        statusBanner = if (isUpdate) {
                            "${listing.title} updated to v${listing.updatedVersion}"
                        } else {
                            "${listing.title} installed to Pro Edu launcher"
                        }
                    )
                }
                repository.saveState(savedInstalled, savedUpdated)
                scheduleCompletionBadgeClear(appId)
            } finally {
                activeInstallJobs.remove(appId)
                _uiState.update { state ->
                    if (state.installTasks.containsKey(appId)) {
                        state.copy(installTasks = state.installTasks - appId)
                    } else {
                        state
                    }
                }
            }
        }
        activeInstallJobs[appId] = job
    }

    fun cancelInstallOrUpdate(appId: VirtualAppId) {
        val job = activeInstallJobs.remove(appId) ?: return
        job.cancel()
        val listing = PlayStoreCatalog.byId(appId)
        _uiState.update { state ->
            state.copy(
                installTasks = state.installTasks - appId,
                statusBanner = "Cancelled ${listing.title} download"
            )
        }
    }

    fun uninstallApp(appId: VirtualAppId) {
        val listing = PlayStoreCatalog.byId(appId)
        if (!listing.isRemovable) {
            _uiState.update {
                it.copy(statusBanner = "${listing.title} is a core Pro Edu app and cannot be uninstalled.")
            }
            return
        }

        activeInstallJobs.remove(appId)?.cancel()
        lateinit var savedInstalled: Set<VirtualAppId>
        lateinit var savedUpdated: Set<VirtualAppId>
        _uiState.update { state ->
            val nextInstalled = state.installedAppIds - appId
            val nextPending = state.pendingUpdateIds - appId
            savedInstalled = nextInstalled
            savedUpdated = state.updatedAppIds
            state.copy(
                installedAppIds = nextInstalled,
                pendingUpdateIds = nextPending,
                installTasks = state.installTasks - appId,
                recentlyCompletedIds = state.recentlyCompletedIds - appId,
                statusBanner = "${listing.title} removed from launcher"
            )
        }
        viewModelScope.launch {
            repository.saveState(savedInstalled, savedUpdated)
        }
    }

    fun updateAllPending() {
        val current = _uiState.value
        if (current.isUpdatingAll) return
        val toUpdate = current.pendingUpdateIds
            .filter { it in current.installedAppIds && !current.installTasks.containsKey(it) }
        if (toUpdate.isEmpty()) {
            _uiState.update { it.copy(statusBanner = "All Pro Edu apps are up to date") }
            return
        }

        updateAllJob?.cancel()
        updateAllJob = viewModelScope.launch {
            val queuedTasks = toUpdate.associateWith { id ->
                val listing = PlayStoreCatalog.byId(id)
                AppInstallProgress(
                    phase = AppInstallPhase.PENDING,
                    progress = 0f,
                    downloadedMb = 0f,
                    totalMb = listing.sizeMb,
                    speedMbps = 0f,
                    isUpdate = true
                )
            }
            _uiState.update {
                it.copy(
                    isUpdatingAll = true,
                    batchUpdateCompletedCount = 0,
                    batchUpdateTotalCount = toUpdate.size,
                    batchActiveSubProgress = 0f,
                    installTasks = it.installTasks + queuedTasks,
                    statusBanner = "Updating ${toUpdate.size} app(s)..."
                )
            }

            try {
                toUpdate.forEachIndexed { index, appId ->
                    val listing = PlayStoreCatalog.byId(appId)
                    runMultiPhaseInstallSequence(listing = listing, isUpdate = true, isBatchItem = true)
                    _uiState.update { state ->
                        state.copy(
                            updatedAppIds = state.updatedAppIds + appId,
                            pendingUpdateIds = state.pendingUpdateIds - appId,
                            installTasks = state.installTasks - appId,
                            recentlyCompletedIds = state.recentlyCompletedIds + appId,
                            batchUpdateCompletedCount = index + 1,
                            batchActiveSubProgress = 0f
                        )
                    }
                    scheduleCompletionBadgeClear(appId)
                }

                val finalState = _uiState.value
                _uiState.update {
                    it.copy(
                        isUpdatingAll = false,
                        batchUpdateCompletedCount = 0,
                        batchUpdateTotalCount = 0,
                        batchActiveSubProgress = 0f,
                        statusBanner = "Updated ${toUpdate.size} app(s) to latest versions"
                    )
                }
                repository.saveState(finalState.installedAppIds, finalState.updatedAppIds)
            } finally {
                if (_uiState.value.isUpdatingAll) {
                    val activeIds = toUpdate.toSet()
                    _uiState.update { state ->
                        state.copy(
                            isUpdatingAll = false,
                            batchUpdateCompletedCount = 0,
                            batchUpdateTotalCount = 0,
                            batchActiveSubProgress = 0f,
                            installTasks = state.installTasks - activeIds
                        )
                    }
                }
            }
        }
    }

    fun cancelUpdateAll() {
        updateAllJob?.cancel()
        updateAllJob = null
        val snapshot = _uiState.value
        _uiState.update {
            it.copy(
                isUpdatingAll = false,
                batchUpdateCompletedCount = 0,
                batchUpdateTotalCount = 0,
                batchActiveSubProgress = 0f,
                installTasks = emptyMap(),
                statusBanner = "Batch update paused (${snapshot.pendingUpdateIds.size} remaining)"
            )
        }
        viewModelScope.launch {
            repository.saveState(snapshot.installedAppIds, snapshot.updatedAppIds)
        }
    }

    private suspend fun runMultiPhaseInstallSequence(
        listing: PlayStoreListing,
        isUpdate: Boolean,
        isBatchItem: Boolean
    ) {
        val appId = listing.appId
        val totalMb = listing.sizeMb.coerceAtLeast(5)

        // Phase 1: Pending queue handshake
        updateTaskProgress(
            appId = appId,
            task = AppInstallProgress(
                phase = AppInstallPhase.PENDING,
                progress = 0f,
                downloadedMb = 0f,
                totalMb = totalMb,
                speedMbps = 0f,
                isUpdate = isUpdate
            ),
            batchSubProgress = if (isBatchItem) 0.04f else null
        )
        delay(if (isBatchItem) 140L else 240L)

        // Phase 2: Smooth animated download with realistic speed variance
        val frameCount = if (isBatchItem) 14 else 24
        val frameDelayMs = if (isBatchItem) 45L else 55L
        val baseSpeed = (16f + (totalMb % 15)).coerceIn(14f, 32f)

        for (step in 1..frameCount) {
            val linearT = step.toFloat() / frameCount.toFloat()
            // Ease out slightly near the end to feel like chunk completion
            val easedProgress = (1f - (1f - linearT) * (1f - linearT) * 0.45f - (1f - linearT) * 0.55f)
                .coerceIn(0.03f, 1.0f)
            val speedJitter = ((step % 5) - 2) * 1.4f
            val speed = (baseSpeed + speedJitter).coerceAtLeast(8.5f)
            updateTaskProgress(
                appId = appId,
                task = AppInstallProgress(
                    phase = AppInstallPhase.DOWNLOADING,
                    progress = easedProgress,
                    downloadedMb = totalMb * easedProgress,
                    totalMb = totalMb,
                    speedMbps = speed,
                    isUpdate = isUpdate
                ),
                batchSubProgress = if (isBatchItem) 0.05f + easedProgress * 0.75f else null
            )
            delay(frameDelayMs)
        }

        // Phase 3: Package verification
        updateTaskProgress(
            appId = appId,
            task = AppInstallProgress(
                phase = AppInstallPhase.VERIFYING,
                progress = 1f,
                downloadedMb = totalMb.toFloat(),
                totalMb = totalMb,
                speedMbps = 0f,
                isUpdate = isUpdate
            ),
            batchSubProgress = if (isBatchItem) 0.86f else null
        )
        delay(if (isBatchItem) 180L else 300L)

        // Phase 4: Installing APK / patch
        updateTaskProgress(
            appId = appId,
            task = AppInstallProgress(
                phase = AppInstallPhase.INSTALLING,
                progress = 1f,
                downloadedMb = totalMb.toFloat(),
                totalMb = totalMb,
                speedMbps = 0f,
                isUpdate = isUpdate
            ),
            batchSubProgress = if (isBatchItem) 0.96f else null
        )
        delay(if (isBatchItem) 220L else 420L)
    }

    private fun updateTaskProgress(
        appId: VirtualAppId,
        task: AppInstallProgress,
        batchSubProgress: Float?
    ) {
        _uiState.update { state ->
            state.copy(
                installTasks = state.installTasks + (appId to task),
                batchActiveSubProgress = batchSubProgress ?: state.batchActiveSubProgress
            )
        }
    }

    private fun scheduleCompletionBadgeClear(appId: VirtualAppId) {
        viewModelScope.launch {
            delay(2600L)
            _uiState.update { state ->
                if (appId in state.recentlyCompletedIds) {
                    state.copy(recentlyCompletedIds = state.recentlyCompletedIds - appId)
                } else {
                    state
                }
            }
        }
    }

    fun checkForUpdates() {
        val current = _uiState.value
        val available = PlayStoreCatalog.allListings
            .filter {
                it.appId in current.installedAppIds &&
                    it.appId !in current.updatedAppIds &&
                    it.version != it.updatedVersion
            }
            .map { it.appId }
            .toSet()

        _uiState.update {
            it.copy(
                pendingUpdateIds = available,
                statusBanner = if (available.isEmpty()) {
                    "All apps are up to date"
                } else {
                    "${available.size} update(s) ready — tap Update All"
                }
            )
        }
    }

    fun updateWebSearchInput(input: String) {
        _uiState.update { it.copy(webSearchInput = input) }
    }

    fun submitWebSearch() {
        val url = PlayStoreUrlHelper.buildSearchUrl(_uiState.value.webSearchInput)
        navigateWebTo(url)
    }

    fun navigateWebTo(url: String, titleHint: String? = null) {
        if (!PlayStoreUrlHelper.isSafeWebUrl(url)) {
            _uiState.update { it.copy(webError = "Blocked unsafe URL scheme.") }
            return
        }
        _uiState.update {
            it.copy(
                selectedTab = PlayStoreTab.WEB,
                selectedDetailAppId = null,
                webUrl = url,
                webTitle = titleHint ?: PlayStoreUrlHelper.extractHost(url),
                webError = null,
                webLoading = true,
                webProgress = 12,
                statusBanner = null
            )
        }
        _webCommands.tryEmit(PlayStoreWebCommand.LoadUrl(url))
    }

    fun webBack() {
        _webCommands.tryEmit(PlayStoreWebCommand.GoBack)
    }

    fun webForward() {
        _webCommands.tryEmit(PlayStoreWebCommand.GoForward)
    }

    fun webReload() {
        _uiState.update { it.copy(webError = null, webLoading = true) }
        _webCommands.tryEmit(PlayStoreWebCommand.Reload)
    }

    fun onWebProgress(progress: Int) {
        _uiState.update {
            it.copy(
                webProgress = progress,
                webLoading = progress in 1..99
            )
        }
    }

    fun onWebPageStarted(url: String, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update {
            it.copy(
                webUrl = url,
                webLoading = true,
                webError = null,
                webCanGoBack = canGoBack,
                webCanGoForward = canGoForward
            )
        }
    }

    fun onWebPageFinished(url: String, title: String, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update {
            it.copy(
                webUrl = url,
                webTitle = title.ifBlank { PlayStoreUrlHelper.extractHost(url) },
                webLoading = false,
                webProgress = 100,
                webCanGoBack = canGoBack,
                webCanGoForward = canGoForward
            )
        }
    }

    fun onWebError(message: String) {
        _uiState.update {
            it.copy(
                webLoading = false,
                webError = message
            )
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun handleVirtualBack(): Boolean {
        val current = _uiState.value
        if (current.selectedDetailAppId != null) {
            closeDetails()
            return true
        }
        if (current.selectedTab == PlayStoreTab.WEB && current.webCanGoBack) {
            webBack()
            return true
        }
        if (current.selectedTab != PlayStoreTab.STORE) {
            selectTab(PlayStoreTab.STORE)
            return true
        }
        return false
    }
}
