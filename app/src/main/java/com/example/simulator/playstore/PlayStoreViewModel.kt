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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface PlayStoreWebCommand {
    data class LoadUrl(val url: String) : PlayStoreWebCommand
    data object GoBack : PlayStoreWebCommand
    data object GoForward : PlayStoreWebCommand
    data object Reload : PlayStoreWebCommand
}

data class PlayStoreUpdateNotice(
    val title: String,
    val body: String
)

class PlayStoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlayStoreRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(PlayStoreUiState())
    val uiState: StateFlow<PlayStoreUiState> = _uiState.asStateFlow()

    private val _webCommands = MutableSharedFlow<PlayStoreWebCommand>(extraBufferCapacity = 16)
    val webCommands: SharedFlow<PlayStoreWebCommand> = _webCommands.asSharedFlow()

    private val _updateNotices = MutableSharedFlow<PlayStoreUpdateNotice>(extraBufferCapacity = 8)
    val updateNotices: SharedFlow<PlayStoreUpdateNotice> = _updateNotices.asSharedFlow()

    private var updateAllJob: Job? = null
    private var checkUpdatesJob: Job? = null
    private var playStoreSelfUpdateJob: Job? = null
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
                    pendingUpdateIds = pending,
                    updateWave = saved.updateWave,
                    autoUpdatePolicy = saved.autoUpdatePolicy,
                    playStoreBuildVersion = saved.playStoreBuildVersion,
                    playStoreHasSelfUpdate = VirtualAppId.PLAY_STORE in pending
                )
            }
        }
    }

    private fun currentTimeShort(): String =
        SimpleDateFormat("h:mm a", Locale.US).format(Date())

    private fun persistSnapshot(state: PlayStoreUiState) {
        viewModelScope.launch {
            repository.saveState(
                installedAppIds = state.installedAppIds,
                updatedAppIds = state.updatedAppIds,
                updateWave = state.updateWave,
                autoUpdatePolicy = state.autoUpdatePolicy,
                playStoreBuildVersion = state.playStoreBuildVersion
            )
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

    fun setAutoUpdatePolicy(policy: AutoUpdatePolicy) {
        var snapshot: PlayStoreUiState? = null
        _uiState.update { state ->
            val updated = state.copy(
                autoUpdatePolicy = policy,
                statusBanner = "Auto-update set to: ${policy.label}"
            )
            snapshot = updated
            updated
        }
        snapshot?.let(::persistSnapshot)
    }

    fun clearUpdateHistory() {
        _uiState.update {
            it.copy(
                updateHistory = emptyList(),
                statusBanner = "Cleared update history"
            )
        }
    }

    fun updatePlayStoreApp() {
        val current = _uiState.value
        if (current.isUpdatingPlayStore || !current.playStoreHasSelfUpdate) return

        playStoreSelfUpdateJob?.cancel()
        playStoreSelfUpdateJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isUpdatingPlayStore = true,
                    statusBanner = "Updating Google Play Store services..."
                )
            }
            delay(1100L)
            val nextVersion = PlayStoreVersionHelper.versionForWave(current.playStoreBuildVersion, 1)
            val record = UpdateHistoryRecord(
                appId = VirtualAppId.PLAY_STORE,
                appTitle = "Google Play Store",
                fromVersion = current.playStoreBuildVersion,
                toVersion = nextVersion,
                sizeMb = 28,
                updatedAtLabel = currentTimeShort()
            )
            var snapshot: PlayStoreUiState? = null
            _uiState.update { state ->
                val updated = state.copy(
                    playStoreBuildVersion = nextVersion,
                    playStoreHasSelfUpdate = false,
                    isUpdatingPlayStore = false,
                    updatedAppIds = state.updatedAppIds + VirtualAppId.PLAY_STORE,
                    pendingUpdateIds = state.pendingUpdateIds - VirtualAppId.PLAY_STORE,
                    updateHistory = (listOf(record) + state.updateHistory).take(25),
                    statusBanner = "Google Play Store updated to v$nextVersion"
                )
                snapshot = updated
                updated
            }
            snapshot?.let(::persistSnapshot)
            _updateNotices.tryEmit(
                PlayStoreUpdateNotice(
                    title = "Play Store Updated",
                    body = "Google Play Store is now running v$nextVersion with faster delta updates."
                )
            )
        }
    }

    fun installOrUpdateApp(appId: VirtualAppId) {
        if (_uiState.value.installTasks.containsKey(appId)) return
        val listing = PlayStoreCatalog.byId(appId)
        val initialState = _uiState.value
        val isUpdate = appId in initialState.installedAppIds
        val fromVer = initialState.currentVersionOf(listing)
        val toVer = initialState.targetUpdateVersionOf(listing)

        val job = viewModelScope.launch {
            try {
                runMultiPhaseInstallSequence(listing = listing, isUpdate = isUpdate, isBatchItem = false)

                var snapshot: PlayStoreUiState? = null
                _uiState.update { state ->
                    val nextInstalled = state.installedAppIds + appId
                    val nextUpdated = if (isUpdate) state.updatedAppIds + appId else state.updatedAppIds
                    val nextPending = state.pendingUpdateIds - appId
                    val isSelfUpdate = isUpdate && appId == VirtualAppId.PLAY_STORE
                    val nextHistory = if (isUpdate) {
                        val rec = UpdateHistoryRecord(
                            appId = appId,
                            appTitle = listing.title,
                            fromVersion = fromVer,
                            toVersion = toVer,
                            sizeMb = listing.sizeMb,
                            updatedAtLabel = currentTimeShort()
                        )
                        (listOf(rec) + state.updateHistory).take(25)
                    } else {
                        state.updateHistory
                    }
                    val nextState = state.copy(
                        installedAppIds = nextInstalled,
                        updatedAppIds = nextUpdated,
                        pendingUpdateIds = nextPending,
                        installTasks = state.installTasks - appId,
                        recentlyCompletedIds = state.recentlyCompletedIds + appId,
                        playStoreBuildVersion = if (isSelfUpdate) toVer else state.playStoreBuildVersion,
                        playStoreHasSelfUpdate = if (isSelfUpdate) false else state.playStoreHasSelfUpdate,
                        updateHistory = nextHistory,
                        statusBanner = if (isUpdate) {
                            "${listing.title} updated to v$toVer"
                        } else {
                            "${listing.title} installed to Pro Edu launcher"
                        }
                    )
                    snapshot = nextState
                    nextState
                }
                snapshot?.let {
                    repository.saveState(
                        installedAppIds = it.installedAppIds,
                        updatedAppIds = it.updatedAppIds,
                        updateWave = it.updateWave,
                        autoUpdatePolicy = it.autoUpdatePolicy,
                        playStoreBuildVersion = it.playStoreBuildVersion
                    )
                }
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
        var snapshot: PlayStoreUiState? = null
        _uiState.update { state ->
            val nextInstalled = state.installedAppIds - appId
            val nextPending = state.pendingUpdateIds - appId
            val nextState = state.copy(
                installedAppIds = nextInstalled,
                pendingUpdateIds = nextPending,
                installTasks = state.installTasks - appId,
                recentlyCompletedIds = state.recentlyCompletedIds - appId,
                statusBanner = "${listing.title} removed from launcher"
            )
            snapshot = nextState
            nextState
        }
        snapshot?.let(::persistSnapshot)
    }

    fun updateAllPending() {
        val current = _uiState.value
        if (current.isUpdatingAll) return
        val toUpdate = PlayStoreCatalog.allListings
            .map { it.appId }
            .filter {
                it in current.pendingUpdateIds &&
                    it in current.installedAppIds &&
                    !current.installTasks.containsKey(it)
            }
        if (toUpdate.isEmpty()) {
            if (current.playStoreHasSelfUpdate) {
                updatePlayStoreApp()
            } else {
                _uiState.update { it.copy(statusBanner = "All Pro Edu apps are up to date") }
            }
            return
        }

        val totalBatchMb = toUpdate.sumOf { PlayStoreCatalog.byId(it).sizeMb }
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
                    batchActiveAppTitle = PlayStoreCatalog.byId(toUpdate.first()).title,
                    batchTotalMb = totalBatchMb,
                    batchCompletedMb = 0,
                    installTasks = it.installTasks + queuedTasks,
                    statusBanner = "Updating all ${toUpdate.size} apps ($totalBatchMb MB)..."
                )
            }

            try {
                var completedMbAccum = 0
                toUpdate.forEachIndexed { index, appId ->
                    val listing = PlayStoreCatalog.byId(appId)
                    val preState = _uiState.value
                    val fromVer = preState.currentVersionOf(listing)
                    val toVer = preState.targetUpdateVersionOf(listing)

                    _uiState.update { it.copy(batchActiveAppTitle = listing.title) }
                    runMultiPhaseInstallSequence(listing = listing, isUpdate = true, isBatchItem = true)
                    completedMbAccum += listing.sizeMb

                    val record = UpdateHistoryRecord(
                        appId = appId,
                        appTitle = listing.title,
                        fromVersion = fromVer,
                        toVersion = toVer,
                        sizeMb = listing.sizeMb,
                        updatedAtLabel = currentTimeShort()
                    )

                    _uiState.update { state ->
                        val isPlayStoreApp = appId == VirtualAppId.PLAY_STORE
                        state.copy(
                            updatedAppIds = state.updatedAppIds + appId,
                            pendingUpdateIds = state.pendingUpdateIds - appId,
                            installTasks = state.installTasks - appId,
                            recentlyCompletedIds = state.recentlyCompletedIds + appId,
                            playStoreBuildVersion = if (isPlayStoreApp) toVer else state.playStoreBuildVersion,
                            playStoreHasSelfUpdate = if (isPlayStoreApp) false else state.playStoreHasSelfUpdate,
                            updateHistory = (listOf(record) + state.updateHistory).take(25),
                            batchUpdateCompletedCount = index + 1,
                            batchCompletedMb = completedMbAccum,
                            batchActiveSubProgress = 0f
                        )
                    }
                    scheduleCompletionBadgeClear(appId)
                }

                // Also apply Play Store self-update if somehow still pending
                val preFinal = _uiState.value
                val selfUpdatedVersion = if (preFinal.playStoreHasSelfUpdate) {
                    PlayStoreVersionHelper.versionForWave(preFinal.playStoreBuildVersion, 1)
                } else {
                    preFinal.playStoreBuildVersion
                }

                var finalSnapshot: PlayStoreUiState? = null
                _uiState.update { state ->
                    val nextHistory = if (state.playStoreHasSelfUpdate) {
                        val selfRec = UpdateHistoryRecord(
                            appId = VirtualAppId.PLAY_STORE,
                            appTitle = "Google Play Store",
                            fromVersion = state.playStoreBuildVersion,
                            toVersion = selfUpdatedVersion,
                            sizeMb = 28,
                            updatedAtLabel = currentTimeShort()
                        )
                        (listOf(selfRec) + state.updateHistory).take(25)
                    } else {
                        state.updateHistory
                    }
                    val next = state.copy(
                        isUpdatingAll = false,
                        batchUpdateCompletedCount = 0,
                        batchUpdateTotalCount = 0,
                        batchActiveSubProgress = 0f,
                        batchActiveAppTitle = null,
                        batchTotalMb = 0,
                        batchCompletedMb = 0,
                        playStoreBuildVersion = selfUpdatedVersion,
                        playStoreHasSelfUpdate = false,
                        updateHistory = nextHistory,
                        lastCheckedLabel = "Updated at ${currentTimeShort()}",
                        statusBanner = "All ${toUpdate.size} apps updated to latest versions"
                    )
                    finalSnapshot = next
                    next
                }
                finalSnapshot?.let {
                    repository.saveState(
                        installedAppIds = it.installedAppIds,
                        updatedAppIds = it.updatedAppIds,
                        updateWave = it.updateWave,
                        autoUpdatePolicy = it.autoUpdatePolicy,
                        playStoreBuildVersion = it.playStoreBuildVersion
                    )
                }
                _updateNotices.tryEmit(
                    PlayStoreUpdateNotice(
                        title = "${toUpdate.size} apps updated",
                        body = "Play Store finished updating all ${toUpdate.size} apps ($totalBatchMb MB total)."
                    )
                )
            } finally {
                if (_uiState.value.isUpdatingAll) {
                    val activeIds = toUpdate.toSet()
                    _uiState.update { state ->
                        state.copy(
                            isUpdatingAll = false,
                            batchUpdateCompletedCount = 0,
                            batchUpdateTotalCount = 0,
                            batchActiveSubProgress = 0f,
                            batchActiveAppTitle = null,
                            batchTotalMb = 0,
                            batchCompletedMb = 0,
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
                batchActiveAppTitle = null,
                batchTotalMb = 0,
                batchCompletedMb = 0,
                installTasks = emptyMap(),
                statusBanner = "Update All paused (${snapshot.pendingUpdateIds.size} remaining)"
            )
        }
        persistSnapshot(snapshot)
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
        delay(if (isBatchItem) 60L else 220L)

        // Phase 2: Smooth animated download with realistic speed variance
        val frameCount = if (isBatchItem) 8 else 22
        val frameDelayMs = if (isBatchItem) 28L else 52L
        val baseSpeed = (18f + (totalMb % 16)).coerceIn(15f, 34f)

        for (step in 1..frameCount) {
            val linearT = step.toFloat() / frameCount.toFloat()
            val easedProgress = (1f - (1f - linearT) * (1f - linearT) * 0.45f - (1f - linearT) * 0.55f)
                .coerceIn(0.03f, 1.0f)
            val speedJitter = ((step % 5) - 2) * 1.4f
            val speed = (baseSpeed + speedJitter).coerceAtLeast(9.0f)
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
        delay(if (isBatchItem) 70L else 260L)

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
        delay(if (isBatchItem) 90L else 360L)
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
            delay(2800L)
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
        if (current.isUpdatingAll || current.isCheckingForUpdates) return

        checkUpdatesJob?.cancel()
        checkUpdatesJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCheckingForUpdates = true,
                    statusBanner = "Checking Google Play for app updates..."
                )
            }
            delay(650L)

            val nowState = _uiState.value
            val remainingInCurrentWave = PlayStoreCatalog.allListings
                .filter {
                    it.appId in nowState.installedAppIds &&
                        it.appId !in nowState.updatedAppIds &&
                        it.version != it.updatedVersion
                }
                .map { it.appId }
                .toSet()

            val checkedLabel = "Checked ${currentTimeShort()}"
            if (remainingInCurrentWave.isNotEmpty()) {
                val totalMb = remainingInCurrentWave.sumOf { PlayStoreCatalog.byId(it).sizeMb }
                _uiState.update {
                    it.copy(
                        isCheckingForUpdates = false,
                        lastCheckedLabel = checkedLabel,
                        pendingUpdateIds = remainingInCurrentWave,
                        statusBanner = "${remainingInCurrentWave.size} updates ready ($totalMb MB) — tap Update All"
                    )
                }
            } else {
                // Roll to next release wave so users can always fetch & install fresh updates
                val nextWave = nowState.updateWave + 1
                val freshReleaseApps = PlayStoreCatalog.allListings
                    .filter {
                        it.appId in nowState.installedAppIds &&
                            it.version != it.updatedVersion
                    }
                    .map { it.appId }
                    .toSet()
                val totalMb = freshReleaseApps.sumOf { PlayStoreCatalog.byId(it).sizeMb }
                var snapshot: PlayStoreUiState? = null
                _uiState.update { state ->
                    val next = state.copy(
                        isCheckingForUpdates = false,
                        lastCheckedLabel = checkedLabel,
                        updateWave = nextWave,
                        updatedAppIds = emptySet(),
                        pendingUpdateIds = freshReleaseApps,
                        playStoreHasSelfUpdate = true,
                        statusBanner = "Found ${freshReleaseApps.size} new updates ($totalMb MB) — tap Update All"
                    )
                    snapshot = next
                    next
                }
                snapshot?.let(::persistSnapshot)
            }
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
