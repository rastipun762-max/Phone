package com.example.simulator.playstore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.simulator.model.VirtualAppId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val Context.playStoreDataStore by preferencesDataStore(name = "pro_edu_play_store_prefs")

data class PersistedPlayStoreState(
    val installedAppIds: Set<VirtualAppId> = VirtualAppId.entries.toSet(),
    val updatedAppIds: Set<VirtualAppId> = emptySet(),
    val updateWave: Int = 0,
    val autoUpdatePolicy: AutoUpdatePolicy = AutoUpdatePolicy.WIFI_ONLY,
    val playStoreBuildVersion: String = "44.2.18"
)

class PlayStoreRepository(private val context: Context) {

    private object Keys {
        val UNINSTALLED_APP_IDS = stringSetPreferencesKey("uninstalled_virtual_app_ids")
        val UPDATED_APP_IDS = stringSetPreferencesKey("updated_virtual_app_ids")
        val UPDATE_WAVE = intPreferencesKey("play_store_update_wave")
        val AUTO_UPDATE_POLICY = stringPreferencesKey("play_store_auto_update_policy")
        val PLAY_STORE_BUILD_VERSION = stringPreferencesKey("play_store_build_version")
    }

    suspend fun loadState(): PersistedPlayStoreState = withContext(Dispatchers.IO) {
        val prefs = context.playStoreDataStore.data.first()
        val uninstalledNames = prefs[Keys.UNINSTALLED_APP_IDS].orEmpty()
        val uninstalledIds = uninstalledNames.mapNotNull { name ->
            runCatching { VirtualAppId.valueOf(name) }.getOrNull()
        }.filter { it !in PlayStoreCatalog.coreNonRemovableIds }.toSet()

        val installed = VirtualAppId.entries.filterNot { it in uninstalledIds }.toSet()

        val updatedNames = prefs[Keys.UPDATED_APP_IDS].orEmpty()
        val updatedIds = updatedNames.mapNotNull { name ->
            runCatching { VirtualAppId.valueOf(name) }.getOrNull()
        }.toSet()

        PersistedPlayStoreState(
            installedAppIds = installed,
            updatedAppIds = updatedIds,
            updateWave = (prefs[Keys.UPDATE_WAVE] ?: 0).coerceAtLeast(0),
            autoUpdatePolicy = AutoUpdatePolicy.fromName(prefs[Keys.AUTO_UPDATE_POLICY]),
            playStoreBuildVersion = prefs[Keys.PLAY_STORE_BUILD_VERSION] ?: "44.2.18"
        )
    }

    suspend fun saveState(
        installedAppIds: Set<VirtualAppId>,
        updatedAppIds: Set<VirtualAppId>,
        updateWave: Int = 0,
        autoUpdatePolicy: AutoUpdatePolicy = AutoUpdatePolicy.WIFI_ONLY,
        playStoreBuildVersion: String = "44.2.18"
    ) = withContext(Dispatchers.IO) {
        val uninstalledNames = VirtualAppId.entries
            .filter { it !in installedAppIds && it !in PlayStoreCatalog.coreNonRemovableIds }
            .map { it.name }
            .toSet()

        context.playStoreDataStore.edit { prefs ->
            prefs[Keys.UNINSTALLED_APP_IDS] = uninstalledNames
            prefs[Keys.UPDATED_APP_IDS] = updatedAppIds.map { it.name }.toSet()
            prefs[Keys.UPDATE_WAVE] = updateWave.coerceAtLeast(0)
            prefs[Keys.AUTO_UPDATE_POLICY] = autoUpdatePolicy.name
            prefs[Keys.PLAY_STORE_BUILD_VERSION] = playStoreBuildVersion
        }
    }
}
