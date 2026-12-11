package com.example.simulator.youtube

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

enum class YouTubeCategory(val label: String, val categoryId: String?) {
    ALL("Trending", null),
    MUSIC("Music", "10"),
    GAMING("Gaming", "20"),
    NEWS("News", "25"),
    SPORTS("Sports", "17"),
    TECH("Tech", "28")
}

enum class YouTubeMode {
    NATIVE_API,
    MOBILE_WEB
}

data class YouTubeVideoItem(
    val videoId: String,
    val title: String,
    val channelTitle: String,
    val channelId: String,
    val thumbnailUrl: String,
    val publishedAtLabel: String,
    val viewCountLabel: String,
    val likeCountLabel: String,
    val durationLabel: String,
    val description: String
)

sealed interface YouTubeFeedState {
    data object Loading : YouTubeFeedState
    data class Success(val videos: List<YouTubeVideoItem>) : YouTubeFeedState
    data class NeedsApiKey(val message: String) : YouTubeFeedState
    data class Error(val message: String) : YouTubeFeedState
}

data class YouTubeUiState(
    val mode: YouTubeMode = YouTubeMode.MOBILE_WEB,
    val isApiKeyConfigured: Boolean = false,
    val selectedCategory: YouTubeCategory = YouTubeCategory.ALL,
    val searchQuery: String = "",
    val activeSearchTerm: String? = null,
    val searchHistory: List<String> = emptyList(),
    val watchHistory: List<YouTubeVideoItem> = emptyList(),
    val feedState: YouTubeFeedState = YouTubeFeedState.Loading,
    val selectedVideo: YouTubeVideoItem? = null,
    val webUrl: String = "https://m.youtube.com",
    val webTitle: String = "YouTube",
    val webProgress: Int = 0,
    val webIsLoading: Boolean = false,
    val webCanGoBack: Boolean = false,
    val webError: String? = null,
    val showApiSetupBanner: Boolean = true,
    val useWebFallbackPlayerForSelected: Boolean = false
)

object YouTubeFormatter {

    fun formatIsoDuration(iso: String): String {
        if (!iso.startsWith("PT")) return ""
        val regex = Regex("""PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?""")
        val match = regex.matchEntire(iso) ?: return ""
        val hours = match.groupValues[1].toIntOrNull() ?: 0
        val minutes = match.groupValues[2].toIntOrNull() ?: 0
        val seconds = match.groupValues[3].toIntOrNull() ?: 0
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%d:%02d", minutes, seconds)
        }
    }

    fun formatCompactCount(count: Long?): String {
        if (count == null || count < 0) return ""
        return when {
            count >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", count / 1_000_000_000.0)
            count >= 1_000_000L -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
            count >= 1_000L -> String.format(Locale.US, "%.1fK", count / 1_000.0)
            else -> count.toString()
        }
    }

    fun buildEmbedUrl(videoId: String): String =
        "https://www.youtube-nocookie.com/embed/$videoId?autoplay=1&playsinline=1&rel=0"

    fun buildWatchUrl(videoId: String): String =
        "https://m.youtube.com/watch?v=$videoId"

    fun buildWebSearchUrl(query: String): String {
        val encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8.name())
        return "https://m.youtube.com/results?search_query=$encoded"
    }
}
