package com.example.simulator.roblox

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val Context.robloxDataStore by preferencesDataStore(name = "pro_edu_roblox_prefs")

data class PersistedRobloxProgress(
    val obbyBestScore: Int = 0,
    val obbyLastCoins: Int = 0,
    val survivorBestRound: Int = 0,
    val towerBestHeight: Int = 0,
    val favoriteExperienceIds: Set<String> = emptySet(),
    val tycoon: TycoonState = TycoonState(),
    val bookmarks: List<SavedRobloxBookmark> = emptyList()
)

class RobloxRepository(private val context: Context) {

    private object Keys {
        val OBBY_BEST_SCORE = intPreferencesKey("obby_best_score")
        val OBBY_LAST_COINS = intPreferencesKey("obby_last_coins")
        val SURVIVOR_BEST_ROUND = intPreferencesKey("survivor_best_round")
        val TOWER_BEST_HEIGHT = intPreferencesKey("tower_best_height")
        val FAVORITE_EXPERIENCES = stringSetPreferencesKey("roblox_favorite_experiences")
        val TYCOON_BRICKS = longPreferencesKey("tycoon_bricks")
        val TYCOON_LIFETIME = longPreferencesKey("tycoon_lifetime_bricks")
        val TYCOON_TAP_LEVEL = intPreferencesKey("tycoon_tap_level")
        val TYCOON_DROPPERS = intPreferencesKey("tycoon_droppers")
        val TYCOON_CONVEYORS = intPreferencesKey("tycoon_conveyors")
        val TYCOON_REACTORS = intPreferencesKey("tycoon_reactors")
        val TYCOON_REBIRTHS = intPreferencesKey("tycoon_rebirths")
        val BOOKMARKS_JSON = stringPreferencesKey("roblox_bookmarks_json")
    }

    suspend fun loadProgress(): PersistedRobloxProgress = withContext(Dispatchers.IO) {
        val prefs = context.robloxDataStore.data.first()
        val tycoon = TycoonState(
            bricks = (prefs[Keys.TYCOON_BRICKS] ?: 0L).coerceAtLeast(0L),
            lifetimeBricks = (prefs[Keys.TYCOON_LIFETIME] ?: 0L).coerceAtLeast(0L),
            tapLevel = (prefs[Keys.TYCOON_TAP_LEVEL] ?: 1).coerceAtLeast(1),
            dropperCount = (prefs[Keys.TYCOON_DROPPERS] ?: 0).coerceAtLeast(0),
            conveyorCount = (prefs[Keys.TYCOON_CONVEYORS] ?: 0).coerceAtLeast(0),
            reactorCount = (prefs[Keys.TYCOON_REACTORS] ?: 0).coerceAtLeast(0),
            rebirths = (prefs[Keys.TYCOON_REBIRTHS] ?: 0).coerceAtLeast(0)
        )
        val bookmarks = parseBookmarks(prefs[Keys.BOOKMARKS_JSON].orEmpty())
        PersistedRobloxProgress(
            obbyBestScore = (prefs[Keys.OBBY_BEST_SCORE] ?: 0).coerceAtLeast(0),
            obbyLastCoins = (prefs[Keys.OBBY_LAST_COINS] ?: 0).coerceAtLeast(0),
            survivorBestRound = (prefs[Keys.SURVIVOR_BEST_ROUND] ?: 0).coerceAtLeast(0),
            towerBestHeight = (prefs[Keys.TOWER_BEST_HEIGHT] ?: 0).coerceAtLeast(0),
            favoriteExperienceIds = prefs[Keys.FAVORITE_EXPERIENCES] ?: emptySet(),
            tycoon = tycoon,
            bookmarks = bookmarks
        )
    }

    suspend fun saveHighScores(
        obbyBestScore: Int,
        obbyLastCoins: Int,
        survivorBestRound: Int,
        towerBestHeight: Int = 0
    ) = withContext(Dispatchers.IO) {
        context.robloxDataStore.edit { prefs ->
            prefs[Keys.OBBY_BEST_SCORE] = obbyBestScore
            prefs[Keys.OBBY_LAST_COINS] = obbyLastCoins
            prefs[Keys.SURVIVOR_BEST_ROUND] = survivorBestRound
            prefs[Keys.TOWER_BEST_HEIGHT] = maxOf(prefs[Keys.TOWER_BEST_HEIGHT] ?: 0, towerBestHeight)
        }
    }

    suspend fun saveFavoriteExperiences(ids: Set<String>) = withContext(Dispatchers.IO) {
        context.robloxDataStore.edit { prefs ->
            prefs[Keys.FAVORITE_EXPERIENCES] = ids
        }
    }

    suspend fun saveTycoon(tycoon: TycoonState) = withContext(Dispatchers.IO) {
        context.robloxDataStore.edit { prefs ->
            prefs[Keys.TYCOON_BRICKS] = tycoon.bricks
            prefs[Keys.TYCOON_LIFETIME] = tycoon.lifetimeBricks
            prefs[Keys.TYCOON_TAP_LEVEL] = tycoon.tapLevel
            prefs[Keys.TYCOON_DROPPERS] = tycoon.dropperCount
            prefs[Keys.TYCOON_CONVEYORS] = tycoon.conveyorCount
            prefs[Keys.TYCOON_REACTORS] = tycoon.reactorCount
            prefs[Keys.TYCOON_REBIRTHS] = tycoon.rebirths
        }
    }

    suspend fun saveBookmarks(bookmarks: List<SavedRobloxBookmark>) = withContext(Dispatchers.IO) {
        val array = JSONArray()
        bookmarks.forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("title", entry.title)
                put("url", entry.url)
                put("savedAtMillis", entry.savedAtMillis)
            }
            array.put(obj)
        }
        context.robloxDataStore.edit { prefs ->
            prefs[Keys.BOOKMARKS_JSON] = array.toString()
        }
    }

    private fun parseBookmarks(raw: String): List<SavedRobloxBookmark> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val url = obj.optString("url")
                    if (RobloxUrlHelper.isSafeWebUrl(url)) {
                        add(
                            SavedRobloxBookmark(
                                id = obj.optString("id").ifBlank { "bm_$i" },
                                title = obj.optString("title").ifBlank { RobloxUrlHelper.extractHost(url) },
                                url = url,
                                savedAtMillis = obj.optLong("savedAtMillis", 0L)
                            )
                        )
                    }
                }
            }
        }.getOrElse { emptyList() }
    }
}
