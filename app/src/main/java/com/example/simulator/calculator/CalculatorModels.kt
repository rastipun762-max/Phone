package com.example.simulator.calculator

enum class CalculatorMode(val label: String) {
    STANDARD("Standard"),
    SCIENTIFIC("Scientific")
}

enum class AngleUnit(val label: String) {
    DEG("DEG"),
    RAD("RAD")
}

data class CalculationHistoryEntry(
    val id: String,
    val expression: String,
    val result: String,
    val angleUnit: AngleUnit
)

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String = "",
    val isResultShown: Boolean = false,
    val errorMessage: String? = null,
    val mode: CalculatorMode = CalculatorMode.STANDARD,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val isInverse: Boolean = false,
    val memoryValue: Double = 0.0,
    val hasMemory: Boolean = false,
    val lastAnswer: String = "0",
    val history: List<CalculationHistoryEntry> = emptyList(),
    val isHistoryOpen: Boolean = false
)
