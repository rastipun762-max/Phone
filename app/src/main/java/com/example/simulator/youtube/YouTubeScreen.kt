package com.example.simulator.youtube

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOfflineRed
import com.example.ui.theme.StatusWarningAmber

@Composable
fun YouTubeScreen(
    viewModel: YouTubeViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    fun shareVideo(title: String, url: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title\n$url")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "Share Video"))
        }
    }

    fun openExternal(url: String) {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("youtube_app_screen")
    ) {
        // YouTube Top App Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (state.selectedVideo != null) {
                            IconButton(
                                onClick = viewModel::closeVideoPlayer,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("yt_close_player")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to feed")
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(width = 30.dp, height = 22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(AppIconRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = "YouTube",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = state.mode == YouTubeMode.NATIVE_API,
                            onClick = {
                                val next = if (state.mode == YouTubeMode.NATIVE_API) {
                                    YouTubeMode.MOBILE_WEB
                                } else {
                                    YouTubeMode.NATIVE_API
                                }
                                viewModel.switchMode(next)
                            },
                            label = {
                                Text(
                                    text = if (state.mode == YouTubeMode.NATIVE_API) "API" else "Web",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp
                                )
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 40.dp)
                                .testTag("youtube_mode_toggle")
                        )

                        IconButton(
                            onClick = viewModel::refreshFeed,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("yt_refresh_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh YouTube")
                        }
                    }
                }

                // Search Bar (shown when not in player or always accessible)
                if (state.selectedVideo == null) {
                    TextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        placeholder = {
                            Text(
                                text = "Search YouTube videos...",
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        viewModel.updateSearchQuery("")
                                        viewModel.submitSearch("")
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", modifier = Modifier.size(17.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                viewModel.submitSearch()
                            }
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("youtube_search_bar")
                    )

                    // Category Filter Chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(YouTubeCategory.entries, key = { it.name }) { category ->
                            val isSelected = state.selectedCategory == category && state.activeSearchTerm == null
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.selectCategory(category)
                                },
                                label = { Text(category.label, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = AppIconRed,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("yt_category_${category.name.lowercase()}")
                            )
                        }
                    }
                }

                if (state.mode == YouTubeMode.MOBILE_WEB && state.webIsLoading) {
                    LinearProgressIndicator(
                        progress = { (state.webProgress / 100f).coerceIn(0.05f, 1f) },
                        color = AppIconRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                }
            }
        }

        // Optional API Setup Notice Banner when YOUTUBE_API_KEY isn't set
        if (state.showApiSetupBanner && state.selectedVideo == null) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Browsing official YouTube Web. Add YOUTUBE_API_KEY in AI Studio Secrets for native API feed.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::dismissSetupBanner) {
                        Text("Dismiss", fontSize = 11.sp)
                    }
                }
            }
        }

        // Main Content Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val activeVideo = state.selectedVideo
            if (activeVideo != null) {
                YouTubeVideoPlayerScreen(
                    video = activeVideo,
                    useFallbackWatch = state.useWebFallbackPlayerForSelected,
                    onSwitchToWebWatch = viewModel::switchSelectedVideoToWebFallback,
                    onShare = { shareVideo(activeVideo.title, YouTubeFormatter.buildWatchUrl(activeVideo.videoId)) },
                    onOpenExternal = { openExternal(YouTubeFormatter.buildWatchUrl(activeVideo.videoId)) },
                    onClosePlayer = viewModel::closeVideoPlayer
                )
            } else if (state.mode == YouTubeMode.MOBILE_WEB) {
                YouTubeMobileWebView(
                    initialUrl = state.webUrl,
                    commands = viewModel.webCommands,
                    onProgress = viewModel::onWebProgress,
                    onPageUpdated = viewModel::onWebPageUpdated,
                    onError = viewModel::onWebError,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                YouTubeNativeFeedContent(
                    state = state,
                    onVideoClick = viewModel::openVideo,
                    onSelectHistoryQuery = { q -> viewModel.submitSearch(q) },
                    onRetry = viewModel::refreshFeed,
                    onSwitchToWeb = { viewModel.switchMode(YouTubeMode.MOBILE_WEB) }
                )
            }
        }

        // Bottom YouTube Navigation Strip (in Mobile Web mode for quick Home / Shorts / Trending / Share)
        if (state.mode == YouTubeMode.MOBILE_WEB && state.selectedVideo == null) {
            HorizontalDivider()
            Surface(color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.navigateWeb("https://m.youtube.com") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = "YouTube Home")
                    }
                    IconButton(
                        onClick = { viewModel.navigateWeb("https://m.youtube.com/shorts") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Whatshot, contentDescription = "YouTube Shorts")
                    }
                    IconButton(
                        onClick = { viewModel.navigateWeb("https://m.youtube.com/feed/subscriptions") },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Subscriptions, contentDescription = "Subscriptions")
                    }
                    IconButton(
                        onClick = { shareVideo(state.webTitle, state.webUrl) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share Current Page")
                    }
                    IconButton(
                        onClick = { openExternal(state.webUrl) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Open in External Browser")
                    }
                }
            }
        }
    }
}

@Composable
private fun YouTubeNativeFeedContent(
    state: YouTubeUiState,
    onVideoClick: (YouTubeVideoItem) -> Unit,
    onSelectHistoryQuery: (String) -> Unit,
    onRetry: () -> Unit,
    onSwitchToWeb: () -> Unit
) {
    when (val feed = state.feedState) {
        YouTubeFeedState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = AppIconRed)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Loading YouTube videos...", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        is YouTubeFeedState.NeedsApiKey -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = StatusWarningAmber,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "YouTube Data API Key Needed",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = feed.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onSwitchToWeb,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Use Official YouTube Web")
                }
            }
        }

        is YouTubeFeedState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = StatusOfflineRed,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Could not load YouTube feed", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = feed.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Retry")
                    }
                    OutlinedButton(
                        onClick = onSwitchToWeb,
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Open Web")
                    }
                }
            }
        }

        is YouTubeFeedState.Success -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("youtube_feed_list"),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.searchHistory.isNotEmpty() && state.activeSearchTerm == null) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.searchHistory.take(5)) { term ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onSelectHistoryQuery(term) },
                                    label = { Text(term, fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }

                items(feed.videos, key = { it.videoId }) { video ->
                    YouTubeVideoCard(
                        video = video,
                        onClick = { onVideoClick(video) }
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubeVideoCard(
    video: YouTubeVideoItem,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("yt_video_card_${video.videoId}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = video.thumbnailUrl,
                    contentDescription = video.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (video.durationLabel.isNotEmpty()) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = video.durationLabel,
                            color = Color.White,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AppIconRed.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = video.channelTitle.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    val meta = listOf(
                        video.channelTitle,
                        video.viewCountLabel,
                        video.publishedAtLabel
                    ).filter { it.isNotBlank() }.joinToString(" • ")
                    Text(
                        text = meta,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun YouTubeVideoPlayerScreen(
    video: YouTubeVideoItem,
    useFallbackWatch: Boolean,
    onSwitchToWebWatch: () -> Unit,
    onShare: () -> Unit,
    onOpenExternal: () -> Unit,
    onClosePlayer: () -> Unit
) {
    var playerError by remember(video.videoId) { mutableStateOf<String?>(null) }
    var expandDescription by remember(video.videoId) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("youtube_video_player")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
        ) {
            YouTubeEmbedPlayerView(
                videoId = video.videoId,
                useMobileWatchFallback = useFallbackWatch,
                onPlayerError = { playerError = it },
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            playerError?.let { err ->
                Surface(
                    color = StatusOfflineRed.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, StatusOfflineRed.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(err, fontSize = 12.sp, color = StatusOfflineRed)
                        TextButton(onClick = onSwitchToWebWatch) {
                            Text("Load on YouTube Mobile Web")
                        }
                    }
                }
            }

            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = listOf(video.channelTitle, video.viewCountLabel, video.publishedAtLabel)
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (video.likeCountLabel.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.ThumbUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(video.likeCountLabel, fontSize = 12.sp)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" Share", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onOpenExternal,
                    modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(" External", fontSize = 12.sp)
                }
            }

            if (video.description.isNotBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { expandDescription = !expandDescription }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (expandDescription) "Description (tap to collapse)" else "Description (tap to expand)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = video.description,
                            fontSize = 12.sp,
                            maxLines = if (expandDescription) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (!useFallbackWatch) {
                TextButton(onClick = onSwitchToWebWatch) {
                    Text("Playback blocked by owner? Watch via YouTube Mobile Web")
                }
            }

            OutlinedButton(
                onClick = onClosePlayer,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Back to Videos")
            }
        }
    }
}
