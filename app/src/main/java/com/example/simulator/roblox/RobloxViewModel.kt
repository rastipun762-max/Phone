package com.example.simulator.roblox

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface RobloxWebCommand {
    data class LoadUrl(val url: String) : RobloxWebCommand
    data object GoBack : RobloxWebCommand
    data object GoForward : RobloxWebCommand
    data object Reload : RobloxWebCommand
}

class RobloxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = RobloxRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(RobloxUiState())
    val uiState: StateFlow<RobloxUiState> = _uiState.asStateFlow()

    private val _webCommands = MutableSharedFlow<RobloxWebCommand>(extraBufferCapacity = 16)
    val webCommands: SharedFlow<RobloxWebCommand> = _webCommands.asSharedFlow()

    private var lastPersistedBricks = -1L

    init {
        viewModelScope.launch {
            val saved = repository.loadProgress()
            _uiState.update {
                it.copy(
                    obbyBestScore = saved.obbyBestScore,
                    obbyLastCoins = saved.obbyLastCoins,
                    survivorBestRound = saved.survivorBestRound,
                    towerBestHeight = saved.towerBestHeight,
                    favoriteExperienceIds = saved.favoriteExperienceIds,
                    tycoon = saved.tycoon,
                    bookmarks = saved.bookmarks
                )
            }
            lastPersistedBricks = saved.tycoon.bricks
        }

        viewModelScope.launch {
            var tickCount = 0
            while (isActive) {
                delay(1000L)
                val current = _uiState.value
                val income = current.tycoon.bricksPerSecond()
                if (income > 0L) {
                    val updatedTycoon = current.tycoon.copy(
                        bricks = current.tycoon.bricks + income,
                        lifetimeBricks = current.tycoon.lifetimeBricks + income
                    )
                    _uiState.update { it.copy(tycoon = updatedTycoon) }
                    tickCount++
                    if (tickCount % 5 == 0 && updatedTycoon.bricks != lastPersistedBricks) {
                        lastPersistedBricks = updatedTycoon.bricks
                        repository.saveTycoon(updatedTycoon)
                    }
                }
            }
        }
    }

    fun selectTab(tab: RobloxTab) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                activeArcadeGame = if (tab == RobloxTab.ARCADE) it.activeArcadeGame else null,
                selectedExperienceId = if (tab == RobloxTab.ARCADE) it.selectedExperienceId else null,
                statusNotice = null
            )
        }
    }

    fun updateCatalogSearch(query: String) {
        _uiState.update { it.copy(catalogSearchQuery = query) }
    }

    fun selectCatalogGenre(genre: RobloxCatalogGenre) {
        _uiState.update { it.copy(selectedCatalogGenre = genre) }
    }

    fun toggleFavoritesFilter() {
        _uiState.update { it.copy(showFavoriteExperiencesOnly = !it.showFavoriteExperiencesOnly) }
    }

    fun toggleFavoriteExperience(experienceId: String) {
        val current = _uiState.value.favoriteExperienceIds
        val added = experienceId !in current
        val updated = if (added) current + experienceId else current - experienceId
        val title = RobloxExperienceCatalog.byId(experienceId)?.title ?: "Experience"
        _uiState.update {
            it.copy(
                favoriteExperienceIds = updated,
                statusNotice = if (added) "$title added to favorites" else "$title removed from favorites"
            )
        }
        viewModelScope.launch {
            repository.saveFavoriteExperiences(updated)
        }
    }

    fun openExperience3DViewer(experienceId: String) {
        _uiState.update {
            it.copy(
                selectedTab = RobloxTab.ARCADE,
                activeArcadeGame = null,
                selectedExperienceId = experienceId,
                statusNotice = null
            )
        }
    }

    fun closeExperience3DViewer() {
        _uiState.update { it.copy(selectedExperienceId = null) }
    }

    fun playExperience(experience: RobloxExperienceItem) {
        _uiState.update {
            it.copy(
                selectedTab = RobloxTab.ARCADE,
                selectedExperienceId = null,
                activeArcadeGame = experience.playableGameId,
                statusNotice = null
            )
        }
    }

    fun launchArcadeGame(gameId: ArcadeGameId) {
        _uiState.update {
            it.copy(
                selectedTab = RobloxTab.ARCADE,
                selectedExperienceId = null,
                activeArcadeGame = gameId,
                statusNotice = null
            )
        }
    }

    fun exitArcadeGame() {
        _uiState.update { it.copy(activeArcadeGame = null) }
    }

    fun reportObbyScore(score: Int, coinsCollected: Int) {
        val current = _uiState.value
        val newBest = maxOf(current.obbyBestScore, score)
        val totalCoins = current.obbyLastCoins + coinsCollected
        _uiState.update {
            it.copy(
                obbyBestScore = newBest,
                obbyLastCoins = totalCoins
            )
        }
        viewModelScope.launch {
            repository.saveHighScores(
                obbyBestScore = newBest,
                obbyLastCoins = totalCoins,
                survivorBestRound = _uiState.value.survivorBestRound,
                towerBestHeight = _uiState.value.towerBestHeight
            )
        }
    }

    fun reportSurvivorRound(roundReached: Int) {
        val current = _uiState.value
        val newBest = maxOf(current.survivorBestRound, roundReached)
        if (newBest != current.survivorBestRound) {
            _uiState.update { it.copy(survivorBestRound = newBest) }
            viewModelScope.launch {
                repository.saveHighScores(
                    obbyBestScore = _uiState.value.obbyBestScore,
                    obbyLastCoins = _uiState.value.obbyLastCoins,
                    survivorBestRound = newBest,
                    towerBestHeight = _uiState.value.towerBestHeight
                )
            }
        }
    }

    fun reportTowerHeight(heightMeters: Int) {
        val current = _uiState.value
        val newBest = maxOf(current.towerBestHeight, heightMeters)
        if (newBest != current.towerBestHeight) {
            _uiState.update { it.copy(towerBestHeight = newBest) }
            viewModelScope.launch {
                repository.saveHighScores(
                    obbyBestScore = _uiState.value.obbyBestScore,
                    obbyLastCoins = _uiState.value.obbyLastCoins,
                    survivorBestRound = _uiState.value.survivorBestRound,
                    towerBestHeight = newBest
                )
            }
        }
    }

    fun tapMineBricks() {
        val currentTycoon = _uiState.value.tycoon
        val gain = currentTycoon.bricksPerTap()
        val updated = currentTycoon.copy(
            bricks = currentTycoon.bricks + gain,
            lifetimeBricks = currentTycoon.lifetimeBricks + gain
        )
        _uiState.update { it.copy(tycoon = updated) }
    }

    fun upgradeTycoonTap() {
        val currentTycoon = _uiState.value.tycoon
        val cost = currentTycoon.tapUpgradeCost()
        if (currentTycoon.bricks < cost) return
        val updated = currentTycoon.copy(
            bricks = currentTycoon.bricks - cost,
            tapLevel = currentTycoon.tapLevel + 1
        )
        persistTycoon(updated)
    }

    fun buyTycoonDropper() {
        val currentTycoon = _uiState.value.tycoon
        val cost = currentTycoon.dropperCost()
        if (currentTycoon.bricks < cost) return
        val updated = currentTycoon.copy(
            bricks = currentTycoon.bricks - cost,
            dropperCount = currentTycoon.dropperCount + 1
        )
        persistTycoon(updated)
    }

    fun buyTycoonConveyor() {
        val currentTycoon = _uiState.value.tycoon
        val cost = currentTycoon.conveyorCost()
        if (currentTycoon.bricks < cost) return
        val updated = currentTycoon.copy(
            bricks = currentTycoon.bricks - cost,
            conveyorCount = currentTycoon.conveyorCount + 1
        )
        persistTycoon(updated)
    }

    fun buyTycoonReactor() {
        val currentTycoon = _uiState.value.tycoon
        val cost = currentTycoon.reactorCost()
        if (currentTycoon.bricks < cost) return
        val updated = currentTycoon.copy(
            bricks = currentTycoon.bricks - cost,
            reactorCount = currentTycoon.reactorCount + 1
        )
        persistTycoon(updated)
    }

    fun triggerTycoonRebirth() {
        val currentTycoon = _uiState.value.tycoon
        if (!currentTycoon.canRebirth()) return
        val updated = TycoonState(
            bricks = 0L,
            lifetimeBricks = currentTycoon.lifetimeBricks,
            tapLevel = 1,
            dropperCount = 0,
            conveyorCount = 0,
            reactorCount = 0,
            rebirths = currentTycoon.rebirths + 1
        )
        persistTycoon(updated, notice = "Rebirth #${updated.rebirths} unlocked (${updated.rebirthMultiplier()}x multiplier!)")
    }

    private fun persistTycoon(updated: TycoonState, notice: String? = null) {
        _uiState.update { it.copy(tycoon = updated, statusNotice = notice) }
        lastPersistedBricks = updated.bricks
        viewModelScope.launch {
            repository.saveTycoon(updated)
        }
    }

    fun updatePortalSearchInput(input: String) {
        _uiState.update { it.copy(portalSearchInput = input) }
    }

    fun submitPortalSearch() {
        val url = RobloxUrlHelper.buildSearchUrl(_uiState.value.portalSearchInput)
        navigatePortalTo(url)
    }

    fun navigatePortalTo(url: String, titleHint: String? = null) {
        if (!RobloxUrlHelper.isSafeWebUrl(url)) {
            _uiState.update { it.copy(portalError = "Blocked unsafe URL scheme.") }
            return
        }
        _uiState.update {
            it.copy(
                selectedTab = RobloxTab.DISCOVER,
                activeArcadeGame = null,
                selectedExperienceId = null,
                portalUrl = url,
                portalTitle = titleHint ?: RobloxUrlHelper.extractHost(url),
                portalError = null,
                portalLoading = true,
                portalProgress = 12,
                statusNotice = null
            )
        }
        _webCommands.tryEmit(RobloxWebCommand.LoadUrl(url))
    }

    fun webBack() {
        _webCommands.tryEmit(RobloxWebCommand.GoBack)
    }

    fun webForward() {
        _webCommands.tryEmit(RobloxWebCommand.GoForward)
    }

    fun webReload() {
        _uiState.update { it.copy(portalError = null, portalLoading = true) }
        _webCommands.tryEmit(RobloxWebCommand.Reload)
    }

    fun onWebProgress(progress: Int) {
        _uiState.update {
            it.copy(
                portalProgress = progress,
                portalLoading = progress in 1..99
            )
        }
    }

    fun onWebPageStarted(url: String, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update {
            it.copy(
                portalUrl = url,
                portalLoading = true,
                portalError = null,
                portalCanGoBack = canGoBack,
                portalCanGoForward = canGoForward
            )
        }
    }

    fun onWebPageFinished(url: String, title: String, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update {
            it.copy(
                portalUrl = url,
                portalTitle = title.ifBlank { RobloxUrlHelper.extractHost(url) },
                portalLoading = false,
                portalProgress = 100,
                portalCanGoBack = canGoBack,
                portalCanGoForward = canGoForward
            )
        }
    }

    fun onWebError(message: String) {
        _uiState.update {
            it.copy(
                portalLoading = false,
                portalError = message
            )
        }
    }

    fun toggleBookmarkCurrentPage() {
        val current = _uiState.value
        val existing = current.bookmarks.firstOrNull { it.url.equals(current.portalUrl, ignoreCase = true) }
        val updated = if (existing != null) {
            current.bookmarks.filterNot { it.id == existing.id }
        } else {
            val newBookmark = SavedRobloxBookmark(
                id = "rbm_${System.currentTimeMillis()}",
                title = current.portalTitle.ifBlank { RobloxUrlHelper.extractHost(current.portalUrl) },
                url = current.portalUrl,
                savedAtMillis = System.currentTimeMillis()
            )
            listOf(newBookmark) + current.bookmarks
        }
        val notice = if (existing != null) "Bookmark removed" else "Saved to Roblox bookmarks"
        _uiState.update { it.copy(bookmarks = updated, statusNotice = notice) }
        viewModelScope.launch {
            repository.saveBookmarks(updated)
        }
    }

    fun removeBookmark(id: String) {
        val updated = _uiState.value.bookmarks.filterNot { it.id == id }
        _uiState.update { it.copy(bookmarks = updated) }
        viewModelScope.launch {
            repository.saveBookmarks(updated)
        }
    }

    fun clearStatusNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    fun handleVirtualBack(): Boolean {
        val current = _uiState.value
        if (current.selectedTab == RobloxTab.ARCADE && current.activeArcadeGame != null) {
            exitArcadeGame()
            return true
        }
        if (current.selectedTab == RobloxTab.ARCADE && current.selectedExperienceId != null) {
            closeExperience3DViewer()
            return true
        }
        if (current.selectedTab == RobloxTab.DISCOVER && current.portalCanGoBack) {
            webBack()
            return true
        }
        if (current.selectedTab != RobloxTab.ARCADE) {
            selectTab(RobloxTab.ARCADE)
            return true
        }
        return false
    }
}
