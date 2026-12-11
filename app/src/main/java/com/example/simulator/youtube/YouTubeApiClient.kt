package com.example.simulator.youtube

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed interface YouTubeApiResult<out T> {
    data class Success<T>(val data: T) : YouTubeApiResult<T>
    data class Failure(val message: String, val isMissingKey: Boolean = false) : YouTubeApiResult<Nothing>
}

class YouTubeApiClient(
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {

    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.YOUTUBE_API_KEY.trim()
        return key.isNotEmpty() && key != "MY_YOUTUBE_API_KEY"
    }

    suspend fun fetchHomeRecommendations(
        regionCode: String = "US",
        categoryId: String? = null
    ): YouTubeApiResult<List<YouTubeVideoItem>> = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            return@withContext YouTubeApiResult.Failure(
                message = "YOUTUBE_API_KEY is not configured in AI Studio Secrets.",
                isMissingKey = true
            )
        }

        val urlBuilder = "https://www.googleapis.com/youtube/v3/videos".toHttpUrl().newBuilder()
            .addQueryParameter("part", "snippet,statistics,contentDetails")
            .addQueryParameter("chart", "mostPopular")
            .addQueryParameter("regionCode", regionCode)
            .addQueryParameter("maxResults", "20")
            .addQueryParameter("key", BuildConfig.YOUTUBE_API_KEY.trim())

        if (!categoryId.isNullOrBlank()) {
            urlBuilder.addQueryParameter("videoCategoryId", categoryId)
        }

        executeJsonGet(urlBuilder.build().toString()) { json ->
            parseVideoListItems(json)
        }
    }

    suspend fun searchVideos(
        query: String,
        regionCode: String = "US"
    ): YouTubeApiResult<List<YouTubeVideoItem>> = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            return@withContext YouTubeApiResult.Failure(
                message = "YOUTUBE_API_KEY is not configured in AI Studio Secrets.",
                isMissingKey = true
            )
        }

        val searchUrl = "https://www.googleapis.com/youtube/v3/search".toHttpUrl().newBuilder()
            .addQueryParameter("part", "snippet")
            .addQueryParameter("type", "video")
            .addQueryParameter("regionCode", regionCode)
            .addQueryParameter("maxResults", "20")
            .addQueryParameter("safeSearch", "moderate")
            .addQueryParameter("q", query.trim())
            .addQueryParameter("key", BuildConfig.YOUTUBE_API_KEY.trim())
            .build()
            .toString()

        when (val searchRes = executeJsonGet(searchUrl) { parseSearchItems(it) }) {
            is YouTubeApiResult.Failure -> searchRes
            is YouTubeApiResult.Success -> {
                val baseItems = searchRes.data
                if (baseItems.isEmpty()) return@withContext searchRes

                val ids = baseItems.joinToString(",") { it.videoId }
                val detailsUrl = "https://www.googleapis.com/youtube/v3/videos".toHttpUrl().newBuilder()
                    .addQueryParameter("part", "snippet,statistics,contentDetails")
                    .addQueryParameter("id", ids)
                    .addQueryParameter("key", BuildConfig.YOUTUBE_API_KEY.trim())
                    .build()
                    .toString()

                when (val detailsRes = executeJsonGet(detailsUrl) { parseVideoListItems(it) }) {
                    is YouTubeApiResult.Success -> {
                        val byId = detailsRes.data.associateBy { it.videoId }
                        val merged = baseItems.map { item -> byId[item.videoId] ?: item }
                        YouTubeApiResult.Success(merged)
                    }
                    is YouTubeApiResult.Failure -> searchRes
                }
            }
        }
    }

    private fun <T> executeJsonGet(
        url: String,
        parser: (JSONObject) -> T
    ): YouTubeApiResult<T> {
        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val apiError = parseGoogleApiError(rawBody, response.code)
                    YouTubeApiResult.Failure(apiError)
                } else {
                    val json = JSONObject(rawBody)
                    YouTubeApiResult.Success(parser(json))
                }
            }
        } catch (e: IOException) {
            YouTubeApiResult.Failure("Network error: ${e.message ?: "Unable to reach YouTube API"}")
        } catch (e: Exception) {
            YouTubeApiResult.Failure("Response parse error: ${e.message ?: "Unexpected payload"}")
        }
    }

    private fun parseGoogleApiError(rawBody: String, httpCode: Int): String {
        return runCatching {
            val err = JSONObject(rawBody).optJSONObject("error")
            val msg = err?.optString("message")?.takeIf { it.isNotBlank() }
            if (msg != null) "YouTube API ($httpCode): $msg" else "YouTube API HTTP $httpCode"
        }.getOrDefault("YouTube API HTTP $httpCode")
    }

    private fun parseVideoListItems(root: JSONObject): List<YouTubeVideoItem> {
        val items = root.optJSONArray("items") ?: return emptyList()
        return buildList {
            for (i in 0 until items.length()) {
                val obj = items.optJSONObject(i) ?: continue
                val videoId = obj.optString("id")
                if (videoId.isBlank()) continue
                val snippet = obj.optJSONObject("snippet") ?: continue
                val stats = obj.optJSONObject("statistics")
                val contentDetails = obj.optJSONObject("contentDetails")

                val viewCount = stats?.optString("viewCount")?.toLongOrNull()
                val likeCount = stats?.optString("likeCount")?.toLongOrNull()
                val durationIso = contentDetails?.optString("duration").orEmpty()

                add(
                    YouTubeVideoItem(
                        videoId = videoId,
                        title = snippet.optString("title"),
                        channelTitle = snippet.optString("channelTitle"),
                        channelId = snippet.optString("channelId"),
                        thumbnailUrl = extractBestThumbnail(snippet),
                        publishedAtLabel = snippet.optString("publishedAt").take(10),
                        viewCountLabel = YouTubeFormatter.formatCompactCount(viewCount).let {
                            if (it.isNotEmpty()) "$it views" else ""
                        },
                        likeCountLabel = YouTubeFormatter.formatCompactCount(likeCount),
                        durationLabel = YouTubeFormatter.formatIsoDuration(durationIso),
                        description = snippet.optString("description")
                    )
                )
            }
        }
    }

    private fun parseSearchItems(root: JSONObject): List<YouTubeVideoItem> {
        val items = root.optJSONArray("items") ?: return emptyList()
        return buildList {
            for (i in 0 until items.length()) {
                val obj = items.optJSONObject(i) ?: continue
                val idObj = obj.optJSONObject("id") ?: continue
                val videoId = idObj.optString("videoId")
                if (videoId.isBlank()) continue
                val snippet = obj.optJSONObject("snippet") ?: continue
                add(
                    YouTubeVideoItem(
                        videoId = videoId,
                        title = snippet.optString("title"),
                        channelTitle = snippet.optString("channelTitle"),
                        channelId = snippet.optString("channelId"),
                        thumbnailUrl = extractBestThumbnail(snippet),
                        publishedAtLabel = snippet.optString("publishedAt").take(10),
                        viewCountLabel = "",
                        likeCountLabel = "",
                        durationLabel = "",
                        description = snippet.optString("description")
                    )
                )
            }
        }
    }

    private fun extractBestThumbnail(snippet: JSONObject): String {
        val thumbs = snippet.optJSONObject("thumbnails") ?: return ""
        return thumbs.optJSONObject("high")?.optString("url")
            ?: thumbs.optJSONObject("medium")?.optString("url")
            ?: thumbs.optJSONObject("default")?.optString("url")
            ?: ""
    }
}
