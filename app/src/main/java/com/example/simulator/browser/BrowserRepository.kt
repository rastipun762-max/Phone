package com.example.simulator.browser

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.browserDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pro_edu_browser_prefs"
)

class BrowserRepository(context: Context) {

    private val dataStore = context.applicationContext.browserDataStore

    private object Keys {
        val BOOKMARKS_JSON = stringPreferencesKey("bookmarks_json")
        val HISTORY_JSON = stringPreferencesKey("history_json")
    }

    private val defaultBookmarks = listOf(
        BrowserBookmark(
            id = "bm_google",
            title = "Google",
            url = "https://www.google.com"
        ),
        BrowserBookmark(
            id = "bm_wikipedia",
            title = "Wikipedia",
            url = "https://en.wikipedia.org"
        ),
        BrowserBookmark(
            id = "bm_android",
            title = "Android Developers",
            url = "https://developer.android.com"
        )
    )

    val bookmarksFlow: Flow<List<BrowserBookmark>> = dataStore.data.map { prefs ->
        val raw = prefs[Keys.BOOKMARKS_JSON]
        if (raw == null) {
            defaultBookmarks
        } else {
            decodeBookmarks(raw)
        }
    }

    val historyFlow: Flow<List<BrowserHistoryEntry>> = dataStore.data.map { prefs ->
        val raw = prefs[Keys.HISTORY_JSON] ?: return@map emptyList()
        decodeHistory(raw)
    }

    suspend fun saveBookmarks(bookmarks: List<BrowserBookmark>) {
        dataStore.edit { prefs ->
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(bookmarks)
        }
    }

    suspend fun saveHistory(history: List<BrowserHistoryEntry>) {
        dataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = encodeHistory(history.take(100))
        }
    }

    private fun encodeBookmarks(items: List<BrowserBookmark>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("createdAtMillis", item.createdAtMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeBookmarks(raw: String): List<BrowserBookmark> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BrowserBookmark(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            createdAtMillis = obj.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(defaultBookmarks)
    }

    private fun encodeHistory(items: List<BrowserHistoryEntry>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("visitedAtMillis", item.visitedAtMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeHistory(raw: String): List<BrowserHistoryEntry> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        BrowserHistoryEntry(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            url = obj.optString("url"),
                            visitedAtMillis = obj.optLong("visitedAtMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
