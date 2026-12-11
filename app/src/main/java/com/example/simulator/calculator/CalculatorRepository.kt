package com.example.simulator.calculator

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private val Context.calculatorDataStore by preferencesDataStore(name = "pro_edu_calculator_prefs")

data class PersistedCalculatorState(
    val mode: CalculatorMode = CalculatorMode.STANDARD,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val history: List<CalculationHistoryEntry> = emptyList()
)

class CalculatorRepository(private val context: Context) {

    private object Keys {
        val MODE = stringPreferencesKey("calc_mode")
        val ANGLE_UNIT = stringPreferencesKey("calc_angle_unit")
        val MEMORY_VALUE = doublePreferencesKey("calc_memory_value")
        val HAS_MEMORY = booleanPreferencesKey("calc_has_memory")
        val HISTORY_JSON = stringPreferencesKey("calc_history_json")
    }

    suspend fun load(): PersistedCalculatorState = withContext(Dispatchers.IO) {
        val prefs = context.calculatorDataStore.data.first()
        val mode = CalculatorMode.entries.firstOrNull { it.name == prefs[Keys.MODE] }
            ?: CalculatorMode.STANDARD
        val angleUnit = AngleUnit.entries.firstOrNull { it.name == prefs[Keys.ANGLE_UNIT] }
            ?: AngleUnit.DEG
        val memoryValue = prefs[Keys.MEMORY_VALUE] ?: 0.0
        val hasMemory = prefs[Keys.HAS_MEMORY] ?: false
        val history = parseHistory(prefs[Keys.HISTORY_JSON].orEmpty())
        PersistedCalculatorState(
            mode = mode,
            angleUnit = angleUnit,
            memoryValue = memoryValue,
            hasMemory = hasMemory,
            history = history
        )
    }

    suspend fun save(state: CalculatorUiState) = withContext(Dispatchers.IO) {
        val historyArray = JSONArray()
        state.history.take(40).forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("expression", entry.expression)
                put("result", entry.result)
                put("angleUnit", entry.angleUnit.name)
            }
            historyArray.put(obj)
        }
        context.calculatorDataStore.edit { prefs ->
            prefs[Keys.MODE] = state.mode.name
            prefs[Keys.ANGLE_UNIT] = state.angleUnit.name
            prefs[Keys.MEMORY_VALUE] = state.memoryValue
            prefs[Keys.HAS_MEMORY] = state.hasMemory
            prefs[Keys.HISTORY_JSON] = historyArray.toString()
        }
    }

    private fun parseHistory(raw: String): List<CalculationHistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val angle = AngleUnit.entries.firstOrNull { it.name == obj.optString("angleUnit") }
                        ?: AngleUnit.DEG
                    add(
                        CalculationHistoryEntry(
                            id = obj.getString("id"),
                            expression = obj.getString("expression"),
                            result = obj.getString("result"),
                            angleUnit = angle
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }
}
