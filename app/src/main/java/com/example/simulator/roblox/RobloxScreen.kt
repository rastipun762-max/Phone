package com.example.simulator.roblox

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.theme.AppIconAmber
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.AppIconViolet
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOnlineGreen

@Composable
fun RobloxScreen(
    viewModel: RobloxViewModel,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(
        enabled = state.activeArcadeGame != null ||
            state.selectedExperienceId != null ||
            state.selectedTab != RobloxTab.ARCADE
    ) {
        if (!viewModel.handleVirtualBack()) {
            onExitToHome()
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .testTag("launched_app_roblox")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // App Header + Navigation Tabs
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppIconRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsEsports,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.roblox_app_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.roblox_arcade_subtitle),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onExitToHome,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("roblox_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Minimize Roblox Games"
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RobloxTab.entries.forEach { tab ->
                            FilterChip(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                label = { Text(tab.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("roblox_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            if (state.statusNotice != null) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.statusNotice.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = viewModel::clearStatusNotice,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss status notice",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Tab Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (state.selectedTab) {
                    RobloxTab.ARCADE -> {
                        val activeGame = state.activeArcadeGame
                        val selectedExperience = state.selectedExperience
                        when {
                            activeGame == ArcadeGameId.OBBY_RUNNER -> ObbyRunnerGame(
                                bestScore = state.obbyBestScore,
                                onExit = viewModel::exitArcadeGame,
                                onReportScore = viewModel::reportObbyScore
                            )
                            activeGame == ArcadeGameId.BRICK_TYCOON -> BrickTycoonGame(
                                tycoon = state.tycoon,
                                onExit = viewModel::exitArcadeGame,
                                onTapMine = viewModel::tapMineBricks,
                                onUpgradeTap = viewModel::upgradeTycoonTap,
                                onBuyDropper = viewModel::buyTycoonDropper,
                                onBuyConveyor = viewModel::buyTycoonConveyor,
                                onBuyReactor = viewModel::buyTycoonReactor,
                                onRebirth = viewModel::triggerTycoonRebirth
                            )
                            activeGame == ArcadeGameId.TILE_SURVIVOR -> ColorBlockSurvivorGame(
                                bestRound = state.survivorBestRound,
                                onExit = viewModel::exitArcadeGame,
                                onReportBestRound = viewModel::reportSurvivorRound
                            )
                            activeGame == ArcadeGameId.NEON_TOWER -> NeonTowerClimberGame(
                                bestHeightMeters = state.towerBestHeight,
                                onExit = viewModel::exitArcadeGame,
                                onReportBestHeight = viewModel::reportTowerHeight
                            )
                            selectedExperience != null -> RobloxExperience3DViewerScreen(
                                experience = selectedExperience,
                                isFavorite = selectedExperience.id in state.favoriteExperienceIds,
                                onBack = viewModel::closeExperience3DViewer,
                                onToggleFavorite = { viewModel.toggleFavoriteExperience(selectedExperience.id) },
                                onPlayExperience = { viewModel.playExperience(selectedExperience) },
                                onOpenOnRobloxWeb = {
                                    viewModel.navigatePortalTo(selectedExperience.robloxWebUrl, selectedExperience.title)
                                }
                            )
                            else -> ArcadeCatalogList(
                                state = state,
                                onSearchQueryChange = viewModel::updateCatalogSearch,
                                onSelectGenre = viewModel::selectCatalogGenre,
                                onToggleFavoritesFilter = viewModel::toggleFavoritesFilter,
                                onToggleFavoriteExperience = viewModel::toggleFavoriteExperience,
                                onOpen3DViewer = viewModel::openExperience3DViewer,
                                onPlayExperience = viewModel::playExperience,
                                onOpenRobloxWeb = {
                                    viewModel.navigatePortalTo(RobloxUrlHelper.DISCOVER_HOME_URL, "Discover")
                                }
                            )
                        }
                    }

                    RobloxTab.DISCOVER -> RobloxWebPortal(
                        state = state,
                        commands = viewModel.webCommands,
                        onSearchInputChange = viewModel::updatePortalSearchInput,
                        onSubmitSearch = viewModel::submitPortalSearch,
                        onNavigateUrl = viewModel::navigatePortalTo,
                        onBack = viewModel::webBack,
                        onForward = viewModel::webForward,
                        onReload = viewModel::webReload,
                        onToggleBookmark = viewModel::toggleBookmarkCurrentPage,
                        onWebProgress = viewModel::onWebProgress,
                        onWebPageStarted = viewModel::onWebPageStarted,
                        onWebPageFinished = viewModel::onWebPageFinished,
                        onWebError = viewModel::onWebError
                    )

                    RobloxTab.SAVED -> SavedRobloxHubList(
                        bookmarks = state.bookmarks,
                        onOpenUrl = { url, title -> viewModel.navigatePortalTo(url, title) },
                        onDeleteBookmark = viewModel::removeBookmark
                    )
                }
            }
        }
    }
}

@Composable
private fun ArcadeCatalogList(
    state: RobloxUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectGenre: (RobloxCatalogGenre) -> Unit,
    onToggleFavoritesFilter: () -> Unit,
    onToggleFavoriteExperience: (String) -> Unit,
    onOpen3DViewer: (String) -> Unit,
    onPlayExperience: (RobloxExperienceItem) -> Unit,
    onOpenRobloxWeb: () -> Unit
) {
    val primaryTagIds = setOf(
        "mega_obby_dash",
        "brick_factory_tycoon",
        "color_block_drop",
        "tower_of_neon"
    )
    val filtered = state.filteredExperiences
    val showFeaturedCarousel = state.catalogSearchQuery.isBlank() &&
        !state.showFavoriteExperiencesOnly &&
        (state.selectedCatalogGenre == RobloxCatalogGenre.ALL || state.selectedCatalogGenre == RobloxCatalogGenre.FEATURED)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Input
        item {
            OutlinedTextField(
                value = state.catalogSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search experiences, obby, tycoon...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.catalogSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear Roblox search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("roblox_catalog_search_input")
            )
        }

        // Genre Filter Chips + Favorites
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(RobloxCatalogGenre.entries, key = { it.name }) { genre ->
                    FilterChip(
                        selected = state.selectedCatalogGenre == genre,
                        onClick = { onSelectGenre(genre) },
                        label = { Text(genre.label, fontSize = 12.sp) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("roblox_genre_${genre.name.lowercase()}")
                    )
                }

                item {
                    FilterChip(
                        selected = state.showFavoriteExperiencesOnly,
                        onClick = onToggleFavoritesFilter,
                        leadingIcon = {
                            Icon(
                                imageVector = if (state.showFavoriteExperiencesOnly) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (state.showFavoriteExperiencesOnly) AppIconRed else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        },
                        label = { Text("Favs (${state.favoriteExperienceIds.size})", fontSize = 12.sp) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("roblox_genre_favorites")
                    )
                }
            }
        }

        // Stats Summary Strip
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Your Arcade Records", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Tap 3D View to orbit worlds",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatBadgePill(label = "Tower", value = "${state.towerBestHeight}m", modifier = Modifier.weight(1f))
                        StatBadgePill(label = "Obby", value = "${state.obbyBestScore}", modifier = Modifier.weight(1f))
                        StatBadgePill(
                            label = "Tycoon",
                            value = RobloxFormatters.formatCompact(state.tycoon.bricks),
                            modifier = Modifier.weight(1f)
                        )
                        StatBadgePill(label = "Arena", value = "R${state.survivorBestRound}", modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Popular Featured Horizontal Carousel
        if (showFeaturedCarousel) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Popular Featured Mini-Games", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${state.featuredExperiences.size} Live",
                            fontSize = 11.sp,
                            color = StatusOnlineGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.featuredExperiences, key = { "feat_${it.id}" }) { exp ->
                            FeaturedExperienceCarouselCard(
                                experience = exp,
                                onOpen3D = { onOpen3DViewer(exp.id) },
                                onPlay = { onPlayExperience(exp) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (state.showFavoriteExperiencesOnly) "Favorite Experiences" else "Experience Catalog",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${filtered.size} experiences",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No matching Roblox experiences", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Try clearing your search or switching back to All genres.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val playTag = if (item.id in primaryTagIds) {
                    "arcade_play_${item.playableGameId.name.lowercase()}"
                } else {
                    "catalog_play_${item.id}"
                }
                ExperienceCatalogCard(
                    experience = item,
                    isFavorite = item.id in state.favoriteExperienceIds,
                    playTestTag = playTag,
                    onToggleFavorite = { onToggleFavoriteExperience(item.id) },
                    onOpen3D = { onOpen3DViewer(item.id) },
                    onPlay = { onPlayExperience(item) }
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenRobloxWeb,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("arcade_open_roblox_web")
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Browse Official Roblox.com Catalog")
            }
        }
    }
}

@Composable
private fun FeaturedExperienceCarouselCard(
    experience: RobloxExperienceItem,
    onOpen3D: () -> Unit,
    onPlay: () -> Unit
) {
    val accent = Color(experience.accentHex)
    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.48f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .width(236.dp)
            .clickable(onClick = onOpen3D)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(106.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0A1024), accent.copy(alpha = 0.35f))
                        )
                    )
            ) {
                Mini3DWorldPreview(
                    sceneTheme = experience.sceneTheme,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(StatusOnlineGreen)
                        )
                        Text(
                            text = experience.activePlayersLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                }

                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${experience.likePercent}% 👍",
                        fontSize = 10.sp,
                        color = AppIconAmber,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = experience.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${experience.genreTag} • ${experience.creator}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpen3D,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("featured_3d_${experience.id}")
                    ) {
                        Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("3D", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onPlay,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("featured_play_${experience.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(3.dp))
                        Text("Play", color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExperienceCatalogCard(
    experience: RobloxExperienceItem,
    isFavorite: Boolean,
    playTestTag: String,
    onToggleFavorite: () -> Unit,
    onOpen3D: () -> Unit,
    onPlay: () -> Unit
) {
    val accent = Color(experience.accentHex)
    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0A1024), accent.copy(alpha = 0.42f))
                            )
                        )
                        .clickable(onClick = onOpen3D)
                ) {
                    Mini3DWorldPreview(
                        sceneTheme = experience.sceneTheme,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = experience.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${experience.genreTag} • ${experience.creator}",
                        fontSize = 11.sp,
                        color = accent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.People, contentDescription = null, tint = StatusOnlineGreen, modifier = Modifier.size(13.dp))
                            Text(experience.activePlayersLabel, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.ThumbUp, contentDescription = null, tint = AppIconAmber, modifier = Modifier.size(12.dp))
                            Text("${experience.likePercent}%", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                        }
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("catalog_fav_${experience.id}")
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favorite" else "Favorite ${experience.title}",
                        tint = if (isFavorite) AppIconRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = experience.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpen3D,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("catalog_3d_${experience.id}")
                ) {
                    Icon(Icons.Rounded.ViewInAr, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("3D View")
                }

                Button(
                    onClick = onPlay,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag(playTestTag)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Play", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun StatBadgePill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SavedRobloxHubList(
    bookmarks: List<SavedRobloxBookmark>,
    onOpenUrl: (url: String, title: String) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Saved Roblox Bookmarks", style = MaterialTheme.typography.titleSmall)
        }

        if (bookmarks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No bookmarks yet. Open Roblox.com and tap the bookmark icon to save any game or catalog page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(bookmarks, key = { it.id }) { bm ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = AppIconViolet)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bm.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(bm.url, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(
                            onClick = { onOpenUrl(bm.url, bm.title) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Open Bookmark")
                        }
                        IconButton(
                            onClick = { onDeleteBookmark(bm.id) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Bookmark")
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.size(4.dp))
            Text("Official Roblox Portals", style = MaterialTheme.typography.titleSmall)
        }

        items(OfficialRobloxShortcuts.items, key = { "saved_${it.id}" }) { shortcut ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(shortcut.title, style = MaterialTheme.typography.titleSmall)
                        Text(shortcut.subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedButton(
                        onClick = { onOpenUrl(shortcut.url, shortcut.title) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Open")
                    }
                    IconButton(
                        onClick = { openUrlExternally(context, shortcut.url) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open ${shortcut.title} Externally")
                    }
                }
            }
        }
    }
}
