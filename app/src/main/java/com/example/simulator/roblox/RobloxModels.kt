package com.example.simulator.roblox

import java.net.URI
import java.net.URLEncoder
import kotlin.math.pow
import kotlin.math.roundToLong

enum class RobloxTab(val label: String) {
    ARCADE("Arcade"),
    DISCOVER("Roblox.com"),
    SAVED("Saved")
}

enum class ArcadeGameId(
    val title: String,
    val genre: String,
    val description: String,
    val badgeLabel: String
) {
    OBBY_RUNNER(
        title = "Mega Obby Dash",
        genre = "Obby • Parkour",
        description = "Sprint, jump & double-jump across neon stages while dodging laser spikes.",
        badgeLabel = "60 FPS Canvas"
    ),
    BRICK_TYCOON(
        title = "Brick Factory Tycoon",
        genre = "Tycoon • Builder",
        description = "Mine bricks, automate droppers & conveyors, and trigger Rebirth multipliers.",
        badgeLabel = "Auto-Save"
    ),
    TILE_SURVIVOR(
        title = "Color Block Drop",
        genre = "Survival • Arena",
        description = "Reach the target color tile before the countdown hits zero and the floor drops.",
        badgeLabel = "Timed Reflex"
    ),
    NEON_TOWER(
        title = "Tower of Neon Climber",
        genre = "Tower • Parkour",
        description = "Scale rotating neon floors, hit safety checkpoints, and reach the summit halo.",
        badgeLabel = "Vertical 3D"
    )
}

enum class RobloxCatalogGenre(val label: String) {
    ALL("All"),
    FEATURED("Popular"),
    OBBY("Obby"),
    TYCOON("Tycoon"),
    SURVIVAL("Survival"),
    ADVENTURE("Adventure")
}

enum class Roblox3DSceneTheme {
    OBBY_PARKOUR,
    FACTORY_TYCOON,
    COLOR_ARENA,
    NEON_TOWER,
    CITY_RP,
    SPEED_ORB
}

enum class Roblox3DLighting(val label: String) {
    NEON_NIGHT("Neon"),
    SUNSET("Sunset"),
    DAYLIGHT("Daylight")
}

enum class Roblox3DCameraPreset(
    val label: String,
    val yawDeg: Float,
    val pitchDeg: Float,
    val zoom: Float
) {
    ISOMETRIC("Iso", 38f, 25f, 1.02f),
    FRONT("Front", 4f, 14f, 1.08f),
    TOP_DOWN("Top", 42f, 64f, 0.94f)
}

data class RobloxExperienceItem(
    val id: String,
    val title: String,
    val creator: String,
    val genre: RobloxCatalogGenre,
    val genreTag: String,
    val activePlayersCount: Int,
    val activePlayersLabel: String,
    val likePercent: Int,
    val visitsLabel: String,
    val isFeatured: Boolean,
    val playableGameId: ArcadeGameId,
    val sceneTheme: Roblox3DSceneTheme,
    val accentHex: Long,
    val description: String,
    val highlights: List<String>,
    val robloxWebUrl: String
)

object RobloxExperienceCatalog {
    val items: List<RobloxExperienceItem> = listOf(
        RobloxExperienceItem(
            id = "tower_of_neon",
            title = "Tower of Neon Climber",
            creator = "Pro Edu Studios",
            genre = RobloxCatalogGenre.OBBY,
            genreTag = "Tower • Parkour",
            activePlayersCount = 192_600,
            activePlayersLabel = "192.6K",
            likePercent = 96,
            visitsLabel = "1.4B+",
            isFeatured = true,
            playableGameId = ArcadeGameId.NEON_TOWER,
            sceneTheme = Roblox3DSceneTheme.NEON_TOWER,
            accentHex = 0xFF8B5CF6,
            description = "Climb towering neon voxel stages, bounce across glowing jump pads, and race to the summit crown without falling.",
            highlights = listOf("Checkpoints", "Moving Floors", "3D Preview"),
            robloxWebUrl = "https://www.roblox.com/discover/?Keyword=tower+of+hell"
        ),
        RobloxExperienceItem(
            id = "mega_obby_dash",
            title = "Mega Obby Dash",
            creator = "SkyStudios",
            genre = RobloxCatalogGenre.OBBY,
            genreTag = "Obby • Runner",
            activePlayersCount = 148_200,
            activePlayersLabel = "148.2K",
            likePercent = 94,
            visitsLabel = "890M+",
            isFeatured = true,
            playableGameId = ArcadeGameId.OBBY_RUNNER,
            sceneTheme = Roblox3DSceneTheme.OBBY_PARKOUR,
            accentHex = 0xFFEF4444,
            description = "Double-jump across floating stud bridges, dodge laser spikes, and collect golden stars in a high-speed obby.",
            highlights = listOf("60 FPS Canvas", "Double Jump", "Laser Hazards"),
            robloxWebUrl = "https://www.roblox.com/discover/?Keyword=mega+obby"
        ),
        RobloxExperienceItem(
            id = "color_block_drop",
            title = "Color Block Drop",
            creator = "BloxArena Labs",
            genre = RobloxCatalogGenre.SURVIVAL,
            genreTag = "Survival • Arena",
            activePlayersCount = 115_000,
            activePlayersLabel = "115.0K",
            likePercent = 95,
            visitsLabel = "620M+",
            isFeatured = true,
            playableGameId = ArcadeGameId.TILE_SURVIVOR,
            sceneTheme = Roblox3DSceneTheme.COLOR_ARENA,
            accentHex = 0xFF10B981,
            description = "Spot the target color tile and dash to safety before the countdown ends and the rest of the 3D arena collapses.",
            highlights = listOf("Timed Reflex", "Dynamic Rounds", "Streak Bonus"),
            robloxWebUrl = "https://www.roblox.com/discover/?Keyword=color+block"
        ),
        RobloxExperienceItem(
            id = "brick_factory_tycoon",
            title = "Brick Factory Tycoon",
            creator = "StudWorks Interactive",
            genre = RobloxCatalogGenre.TYCOON,
            genreTag = "Tycoon • Builder",
            activePlayersCount = 84_500,
            activePlayersLabel = "84.5K",
            likePercent = 92,
            visitsLabel = "430M+",
            isFeatured = true,
            playableGameId = ArcadeGameId.BRICK_TYCOON,
            sceneTheme = Roblox3DSceneTheme.FACTORY_TYCOON,
            accentHex = 0xFF6366F1,
            description = "Construct brick droppers, turbo conveyors, and fusion reactors to build a mega factory and unlock Rebirth multipliers.",
            highlights = listOf("Auto-Save", "Rebirth Boost", "Idle Income"),
            robloxWebUrl = "https://www.roblox.com/discover/?Keyword=tycoon"
        ),
        RobloxExperienceItem(
            id = "bloxhaven_sky_city",
            title = "Bloxhaven Sky City RP",
            creator = "MetroBlox",
            genre = RobloxCatalogGenre.ADVENTURE,
            genreTag = "Adventure • City",
            activePlayersCount = 210_400,
            activePlayersLabel = "210.4K",
            likePercent = 91,
            visitsLabel = "2.1B+",
            isFeatured = false,
            playableGameId = ArcadeGameId.OBBY_RUNNER,
            sceneTheme = Roblox3DSceneTheme.CITY_RP,
            accentHex = 0xFF3B82F6,
            description = "Explore rooftop skylines, neon penthouses, and elevated transit tracks in an interactive voxel metropolis.",
            highlights = listOf("Skyline World", "Parkour Rooftops", "Interactive 3D"),
            robloxWebUrl = "https://www.roblox.com/discover/?Keyword=brookhaven"
        ),
        RobloxExperienceItem(
            id = "cyber_orb_speedrun",
            title = "Cyber Orb Speedrun",
            creator = "Vortex Arcade",
            genre = RobloxCatalogGenre.ADVENTURE,
            genreTag = "Speedrun • Neon",
            activePlayersCount = 67_900,
            activePlayersLabel = "67.9K",
            likePercent = 93,
            visitsLabel = "290M+",
            isFeatured = false,
            playableGameId = ArcadeGameId.NEON_TOWER,
            sceneTheme = Roblox3DSceneTheme.SPEED_ORB,
            accentHex = 0xFF22D3EE,
            description = "Boost up futuristic neon spirals and race the vertical clock through laser gates and cyber energy rings.",
            highlights = listOf("Cyber Rings", "Vertical Dash", "3D Orbit View"),
            robloxWebUrl = "https://www.roblox.com/discover/?Keyword=speed+run"
        )
    )

    fun byId(id: String): RobloxExperienceItem? = items.firstOrNull { it.id == id }

    fun filter(
        query: String,
        genre: RobloxCatalogGenre,
        favoriteIds: Set<String> = emptySet(),
        favoritesOnly: Boolean = false
    ): List<RobloxExperienceItem> {
        val trimmed = query.trim().lowercase()
        return items.filter { item ->
            val matchesFavorites = !favoritesOnly || item.id in favoriteIds
            val matchesGenre = when (genre) {
                RobloxCatalogGenre.ALL -> true
                RobloxCatalogGenre.FEATURED -> item.isFeatured
                else -> item.genre == genre
            }
            val matchesQuery = trimmed.isEmpty() ||
                item.title.lowercase().contains(trimmed) ||
                item.creator.lowercase().contains(trimmed) ||
                item.genreTag.lowercase().contains(trimmed) ||
                item.description.lowercase().contains(trimmed)
            matchesFavorites && matchesGenre && matchesQuery
        }
    }
}

data class RobloxWebShortcut(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String
)

object OfficialRobloxShortcuts {
    val items: List<RobloxWebShortcut> = listOf(
        RobloxWebShortcut(
            id = "discover",
            title = "Discover",
            subtitle = "Official Roblox experiences directory",
            url = "https://www.roblox.com/discover"
        ),
        RobloxWebShortcut(
            id = "charts",
            title = "Charts",
            subtitle = "Official Roblox top charts",
            url = "https://www.roblox.com/charts"
        ),
        RobloxWebShortcut(
            id = "catalog",
            title = "Catalog",
            subtitle = "Official avatar marketplace",
            url = "https://www.roblox.com/catalog"
        ),
        RobloxWebShortcut(
            id = "create",
            title = "Create",
            subtitle = "Roblox Creator Hub & Studio docs",
            url = "https://create.roblox.com"
        ),
        RobloxWebShortcut(
            id = "login",
            title = "Sign In",
            subtitle = "Roblox account sign-in portal",
            url = "https://www.roblox.com/login"
        )
    )
}

data class SavedRobloxBookmark(
    val id: String,
    val title: String,
    val url: String,
    val savedAtMillis: Long
)

data class TycoonState(
    val bricks: Long = 0L,
    val lifetimeBricks: Long = 0L,
    val tapLevel: Int = 1,
    val dropperCount: Int = 0,
    val conveyorCount: Int = 0,
    val reactorCount: Int = 0,
    val rebirths: Int = 0
) {
    fun rebirthMultiplier(): Long = 1L + rebirths.toLong()

    fun bricksPerTap(): Long {
        val base = 1L + (tapLevel - 1).coerceAtLeast(0).toLong() * 2L
        return base * rebirthMultiplier()
    }

    fun bricksPerSecond(): Long {
        val base = dropperCount.toLong() * 2L +
            conveyorCount.toLong() * 12L +
            reactorCount.toLong() * 60L
        return base * rebirthMultiplier()
    }

    fun tapUpgradeCost(): Long {
        val exp = (tapLevel - 1).coerceIn(0, 30)
        return (15.0 * 1.45.pow(exp)).roundToLong().coerceAtLeast(15L)
    }

    fun dropperCost(): Long {
        val exp = dropperCount.coerceIn(0, 35)
        return (25.0 * 1.32.pow(exp)).roundToLong().coerceAtLeast(25L)
    }

    fun conveyorCost(): Long {
        val exp = conveyorCount.coerceIn(0, 30)
        return (160.0 * 1.36.pow(exp)).roundToLong().coerceAtLeast(160L)
    }

    fun reactorCost(): Long {
        val exp = reactorCount.coerceIn(0, 25)
        return (900.0 * 1.42.pow(exp)).roundToLong().coerceAtLeast(900L)
    }

    fun rebirthThreshold(): Long {
        val factor = (rebirths + 1).toLong()
        return 2500L * factor * factor
    }

    fun canRebirth(): Boolean = bricks >= rebirthThreshold()
}

object RobloxFormatters {
    fun formatCompact(value: Long): String {
        val absVal = kotlin.math.abs(value)
        return when {
            absVal >= 1_000_000_000L -> String.format("%.1fB", value / 1_000_000_000.0)
            absVal >= 1_000_000L -> String.format("%.1fM", value / 1_000_000.0)
            absVal >= 1_000L -> String.format("%.1fK", value / 1_000.0)
            else -> value.toString()
        }.replace(".0K", "K").replace(".0M", "M").replace(".0B", "B")
    }
}

object RobloxUrlHelper {
    const val DISCOVER_HOME_URL = "https://www.roblox.com/discover"

    fun buildSearchUrl(query: String): String {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return DISCOVER_HOME_URL
        if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            return if (isSafeWebUrl(trimmed)) trimmed else DISCOVER_HOME_URL
        }
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        return "https://www.roblox.com/discover/?Keyword=$encoded"
    }

    fun isSafeWebUrl(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    fun isTrustedRobloxDomain(url: String): Boolean {
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase().orEmpty()
        return host == "roblox.com" ||
            host.endsWith(".roblox.com") ||
            host == "rbxcdn.com" ||
            host.endsWith(".rbxcdn.com")
    }

    fun extractHost(url: String): String {
        val uri = runCatching { URI(url.trim()) }.getOrNull()
        return uri?.host?.removePrefix("www.").orEmpty().ifBlank { "roblox.com" }
    }
}

data class RobloxUiState(
    val selectedTab: RobloxTab = RobloxTab.ARCADE,
    val activeArcadeGame: ArcadeGameId? = null,
    val obbyBestScore: Int = 0,
    val obbyLastCoins: Int = 0,
    val survivorBestRound: Int = 0,
    val towerBestHeight: Int = 0,
    val tycoon: TycoonState = TycoonState(),
    val catalogSearchQuery: String = "",
    val selectedCatalogGenre: RobloxCatalogGenre = RobloxCatalogGenre.ALL,
    val showFavoriteExperiencesOnly: Boolean = false,
    val favoriteExperienceIds: Set<String> = emptySet(),
    val selectedExperienceId: String? = null,
    val portalUrl: String = RobloxUrlHelper.DISCOVER_HOME_URL,
    val portalTitle: String = "Roblox Discover",
    val portalSearchInput: String = "",
    val portalLoading: Boolean = false,
    val portalProgress: Int = 0,
    val portalCanGoBack: Boolean = false,
    val portalCanGoForward: Boolean = false,
    val portalError: String? = null,
    val bookmarks: List<SavedRobloxBookmark> = emptyList(),
    val statusNotice: String? = null
) {
    val isCurrentPortalBookmarked: Boolean
        get() = bookmarks.any { it.url.equals(portalUrl, ignoreCase = true) }

    val selectedExperience: RobloxExperienceItem?
        get() = selectedExperienceId?.let { RobloxExperienceCatalog.byId(it) }

    val featuredExperiences: List<RobloxExperienceItem>
        get() = RobloxExperienceCatalog.items.filter { it.isFeatured }

    val filteredExperiences: List<RobloxExperienceItem>
        get() = RobloxExperienceCatalog.filter(
            query = catalogSearchQuery,
            genre = selectedCatalogGenre,
            favoriteIds = favoriteExperienceIds,
            favoritesOnly = showFavoriteExperiencesOnly
        )
}
