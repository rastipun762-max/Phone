package com.example.simulator.playstore

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.simulator.model.VirtualAppId
import com.example.ui.theme.AppIconEmerald
import com.example.ui.theme.AppIconIndigo
import com.example.ui.theme.AppIconRed
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusOnlineGreen

@Composable
fun PlayStoreScreen(
    viewModel: PlayStoreViewModel,
    onLaunchVirtualApp: (VirtualAppId) -> Unit,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDeleteListing by remember { mutableStateOf<PlayStoreListing?>(null) }

    BackHandler(
        enabled = state.selectedDetailAppId != null || state.selectedTab != PlayStoreTab.STORE
    ) {
        if (!viewModel.handleVirtualBack()) {
            onExitToHome()
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .testTag("launched_app_play_store")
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
                                    .background(AppIconEmerald),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shop,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.play_store_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.play_store_subtitle),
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
                                .testTag("play_store_exit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Minimize Play Store"
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayStoreTab.entries.forEach { tab ->
                            val label = if (tab == PlayStoreTab.MANAGE && state.pendingUpdateIds.isNotEmpty()) {
                                "${tab.label} (${state.pendingUpdateIds.size})"
                            } else {
                                tab.label
                            }
                            FilterChip(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                label = {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("play_store_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            if (state.statusBanner != null) {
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
                            text = state.statusBanner.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = viewModel::clearStatusBanner,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Dismiss store message",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val detailAppId = state.selectedDetailAppId
                if (detailAppId != null) {
                    val listing = PlayStoreCatalog.byId(detailAppId)
                    PlayStoreDetailView(
                        listing = listing,
                        isInstalled = detailAppId in state.installedAppIds,
                        isUpdated = detailAppId in state.updatedAppIds,
                        hasUpdate = detailAppId in state.pendingUpdateIds,
                        justCompleted = detailAppId in state.recentlyCompletedIds,
                        installTask = state.installTasks[detailAppId],
                        isBatchUpdating = state.isUpdatingAll,
                        onBack = viewModel::closeDetails,
                        onOpenApp = { onLaunchVirtualApp(detailAppId) },
                        onInstallOrUpdate = { viewModel.installOrUpdateApp(detailAppId) },
                        onCancelInstall = { viewModel.cancelInstallOrUpdate(detailAppId) },
                        onUninstall = { pendingDeleteListing = listing },
                        onOpenOfficialWeb = { url -> viewModel.navigateWebTo(url, listing.title) }
                    )
                } else {
                    when (state.selectedTab) {
                        PlayStoreTab.STORE -> PlayStoreCatalogView(
                            state = state,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterSelect = viewModel::selectFilter,
                            onOpenDetails = viewModel::openDetails,
                            onOpenApp = onLaunchVirtualApp,
                            onInstallOrUpdate = viewModel::installOrUpdateApp,
                            onCancelInstall = viewModel::cancelInstallOrUpdate,
                            onRequestDelete = { listing -> pendingDeleteListing = listing },
                            onUpdateAll = viewModel::updateAllPending,
                            onCancelUpdateAll = viewModel::cancelUpdateAll,
                            onOpenManageTab = { viewModel.selectTab(PlayStoreTab.MANAGE) },
                            onOpenPlayWeb = {
                                viewModel.navigateWebTo(PlayStoreUrlHelper.PLAY_WEB_HOME, "Google Play")
                            }
                        )

                        PlayStoreTab.MANAGE -> PlayStoreManageView(
                            state = state,
                            onOpenDetails = viewModel::openDetails,
                            onOpenApp = onLaunchVirtualApp,
                            onUpdateApp = viewModel::installOrUpdateApp,
                            onCancelInstall = viewModel::cancelInstallOrUpdate,
                            onRequestDelete = { listing -> pendingDeleteListing = listing },
                            onUpdateAll = viewModel::updateAllPending,
                            onCancelUpdateAll = viewModel::cancelUpdateAll,
                            onCheckUpdates = viewModel::checkForUpdates
                        )

                        PlayStoreTab.WEB -> PlayStoreWebPortal(
                            state = state,
                            commands = viewModel.webCommands,
                            onSearchInputChange = viewModel::updateWebSearchInput,
                            onSubmitSearch = viewModel::submitWebSearch,
                            onNavigateUrl = viewModel::navigateWebTo,
                            onBack = viewModel::webBack,
                            onForward = viewModel::webForward,
                            onReload = viewModel::webReload,
                            onWebProgress = viewModel::onWebProgress,
                            onWebPageStarted = viewModel::onWebPageStarted,
                            onWebPageFinished = viewModel::onWebPageFinished,
                            onWebError = viewModel::onWebError
                        )
                    }
                }
            }
        }
    }

    val deleteTarget = pendingDeleteListing
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteListing = null },
            title = { Text("Delete ${deleteTarget.title}?") },
            text = {
                Text(
                    "Remove ${deleteTarget.title} from Pro Edu launcher? You can reinstall it anytime from Play Store."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.uninstallApp(deleteTarget.appId)
                        pendingDeleteListing = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppIconRed),
                    modifier = Modifier.testTag("play_store_confirm_delete_button")
                ) {
                    Text("Delete", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteListing = null },
                    modifier = Modifier.testTag("play_store_cancel_delete_button")
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PlayStoreCatalogView(
    state: PlayStoreUiState,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (PlayStoreFilter) -> Unit,
    onOpenDetails: (VirtualAppId) -> Unit,
    onOpenApp: (VirtualAppId) -> Unit,
    onInstallOrUpdate: (VirtualAppId) -> Unit,
    onCancelInstall: (VirtualAppId) -> Unit,
    onRequestDelete: (PlayStoreListing) -> Unit,
    onUpdateAll: () -> Unit,
    onCancelUpdateAll: () -> Unit,
    onOpenManageTab: () -> Unit,
    onOpenPlayWeb: () -> Unit
) {
    val listings = state.filteredListings

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search Pro Edu apps & games...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_store_search_input")
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(PlayStoreFilter.entries, key = { it.name }) { filter ->
                    FilterChip(
                        selected = state.selectedFilter == filter,
                        onClick = { onFilterSelect(filter) },
                        label = { Text(filter.label, fontSize = 12.sp) },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 40.dp)
                            .testTag("play_store_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (state.pendingUpdateIds.isNotEmpty() || state.isUpdatingAll) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("play_store_updates_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (state.isUpdatingAll) {
                                        "Updating ${state.batchUpdateCompletedCount} of ${state.batchUpdateTotalCount} apps..."
                                    } else {
                                        "${state.pendingUpdateIds.size} updates available"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (state.isUpdatingAll) {
                                        "Installing latest Pro Edu packages"
                                    } else {
                                        "Update all pending apps in one tap"
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (state.isUpdatingAll) {
                                OutlinedButton(
                                    onClick = onCancelUpdateAll,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("play_store_cancel_update_all_button")
                                ) {
                                    Text("Cancel", fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = onUpdateAll,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("play_store_update_all_button")
                                ) {
                                    Text("Update All (${state.pendingUpdateIds.size})", fontSize = 12.sp)
                                }
                            }
                        }

                        val batchProgress = state.batchUpdateProgress
                        if (batchProgress != null) {
                            AnimatedDownloadShimmerBar(
                                progress = batchProgress,
                                height = 6.dp
                            )
                        } else {
                            OutlinedButton(
                                onClick = onOpenManageTab,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 40.dp)
                            ) {
                                Text("View Pending List (${state.pendingUpdateIds.size})", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        if (state.searchQuery.isBlank() && state.selectedFilter == PlayStoreFilter.ALL) {
            item {
                val featured = PlayStoreCatalog.byId(VirtualAppId.ROBLOX)
                val featuredInstalled = featured.appId in state.installedAppIds
                val featuredTask = state.installTasks[featured.appId]

                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { onOpenDetails(featured.appId) }
                        .testTag("play_store_featured_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(AppIconEmerald, AppIconIndigo)
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "FEATURED IN PRO EDU STORE",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (featuredTask != null) {
                                    featuredTask.statusSummary()
                                } else {
                                    featured.description
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (featuredTask != null) {
                                AnimatedDownloadShimmerBar(
                                    progress = if (featuredTask.isIndeterminate) 1f else featuredTask.progress,
                                    height = 5.dp
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (featuredTask != null && !state.isUpdatingAll) {
                                    OutlinedButton(
                                        onClick = { onCancelInstall(featured.appId) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Cancel", color = Color.White)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            if (featuredInstalled) onOpenApp(featured.appId)
                                            else onInstallOrUpdate(featured.appId)
                                        },
                                        enabled = featuredTask == null,
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(
                                            when {
                                                featuredTask != null -> if (featuredTask.phase == AppInstallPhase.DOWNLOADING) {
                                                    "${featuredTask.percent}%"
                                                } else {
                                                    featuredTask.phase.shortLabel
                                                }
                                                featuredInstalled -> "Play Now"
                                                else -> "Install"
                                            }
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onOpenDetails(featured.appId) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Details", color = Color.White)
                                }
                                if (featuredInstalled && featured.isRemovable && featuredTask == null) {
                                    IconButton(
                                        onClick = { onRequestDelete(featured) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("play_store_featured_delete")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete ${featured.title}",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (listings.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No matching apps in Pro Edu catalog", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Try another filter or search directly on live Google Play Web.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onOpenPlayWeb,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Search on Play Web")
                        }
                    }
                }
            }
        } else {
            items(listings, key = { it.appId.name }) { listing ->
                val isInstalled = listing.appId in state.installedAppIds
                val hasUpdate = listing.appId in state.pendingUpdateIds
                val isUpdated = listing.appId in state.updatedAppIds
                val justCompleted = listing.appId in state.recentlyCompletedIds
                val installTask = state.installTasks[listing.appId]

                PlayStoreListingCard(
                    listing = listing,
                    isInstalled = isInstalled,
                    isUpdated = isUpdated,
                    hasUpdate = hasUpdate,
                    justCompleted = justCompleted,
                    installTask = installTask,
                    isBatchUpdating = state.isUpdatingAll,
                    onCardClick = { onOpenDetails(listing.appId) },
                    onActionClick = {
                        when {
                            !isInstalled || hasUpdate -> onInstallOrUpdate(listing.appId)
                            else -> onOpenApp(listing.appId)
                        }
                    },
                    onCancelClick = { onCancelInstall(listing.appId) },
                    onDeleteClick = { onRequestDelete(listing) }
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onOpenPlayWeb,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("play_store_open_web_cta")
            ) {
                Icon(Icons.Rounded.Public, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Browse Official Google Play Web")
            }
        }
    }
}

@Composable
private fun PlayStoreListingCard(
    listing: PlayStoreListing,
    isInstalled: Boolean,
    isUpdated: Boolean,
    hasUpdate: Boolean,
    justCompleted: Boolean,
    installTask: AppInstallProgress?,
    isBatchUpdating: Boolean,
    onCardClick: () -> Unit,
    onActionClick: () -> Unit,
    onCancelClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val descriptor = listing.descriptor
    val activeVersion = if (isUpdated) listing.updatedVersion else listing.version

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (installTask != null) 1.5.dp else 1.dp,
            color = if (installTask != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick)
            .testTag("play_listing_${listing.appId.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedAppIconWithProgressRing(
                    icon = descriptor.icon,
                    accentColor = descriptor.accentColor,
                    task = installTask,
                    justCompleted = justCompleted,
                    size = 48.dp,
                    iconRadius = 14.dp
                )

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${listing.developer}  •  ${listing.filterCategory.label}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "v$activeVersion • ${listing.sizeMb} MB",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        InstallStatusBadge(
                            isInstalled = isInstalled,
                            isUpdated = isUpdated,
                            hasUpdate = hasUpdate,
                            updatedVersion = listing.updatedVersion,
                            task = installTask,
                            justCompleted = justCompleted
                        )
                    }
                }

                if (isInstalled && listing.isRemovable && installTask == null) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("play_store_delete_${listing.appId.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete ${listing.title}",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }

                if (installTask != null) {
                    if (!isBatchUpdating) {
                        OutlinedButton(
                            onClick = onCancelClick,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("play_cancel_${listing.appId.name.lowercase()}")
                        ) {
                            Text("Cancel", fontSize = 11.sp)
                        }
                    } else {
                        FilledTonalButton(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("play_action_${listing.appId.name.lowercase()}")
                        ) {
                            Text(
                                text = if (installTask.phase == AppInstallPhase.DOWNLOADING) {
                                    "${installTask.percent}%"
                                } else {
                                    installTask.phase.shortLabel
                                },
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    FilledTonalButton(
                        onClick = onActionClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("play_action_${listing.appId.name.lowercase()}")
                    ) {
                        Text(
                            text = when {
                                !isInstalled -> "Install"
                                hasUpdate -> "Update"
                                else -> "Open"
                            },
                            fontSize = 12.sp
                        )
                    }
                }
            }

            AnimatedInstallStatusSection(
                appId = listing.appId,
                task = installTask
            )
        }
    }
}

@Composable
private fun PlayStoreDetailView(
    listing: PlayStoreListing,
    isInstalled: Boolean,
    isUpdated: Boolean,
    hasUpdate: Boolean,
    justCompleted: Boolean,
    installTask: AppInstallProgress?,
    isBatchUpdating: Boolean,
    onBack: () -> Unit,
    onOpenApp: () -> Unit,
    onInstallOrUpdate: () -> Unit,
    onCancelInstall: () -> Unit,
    onUninstall: () -> Unit,
    onOpenOfficialWeb: (String) -> Unit
) {
    val descriptor = listing.descriptor
    val activeVersion = if (isUpdated) listing.updatedVersion else listing.version

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("play_detail_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Store"
                )
            }
            Text("App Details", style = MaterialTheme.typography.titleMedium)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedAppIconWithProgressRing(
                icon = descriptor.icon,
                accentColor = descriptor.accentColor,
                task = installTask,
                justCompleted = justCompleted,
                size = 64.dp,
                iconRadius = 18.dp
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(listing.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = listing.developer,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "v$activeVersion • ${listing.sizeMb} MB • ${listing.filterCategory.label}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    InstallStatusBadge(
                        isInstalled = isInstalled,
                        isUpdated = isUpdated,
                        hasUpdate = hasUpdate,
                        updatedVersion = listing.updatedVersion,
                        task = installTask,
                        justCompleted = justCompleted
                    )
                }
            }
        }

        AnimatedInstallStatusSection(
            appId = listing.appId,
            task = installTask
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (installTask != null) {
                if (!isBatchUpdating) {
                    OutlinedButton(
                        onClick = onCancelInstall,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("play_detail_cancel")
                    ) {
                        Text("Cancel")
                    }
                }
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("play_detail_primary_action")
                ) {
                    Text(
                        if (installTask.phase == AppInstallPhase.DOWNLOADING) {
                            "${installTask.percent}%"
                        } else {
                            installTask.phase.shortLabel
                        }
                    )
                }
            } else {
                if (isInstalled && listing.isRemovable) {
                    OutlinedButton(
                        onClick = onUninstall,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("play_detail_uninstall")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Delete")
                    }
                }

                if (isInstalled && hasUpdate) {
                    Button(
                        onClick = onInstallOrUpdate,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("play_detail_update")
                    ) {
                        Text("Update")
                    }
                }

                Button(
                    onClick = { if (isInstalled) onOpenApp() else onInstallOrUpdate() },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("play_detail_primary_action")
                ) {
                    Text(if (isInstalled) "Open" else "Install")
                }
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("About this app", style = MaterialTheme.typography.titleSmall)
                Text(listing.description, style = MaterialTheme.typography.bodySmall)
            }
        }

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("What's new (v${listing.updatedVersion})", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = listing.whatsNew,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val officialUrl = listing.officialPlayUrl
        if (officialUrl != null) {
            OutlinedButton(
                onClick = { onOpenOfficialWeb(officialUrl) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("View on Google Play Web")
            }
        }
    }
}

@Composable
private fun PlayStoreManageView(
    state: PlayStoreUiState,
    onOpenDetails: (VirtualAppId) -> Unit,
    onOpenApp: (VirtualAppId) -> Unit,
    onUpdateApp: (VirtualAppId) -> Unit,
    onCancelInstall: (VirtualAppId) -> Unit,
    onRequestDelete: (PlayStoreListing) -> Unit,
    onUpdateAll: () -> Unit,
    onCancelUpdateAll: () -> Unit,
    onCheckUpdates: () -> Unit
) {
    val installedListings = PlayStoreCatalog.allListings.filter { it.appId in state.installedAppIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (state.pendingUpdateIds.isEmpty() && !state.isUpdatingAll) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.SystemUpdate
                            },
                            contentDescription = null,
                            tint = if (state.pendingUpdateIds.isEmpty() && !state.isUpdatingAll) {
                                StatusOnlineGreen
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                        Text(
                            text = when {
                                state.isUpdatingAll -> "Updating ${state.batchUpdateCompletedCount} of ${state.batchUpdateTotalCount} apps..."
                                state.pendingUpdateIds.isEmpty() -> "All Pro Edu apps are up to date"
                                else -> "${state.pendingUpdateIds.size} update(s) available"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    Text(
                        text = "${installedListings.size} installed apps  •  ${state.totalInstalledStorageMb} MB virtual package footprint",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val batchProgress = state.batchUpdateProgress
                    if (batchProgress != null) {
                        AnimatedDownloadShimmerBar(
                            progress = batchProgress,
                            height = 6.dp
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = onCheckUpdates,
                            enabled = !state.isUpdatingAll,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("play_manage_check_updates")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Check")
                        }
                        if (state.isUpdatingAll) {
                            OutlinedButton(
                                onClick = onCancelUpdateAll,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("play_manage_cancel_update_all")
                            ) {
                                Text("Cancel")
                            }
                        } else {
                            Button(
                                onClick = onUpdateAll,
                                enabled = state.pendingUpdateIds.isNotEmpty() && state.installTasks.isEmpty(),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("play_manage_update_all")
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text(
                                    if (state.pendingUpdateIds.isNotEmpty()) {
                                        "Update All (${state.pendingUpdateIds.size})"
                                    } else {
                                        "Update All"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        items(installedListings, key = { "manage_${it.appId.name}" }) { listing ->
            val hasUpdate = listing.appId in state.pendingUpdateIds
            val justCompleted = listing.appId in state.recentlyCompletedIds
            val installTask = state.installTasks[listing.appId]

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = if (installTask != null) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f))
                } else {
                    null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onOpenDetails(listing.appId) }
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnimatedAppIconWithProgressRing(
                            icon = listing.descriptor.icon,
                            accentColor = listing.descriptor.accentColor,
                            task = installTask,
                            justCompleted = justCompleted,
                            size = 42.dp,
                            iconRadius = 12.dp
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(listing.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${listing.sizeMb} MB",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                InstallStatusBadge(
                                    isInstalled = true,
                                    isUpdated = listing.appId in state.updatedAppIds,
                                    hasUpdate = hasUpdate,
                                    updatedVersion = listing.updatedVersion,
                                    task = installTask,
                                    justCompleted = justCompleted
                                )
                            }
                        }
                        if (listing.isRemovable && installTask == null) {
                            IconButton(
                                onClick = { onRequestDelete(listing) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("play_manage_delete_${listing.appId.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete ${listing.title}",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        if (installTask != null) {
                            if (!state.isUpdatingAll) {
                                OutlinedButton(
                                    onClick = { onCancelInstall(listing.appId) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Cancel", fontSize = 11.sp)
                                }
                            } else {
                                FilledTonalButton(
                                    onClick = {},
                                    enabled = false,
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(
                                        if (installTask.phase == AppInstallPhase.DOWNLOADING) {
                                            "${installTask.percent}%"
                                        } else {
                                            installTask.phase.shortLabel
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        } else if (hasUpdate) {
                            Button(
                                onClick = { onUpdateApp(listing.appId) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Update", fontSize = 12.sp)
                            }
                        } else {
                            FilledTonalButton(
                                onClick = { onOpenApp(listing.appId) },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("Open", fontSize = 12.sp)
                            }
                        }
                    }

                    AnimatedInstallStatusSection(
                        appId = listing.appId,
                        task = installTask
                    )
                }
            }
        }
    }
}
