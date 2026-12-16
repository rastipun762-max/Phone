package com.example.simulator.playstore

import com.example.simulator.model.AppCatalog
import com.example.simulator.model.AppCategory
import com.example.simulator.model.VirtualAppDescriptor
import com.example.simulator.model.VirtualAppId
import java.net.URI
import java.net.URLEncoder

enum class PlayStoreTab(val label: String) {
    STORE("Store"),
    MANAGE("Manage"),
    WEB("Play Web")
}

enum class PlayStoreFilter(val label: String) {
    ALL("All"),
    GAMES("Games"),
    GOOGLE("Google"),
    TOOLS("Tools"),
    PRODUCTIVITY("Productivity")
}

data class PlayStoreListing(
    val appId: VirtualAppId,
    val title: String,
    val developer: String,
    val filterCategory: PlayStoreFilter,
    val sizeMb: Int,
    val version: String,
    val updatedVersion: String,
    val description: String,
    val whatsNew: String,
    val isRemovable: Boolean,
    val officialPlayUrl: String?
) {
    val descriptor: VirtualAppDescriptor
        get() = AppCatalog.byId(appId)
}

data class PlayWebShortcut(
    val id: String,
    val label: String,
    val url: String
)

object PlayStoreCatalog {
    val coreNonRemovableIds: Set<VirtualAppId> = setOf(
        VirtualAppId.PLAY_STORE,
        VirtualAppId.SETTINGS
    )

    val defaultPendingUpdates: Set<VirtualAppId> = VirtualAppId.entries.toSet()

    val webShortcuts: List<PlayWebShortcut> = listOf(
        PlayWebShortcut("apps", "Apps", "https://play.google.com/store/apps"),
        PlayWebShortcut("games", "Games", "https://play.google.com/store/games"),
        PlayWebShortcut("charts", "Top Charts", "https://play.google.com/store/apps/top"),
        PlayWebShortcut("kids", "Teacher Approved", "https://play.google.com/store/apps/category/FAMILY")
    )

    val listings: List<PlayStoreListing> = listOf(
        PlayStoreListing(
            appId = VirtualAppId.ROBLOX,
            title = "Roblox Games",
            developer = "Pro Edu Arcade + Roblox.com",
            filterCategory = PlayStoreFilter.GAMES,
            sizeMb = 64,
            version = "2.640.1",
            updatedVersion = "2.652.0",
            description = "Play built-in Mega Obby Dash, Brick Factory Tycoon, and Color Block Drop or browse official Roblox.com discovery.",
            whatsNew = "Smoother 60 FPS Obby physics, Brick Factory Prestige scaling, and hardened Roblox.com WebView portal.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.roblox.client"
        ),
        PlayStoreListing(
            appId = VirtualAppId.CHROME,
            title = "Chrome Browser",
            developer = "Pro Edu Web Suite",
            filterCategory = PlayStoreFilter.GOOGLE,
            sizeMb = 48,
            version = "131.0.2",
            updatedVersion = "132.0.0",
            description = "Multi-tab mobile browser with bookmarks, private incognito cleanup, TLS hardening, and renderer crash recovery.",
            whatsNew = "Added renderer process recovery and improved private tab memory cleanup.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.android.chrome"
        ),
        PlayStoreListing(
            appId = VirtualAppId.YOUTUBE,
            title = "YouTube",
            developer = "Pro Edu Media",
            filterCategory = PlayStoreFilter.GOOGLE,
            sizeMb = 42,
            version = "19.47.1",
            updatedVersion = "19.50.0",
            description = "Watch videos, explore recommendations, search channels, and seamlessly switch between native feed and mobile web.",
            whatsNew = "Improved embedded player reliability and crash-safe WebView playback.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.youtube"
        ),
        PlayStoreListing(
            appId = VirtualAppId.CALCULATOR,
            title = "Scientific Calculator",
            developer = "Pro Edu Math Tools",
            filterCategory = PlayStoreFilter.TOOLS,
            sizeMb = 12,
            version = "4.2.0",
            updatedVersion = "4.3.1",
            description = "Standard and Scientific calculator with DEG/RAD trig, logarithms, factorials, EE scientific notation, memory, and history.",
            whatsNew = "Added horizontal scientific keypad scroll, hardware keyboard support, and 1/x reciprocal.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.calculator"
        ),
        PlayStoreListing(
            appId = VirtualAppId.CAMERA,
            title = "Pro Camera",
            developer = "Pro Edu Imaging",
            filterCategory = PlayStoreFilter.TOOLS,
            sizeMb = 29,
            version = "3.8.0",
            updatedVersion = "3.9.0",
            description = "Dual-mode CameraX live capture and Virtual Studio simulation with filters, aspect ratios, timer, and EV exposure.",
            whatsNew = "Added 5 studio simulation scenes with JPEG export directly to Gallery.",
            isRemovable = true,
            officialPlayUrl = null
        ),
        PlayStoreListing(
            appId = VirtualAppId.GALLERY,
            title = "Gallery",
            developer = "Pro Edu Imaging",
            filterCategory = PlayStoreFilter.TOOLS,
            sizeMb = 18,
            version = "2.4.0",
            updatedVersion = "2.5.0",
            description = "Review captured photos, inspect EXIF metadata, favorite highlights, and manage saved virtual camera snapshots.",
            whatsNew = "Favorites filter and instant detail metadata inspector.",
            isRemovable = true,
            officialPlayUrl = null
        ),
        PlayStoreListing(
            appId = VirtualAppId.NOTES,
            title = "Notes",
            developer = "Pro Edu Workspace",
            filterCategory = PlayStoreFilter.PRODUCTIVITY,
            sizeMb = 9,
            version = "1.9.4",
            updatedVersion = "2.0.1",
            description = "Fast virtual scratchpad preserved seamlessly while multitasking across apps in the Pro Edu smartphone shell.",
            whatsNew = "Lighter launch footprint and theme-adaptive surface cards.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.keep"
        ),
        PlayStoreListing(
            appId = VirtualAppId.TRANSLATE,
            title = "Translate",
            developer = "Pro Edu Language",
            filterCategory = PlayStoreFilter.GOOGLE,
            sizeMb = 24,
            version = "8.14.0",
            updatedVersion = "8.18.0",
            description = "Quick multilingual companion integrated with your Pro Edu device regional locale preferences.",
            whatsNew = "Updated regional locale presets alignment.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.translate"
        ),
        PlayStoreListing(
            appId = VirtualAppId.MAPS,
            title = "Maps",
            developer = "Pro Edu Geo",
            filterCategory = PlayStoreFilter.GOOGLE,
            sizeMb = 54,
            version = "11.150.0",
            updatedVersion = "11.155.0",
            description = "Regional location overview and virtual route preview synced with your selected smartphone timezone and region.",
            whatsNew = "Synchronized country formatting and measurement units.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.maps"
        ),
        PlayStoreListing(
            appId = VirtualAppId.DRIVE,
            title = "Drive",
            developer = "Pro Edu Cloud",
            filterCategory = PlayStoreFilter.GOOGLE,
            sizeMb = 33,
            version = "2.24.4",
            updatedVersion = "2.25.0",
            description = "Cloud document space inside the Pro Edu virtual smartphone shell.",
            whatsNew = "Updated Material 3 launcher card.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.docs"
        ),
        PlayStoreListing(
            appId = VirtualAppId.CALENDAR,
            title = "Calendar",
            developer = "Pro Edu Workspace",
            filterCategory = PlayStoreFilter.PRODUCTIVITY,
            sizeMb = 16,
            version = "2026.44",
            updatedVersion = "2026.48",
            description = "Date, week, and schedule preview aligned with your device timezone and regional date format.",
            whatsNew = "Syncs automatically with Settings timezone changes.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.calendar"
        ),
        PlayStoreListing(
            appId = VirtualAppId.FILES,
            title = "Files",
            developer = "Pro Edu Storage",
            filterCategory = PlayStoreFilter.PRODUCTIVITY,
            sizeMb = 14,
            version = "1.5.2",
            updatedVersion = "1.6.0",
            description = "Organize device documents, folders, and captured media cleanly.",
            whatsNew = "Cleaner storage inspector layout.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.nbu.files"
        ),
        PlayStoreListing(
            appId = VirtualAppId.CLOCK,
            title = "Clock",
            developer = "Pro Edu Utilities",
            filterCategory = PlayStoreFilter.TOOLS,
            sizeMb = 11,
            version = "7.9.0",
            updatedVersion = "7.10.0",
            description = "Live regional clock readout tracking seconds, date format, 12/24-hour mode, and active timezone.",
            whatsNew = "Millisecond-accurate live status ticker.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.deskclock"
        ),
        PlayStoreListing(
            appId = VirtualAppId.CONTACTS,
            title = "Contacts",
            developer = "Pro Edu People",
            filterCategory = PlayStoreFilter.PRODUCTIVITY,
            sizeMb = 13,
            version = "4.42.0",
            updatedVersion = "4.45.0",
            description = "Manage people, quick call shortcuts, and regional phone formatting.",
            whatsNew = "Refined Material 3 layout.",
            isRemovable = true,
            officialPlayUrl = "https://play.google.com/store/apps/details?id=com.google.android.contacts"
        ),
        PlayStoreListing(
            appId = VirtualAppId.PLAY_STORE,
            title = "Google Play Store",
            developer = "Pro Edu Store Services",
            filterCategory = PlayStoreFilter.GOOGLE,
            sizeMb = 28,
            version = "44.2.18",
            updatedVersion = "44.2.19",
            description = "Browse, update, and manage all apps, games, and web portals across your Pro Edu virtual smartphone.",
            whatsNew = "Faster parallel batch verification and Play Protect delta patches.",
            isRemovable = false,
            officialPlayUrl = "https://play.google.com/store/apps"
        ),
        PlayStoreListing(
            appId = VirtualAppId.SETTINGS,
            title = "Settings",
            developer = "Pro Edu OS",
            filterCategory = PlayStoreFilter.TOOLS,
            sizeMb = 22,
            version = "15.0",
            updatedVersion = "15.1",
            description = "Configure region, timezone, wallpaper, dark/light theme, sound profiles, battery display, and network diagnostics.",
            whatsNew = "Integrated live battery inspector, OLED dark theme, and quick theme sync.",
            isRemovable = false,
            officialPlayUrl = null
        )
    )

    val allListings: List<PlayStoreListing> by lazy {
        val existingIds = listings.map { it.appId }.toSet()
        val generatedRemaining = AppCatalog.allApps
            .filter { it.id !in existingIds }
            .map { desc ->
                val filter = when (desc.category) {
                    AppCategory.GAMES -> PlayStoreFilter.GAMES
                    AppCategory.GOOGLE -> PlayStoreFilter.GOOGLE
                    AppCategory.PRODUCTIVITY -> PlayStoreFilter.PRODUCTIVITY
                    AppCategory.UTILITIES, AppCategory.SYSTEM, AppCategory.ALL -> PlayStoreFilter.TOOLS
                }
                PlayStoreListing(
                    appId = desc.id,
                    title = desc.name,
                    developer = "Pro Edu Suite",
                    filterCategory = filter,
                    sizeMb = 15,
                    version = "1.4.0",
                    updatedVersion = "1.5.0",
                    description = desc.summary,
                    whatsNew = "Optimized for Pro Edu virtual smartphone shell.",
                    isRemovable = desc.id !in coreNonRemovableIds,
                    officialPlayUrl = null
                )
            }
        listings + generatedRemaining
    }

    fun byId(appId: VirtualAppId): PlayStoreListing =
        allListings.first { it.appId == appId }
}

object PlayStoreUrlHelper {
    const val PLAY_WEB_HOME = "https://play.google.com/store/apps"

    fun buildSearchUrl(query: String): String {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return PLAY_WEB_HOME
        if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return if (isSafeWebUrl(trimmed)) trimmed else PLAY_WEB_HOME
        }
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        return "https://play.google.com/store/search?q=$encoded&c=apps"
    }

    fun isSafeWebUrl(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    fun extractHost(url: String): String {
        val uri = runCatching { URI(url.trim()) }.getOrNull()
        return uri?.host?.removePrefix("www.").orEmpty().ifBlank { "play.google.com" }
    }
}

enum class AutoUpdatePolicy(val label: String, val subtitle: String) {
    WIFI_ONLY("Over Wi-Fi only", "Auto-update apps when connected to Wi-Fi"),
    ANY_NETWORK("Over any network", "Data charges may apply"),
    DISABLED("Don't auto-update", "Update apps manually only");

    companion object {
        fun fromName(name: String?): AutoUpdatePolicy =
            entries.firstOrNull { it.name == name } ?: WIFI_ONLY
    }
}

data class UpdateHistoryRecord(
    val appId: VirtualAppId,
    val appTitle: String,
    val fromVersion: String,
    val toVersion: String,
    val sizeMb: Int,
    val updatedAtLabel: String
)

enum class AppInstallPhase(val shortLabel: String) {
    PENDING("Pending"),
    DOWNLOADING("Downloading"),
    VERIFYING("Verifying"),
    INSTALLING("Installing")
}

data class AppInstallProgress(
    val phase: AppInstallPhase,
    val progress: Float,
    val downloadedMb: Float,
    val totalMb: Int,
    val speedMbps: Float,
    val isUpdate: Boolean
) {
    val percent: Int
        get() = (progress.coerceIn(0f, 1f) * 100f).toInt()

    val isIndeterminate: Boolean
        get() = phase != AppInstallPhase.DOWNLOADING

    fun statusSummary(): String = when (phase) {
        AppInstallPhase.PENDING -> "Waiting for download..."
        AppInstallPhase.DOWNLOADING -> {
            val dl = String.format(java.util.Locale.US, "%.1f", downloadedMb.coerceAtMost(totalMb.toFloat()))
            val spd = String.format(java.util.Locale.US, "%.1f", speedMbps)
            "$percent%  •  $dl / $totalMb MB  •  $spd MB/s"
        }
        AppInstallPhase.VERIFYING -> "Verifying package signature..."
        AppInstallPhase.INSTALLING -> if (isUpdate) "Installing update..." else "Installing to launcher..."
    }
}

object PlayStoreVersionHelper {
    /**
     * Computes a clean semantic version string shifted by [wave] release cycles
     * so repeated "Check for updates" & "Update All" runs advance versions realistically.
     */
    fun versionForWave(baseVersion: String, wave: Int): String {
        if (wave <= 0) return baseVersion
        val parts = baseVersion.split(".")
        if (parts.isEmpty()) return "$baseVersion.$wave"
        val mutable = parts.toMutableList()
        val lastIdx = mutable.lastIndex
        val lastNum = mutable[lastIdx].toIntOrNull()
        return if (lastNum != null) {
            mutable[lastIdx] = (lastNum + wave).toString()
            mutable.joinToString(".")
        } else {
            "$baseVersion.$wave"
        }
    }
}

data class PlayStoreUiState(
    val selectedTab: PlayStoreTab = PlayStoreTab.STORE,
    val searchQuery: String = "",
    val selectedFilter: PlayStoreFilter = PlayStoreFilter.ALL,
    val selectedDetailAppId: VirtualAppId? = null,
    val installedAppIds: Set<VirtualAppId> = VirtualAppId.entries.toSet(),
    val installTasks: Map<VirtualAppId, AppInstallProgress> = emptyMap(),
    val recentlyCompletedIds: Set<VirtualAppId> = emptySet(),
    val updatedAppIds: Set<VirtualAppId> = emptySet(),
    val pendingUpdateIds: Set<VirtualAppId> = PlayStoreCatalog.defaultPendingUpdates,
    val updateWave: Int = 0,
    val isCheckingForUpdates: Boolean = false,
    val lastCheckedLabel: String = "Just now",
    val autoUpdatePolicy: AutoUpdatePolicy = AutoUpdatePolicy.WIFI_ONLY,
    val updateHistory: List<UpdateHistoryRecord> = emptyList(),
    val playStoreBuildVersion: String = "44.2.18",
    val playStoreHasSelfUpdate: Boolean = true,
    val isUpdatingPlayStore: Boolean = false,
    val isUpdatingAll: Boolean = false,
    val batchUpdateCompletedCount: Int = 0,
    val batchUpdateTotalCount: Int = 0,
    val batchActiveSubProgress: Float = 0f,
    val batchActiveAppTitle: String? = null,
    val batchTotalMb: Int = 0,
    val batchCompletedMb: Int = 0,
    val webUrl: String = PlayStoreUrlHelper.PLAY_WEB_HOME,
    val webTitle: String = "Google Play",
    val webSearchInput: String = "",
    val webLoading: Boolean = false,
    val webProgress: Int = 0,
    val webCanGoBack: Boolean = false,
    val webCanGoForward: Boolean = false,
    val webError: String? = null,
    val statusBanner: String? = null
) {
    val installingProgress: Map<VirtualAppId, Float>
        get() = installTasks.mapValues { it.value.progress }

    fun currentVersionOf(listing: PlayStoreListing): String {
        if (listing.appId == VirtualAppId.PLAY_STORE) return playStoreBuildVersion
        val isUpdated = listing.appId in updatedAppIds
        val base = if (isUpdated) listing.updatedVersion else listing.version
        return PlayStoreVersionHelper.versionForWave(base, updateWave)
    }

    fun targetUpdateVersionOf(listing: PlayStoreListing): String {
        if (listing.appId == VirtualAppId.PLAY_STORE) {
            return if (playStoreHasSelfUpdate) {
                PlayStoreVersionHelper.versionForWave(playStoreBuildVersion, 1)
            } else {
                playStoreBuildVersion
            }
        }
        val waveShift = if (listing.appId in updatedAppIds) updateWave + 1 else updateWave
        return PlayStoreVersionHelper.versionForWave(listing.updatedVersion, waveShift)
    }

    val pendingUpdateListings: List<PlayStoreListing>
        get() = PlayStoreCatalog.allListings.filter {
            it.appId in installedAppIds && it.appId in pendingUpdateIds
        }

    val pendingUpdateTotalMb: Int
        get() = pendingUpdateListings.sumOf { it.sizeMb }

    val filteredListings: List<PlayStoreListing>
        get() {
            val q = searchQuery.trim().lowercase()
            return PlayStoreCatalog.allListings.filter { item ->
                val matchesCat = selectedFilter == PlayStoreFilter.ALL || item.filterCategory == selectedFilter
                val matchesQuery = q.isEmpty() ||
                    item.title.lowercase().contains(q) ||
                    item.developer.lowercase().contains(q) ||
                    item.description.lowercase().contains(q)
                matchesCat && matchesQuery
            }
        }

    val totalInstalledStorageMb: Int
        get() = PlayStoreCatalog.allListings
            .filter { it.appId in installedAppIds }
            .sumOf { it.sizeMb }

    val batchUpdateProgress: Float?
        get() = if (isUpdatingAll && batchUpdateTotalCount > 0) {
            ((batchUpdateCompletedCount.toFloat() + batchActiveSubProgress.coerceIn(0f, 1f)) /
                batchUpdateTotalCount.toFloat()).coerceIn(0.03f, 1f)
        } else {
            null
        }
}
