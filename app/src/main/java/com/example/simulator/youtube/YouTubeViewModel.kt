package com.example.simulator.youtube

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import org.json.JSONArray

private val Context.youtubeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pro_edu_youtube_prefs"
)

sealed interface YouTubeWebCommand {
    data class LoadUrl(val url: String) : YouTubeWebCommand
    data object GoBack : YouTubeWebCommand
    data object Reload : YouTubeWebCommand
}

class YouTubeViewModel(application: Application) : AndroidViewModel(application) {

    private val apiClient = YouTubeApiClient()
    private val dataStore = application.applicationContext.youtubeDataStore
    private val searchHistoryKey = stringPreferencesKey("yt_search_history_json")

    private val hasApiKey = apiClient.isApiKeyConfigured()

    private val _uiState = MutableStateFlow(
        YouTubeUiState(
            mode = if (hasApiKey) YouTubeMode.NATIVE_API else YouTubeMode.MOBILE_WEB,
            isApiKeyConfigured = hasApiKey,
            feedState = if (hasApiKey) YouTubeFeedState.Loading else YouTubeFeedState.NeedsApiKey(
                "Add YOUTUBE_API_KEY in AI Studio Secrets for native API feed & search cards, or browse YouTube Mobile Web directly."
            ),
            showApiSetupBanner = !hasApiKey
        )
    )
    val uiState: StateFlow<YouTubeUiState> = _uiState.asStateFlow()

    private val _webCommands = MutableSharedFlow<YouTubeWebCommand>(extraBufferCapacity = 16)
    val webCommands: SharedFlow<YouTubeWebCommand> = _webCommands.asSharedFlow()

    init {
        viewModelScope.launch {
            val savedHistory = loadSearchHistory()
            _uiState.update { it.copy(searchHistory = savedHistory) }
            if (hasApiKey) {
                loadHomeRecommendations(YouTubeCategory.ALL)
            }
        }
    }

    fun switchMode(mode: YouTubeMode) {
        _uiState.update {
            it.copy(
                mode = mode,
                selectedVideo = null
            )
        }
        if (mode == YouTubeMode.NATIVE_API && _uiState.value.feedState !is YouTubeFeedState.Success) {
            loadHomeRecommendations(_uiState.value.selectedCategory)
        }
    }

    fun dismissSetupBanner() {
        _uiState.update { it.copy(showApiSetupBanner = false) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: YouTubeCategory) {
        _uiState.update {
            it.copy(
                selectedCategory = category,
                activeSearchTerm = null,
                selectedVideo = null
            )
        }
        if (_uiState.value.mode == YouTubeMode.NATIVE_API) {
            loadHomeRecommendations(category)
        } else {
            val targetUrl = when (category) {
                YouTubeCategory.ALL -> "https://m.youtube.com"
                YouTubeCategory.MUSIC -> "https://m.youtube.com/channel/UC-9-kyTW8ZkZNDHQJ6FgpwQ"
                YouTubeCategory.GAMING -> "https://m.youtube.com/gaming"
                YouTubeCategory.NEWS -> "https://m.youtube.com/news"
                YouTubeCategory.SPORTS -> "https://m.youtube.com/sports"
                YouTubeCategory.TECH -> "https://m.youtube.com/results?search_query=technology"
            }
            navigateWeb(targetUrl)
        }
    }

    fun submitSearch(explicitQuery: String? = null) {
        val q = (explicitQuery ?: _uiState.value.searchQuery).trim()
        if (q.isEmpty()) {
            _uiState.update { it.copy(activeSearchTerm = null) }
            if (_uiState.value.mode == YouTubeMode.NATIVE_API) {
                loadHomeRecommendations(_uiState.value.selectedCategory)
            } else {
                navigateWeb("https://m.youtube.com")
            }
            return
        }

        val updatedHistory = (listOf(q) + _uiState.value.searchHistory.filterNot {
            it.equals(q, ignoreCase = true)
        }).take(10)

        _uiState.update {
            it.copy(
                searchQuery = q,
                activeSearchTerm = q,
                searchHistory = updatedHistory,
                selectedVideo = null
            )
        }

        viewModelScope.launch {
            saveSearchHistory(updatedHistory)
        }

        if (_uiState.value.mode == YouTubeMode.NATIVE_API) {
            performApiSearch(q)
        } else {
            navigateWeb(YouTubeFormatter.buildWebSearchUrl(q))
        }
    }

    fun refreshFeed() {
        val current = _uiState.value
        if (current.mode == YouTubeMode.NATIVE_API) {
            val query = current.activeSearchTerm
            if (!query.isNullOrBlank()) {
                performApiSearch(query)
            } else {
                loadHomeRecommendations(current.selectedCategory)
            }
        } else {
            _webCommands.tryEmit(YouTubeWebCommand.Reload)
        }
    }

    fun openVideo(video: YouTubeVideoItem) {
        _uiState.update { state ->
            val updatedWatch = (listOf(video) + state.watchHistory.filterNot { it.videoId == video.videoId }).take(15)
            state.copy(
                selectedVideo = video,
                watchHistory = updatedWatch,
                useWebFallbackPlayerForSelected = false
            )
        }
    }

    fun closeVideoPlayer() {
        _uiState.update { it.copy(selectedVideo = null, useWebFallbackPlayerForSelected = false) }
    }

    fun switchSelectedVideoToWebFallback() {
        _uiState.update { it.copy(useWebFallbackPlayerForSelected = true) }
    }

    fun navigateWeb(url: String) {
        _uiState.update { it.copy(webUrl = url, webError = null) }
        _webCommands.tryEmit(YouTubeWebCommand.LoadUrl(url))
    }

    fun onWebProgress(progress: Int) {
        _uiState.update {
            it.copy(
                webProgress = progress.coerceIn(0, 100),
                webIsLoading = progress in 1..99
            )
        }
    }

    fun onWebPageUpdated(url: String, title: String, canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                webUrl = url,
                webTitle = title.ifBlank { "YouTube" },
                webCanGoBack = canGoBack,
                webError = null
            )
        }
    }

    fun onWebError(message: String) {
        _uiState.update {
            it.copy(
                webIsLoading = false,
                webError = message
            )
        }
    }

    fun handleVirtualBack(): Boolean {
        val state = _uiState.value
        if (state.selectedVideo != null) {
            closeVideoPlayer()
            return true
        }
        if (state.mode == YouTubeMode.MOBILE_WEB && state.webCanGoBack) {
            _webCommands.tryEmit(YouTubeWebCommand.GoBack)
            return true
        }
        if (state.activeSearchTerm != null) {
            _uiState.update { it.copy(activeSearchTerm = null, searchQuery = "") }
            if (state.mode == YouTubeMode.NATIVE_API) {
                loadHomeRecommendations(state.selectedCategory)
            }
            return true
        }
        return false
    }

    private fun loadHomeRecommendations(category: YouTubeCategory) {
        _uiState.update { it.copy(feedState = YouTubeFeedState.Loading) }
        viewModelScope.launch {
            when (val res = apiClient.fetchHomeRecommendations(regionCode = "US", categoryId = category.categoryId)) {
                is YouTubeApiResult.Success -> {
                    _uiState.update { it.copy(feedState = YouTubeFeedState.Success(res.data)) }
                }
                is YouTubeApiResult.Failure -> {
                    val nextState = if (res.isMissingKey) {
                        YouTubeFeedState.NeedsApiKey(res.message)
                    } else {
                        YouTubeFeedState.Error(res.message)
                    }
                    _uiState.update { it.copy(feedState = nextState) }
                }
            }
        }
    }

    private fun performApiSearch(query: String) {
        _uiState.update { it.copy(feedState = YouTubeFeedState.Loading) }
        viewModelScope.launch {
            when (val res = apiClient.searchVideos(query = query, regionCode = "US")) {
                is YouTubeApiResult.Success -> {
                    _uiState.update { it.copy(feedState = YouTubeFeedState.Success(res.data)) }
                }
                is YouTubeApiResult.Failure -> {
                    val nextState = if (res.isMissingKey) {
                        YouTubeFeedState.NeedsApiKey(res.message)
                    } else {
                        YouTubeFeedState.Error(res.message)
                    }
                    _uiState.update { it.copy(feedState = nextState) }
                }
            }
        }
    }

    private suspend fun loadSearchHistory(): List<String> {
        return runCatching {
            val raw = dataStore.data.first()[searchHistoryKey] ?: return emptyList()
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                }
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun saveSearchHistory(items: List<String>) {
        dataStore.edit { prefs ->
            val arr = JSONArray()
            items.forEach { arr.put(it) }
            prefs[searchHistoryKey] = arr.toString()
        }
    }
}
