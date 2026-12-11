package com.example.simulator.playstore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.simulator.model.VirtualAppId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private val Context.playStoreDataStore by preferencesDataStore(name = "pro_edu_play_store_prefs")

data class PersistedPlayStoreState(
    val installedAppIds: Set<VirtualAppId> = VirtualAppId.entries.toSet(),
    val updatedAppIds: Set<VirtualAppId> = emptySet()
)

class PlayStoreRepository(private val context: Context) {

    private object Keys {
        val UNINSTALLED_APP_IDS = stringSetPreferencesKey("uninstalled_virtual_app_ids")
        val UPDATED_APP_IDS = stringSetPreferencesKey("updated_virtual_app_ids")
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
            updatedAppIds = updatedIds
        )
    }

    suspend fun saveState(
        installedAppIds: Set<VirtualAppId>,
        updatedAppIds: Set<VirtualAppId>
    ) = withContext(Dispatchers.IO) {
        val uninstalledNames = VirtualAppId.entries
            .filter { it !in installedAppIds && it !in PlayStoreCatalog.coreNonRemovableIds }
            .map { it.name }
            .toSet()

        context.playStoreDataStore.edit { prefs ->
            prefs[Keys.UNINSTALLED_APP_IDS] = uninstalledNames
            prefs[Keys.UPDATED_APP_IDS] = updatedAppIds.map { it.name }.toSet()
        }
    }
}
