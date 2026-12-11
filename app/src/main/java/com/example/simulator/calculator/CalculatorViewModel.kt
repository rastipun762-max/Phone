package com.example.simulator.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private var repository: CalculatorRepository? = null
    private val binaryOps = setOf('+', '−', '×', '÷', '^')

    private val functionTokens = listOf(
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(",
        "sin(", "cos(", "tan(",
        "sqrt(", "cbrt(", "log(", "abs(", "ln(",
        "10^(", "e^(",
        "√(", "∛(",
        "Ans"
    )

    fun attachRepository(repo: CalculatorRepository) {
        if (repository != null) return
        repository = repo
        viewModelScope.launch {
            val saved = repo.load()
            _uiState.update { current ->
                // Merge persisted preferences/history without clobbering active user input
                val mergedHistory = if (current.history.isEmpty()) saved.history else current.history
                current.copy(
                    mode = saved.mode,
                    angleUnit = saved.angleUnit,
                    memoryValue = if (current.hasMemory) current.memoryValue else saved.memoryValue,
                    hasMemory = current.hasMemory || saved.hasMemory,
                    history = mergedHistory
                )
            }
        }
    }

    fun setMode(mode: CalculatorMode) {
        _uiState.update { it.copy(mode = mode) }
        persistState()
    }

    fun toggleAngleUnit() {
        _uiState.update { state ->
            val next = if (state.angleUnit == AngleUnit.DEG) AngleUnit.RAD else AngleUnit.DEG
            val updated = state.copy(angleUnit = next, errorMessage = null)
            recomputePreview(updated)
        }
        persistState()
    }

    fun toggleInverse() {
        _uiState.update { it.copy(isInverse = !it.isInverse) }
    }

    fun toggleHistory(open: Boolean? = null) {
        _uiState.update { state ->
            state.copy(isHistoryOpen = open ?: !state.isHistoryOpen)
        }
    }

    fun handleVirtualBack(): Boolean {
        val state = _uiState.value
        return if (state.isHistoryOpen) {
            _uiState.update { it.copy(isHistoryOpen = false) }
            true
        } else {
            false
        }
    }

    fun clearAll() {
        _uiState.update { state ->
            state.copy(
                expression = "",
                livePreview = "",
                isResultShown = false,
                errorMessage = null
            )
        }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
        persistState()
    }

    fun restoreHistoryEntry(entry: CalculationHistoryEntry, useResultOnly: Boolean = false) {
        _uiState.update { state ->
            val expr = if (useResultOnly) entry.result else entry.expression
            val next = state.copy(
                expression = expr,
                isResultShown = useResultOnly,
                errorMessage = null,
                isHistoryOpen = false,
                angleUnit = entry.angleUnit
            )
            if (useResultOnly) next.copy(livePreview = "") else recomputePreview(next)
        }
    }

    fun appendDigit(digit: String) {
        _uiState.update { state ->
            val base = if (state.isResultShown) "" else state.expression
            val updatedExpr = when {
                base == "0" -> digit
                base.endsWith("0") && isTrailingZeroReplaceable(base) -> base.dropLast(1) + digit
                else -> base + digit
            }
            recomputePreview(
                state.copy(
                    expression = updatedExpr,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun appendDecimal() {
        _uiState.update { state ->
            val base = if (state.isResultShown) "" else state.expression
            if (hasTrailingDecimalOrExponent(base)) return@update state
            val updatedExpr = when {
                base.isEmpty() -> "0."
                base.last().isDigit() -> "$base."
                base.last() in binaryOps || base.last() == '(' -> "${base}0."
                else -> "${base}0."
            }
            recomputePreview(
                state.copy(
                    expression = updatedExpr,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun appendScientificExponent() {
        _uiState.update { state ->
            val base = if (state.isResultShown) state.lastAnswer else state.expression
            if (base.isEmpty()) {
                return@update state.copy(expression = "1E", isResultShown = false, errorMessage = null)
            }
            val last = base.last()
            if (last == 'E' || last == 'e' || hasTrailingExponent(base)) {
                return@update state
            }
            val updated = when {
                last.isDigit() -> "${base}E"
                last in binaryOps || last == '(' -> "${base}1E"
                else -> "${base}×1E"
            }
            recomputePreview(
                state.copy(
                    expression = updated,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun appendReciprocal() {
        appendPostfix("^(−1)")
    }

    fun appendOperator(op: Char) {
        _uiState.update { state ->
            val base = if (state.isResultShown) {
                state.expression.ifBlank { state.lastAnswer }
            } else {
                state.expression
            }

            if (base.isEmpty()) {
                return@update if (op == '−') {
                    state.copy(expression = "−", isResultShown = false, errorMessage = null)
                } else {
                    state
                }
            }

            val last = base.last()
            val updatedExpr = when {
                last == 'E' -> if (op == '−' || op == '+') "$base$op" else base
                last == '(' -> if (op == '−') "$base−" else base
                last == '^' && op == '−' -> "$base−"
                (last == '×' || last == '÷') && op == '−' -> "$base−"
                last in binaryOps -> {
                    val prev = base.dropLast(1).lastOrNull()
                    if (prev == 'E') {
                        if (op == '−' || op == '+') base.dropLast(1) + op else base
                    } else if (last == '−' && (prev == null || prev == '(' || prev in binaryOps)) {
                        base
                    } else {
                        base.dropLast(1) + op
                    }
                }
                else -> base + op
            }

            recomputePreview(
                state.copy(
                    expression = updatedExpr,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun appendToken(token: String) {
        _uiState.update { state ->
            val base = if (state.isResultShown) "" else state.expression
            recomputePreview(
                state.copy(
                    expression = base + token,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun appendPostfix(suffix: String) {
        _uiState.update { state ->
            val base = if (state.isResultShown) state.lastAnswer else state.expression
            if (base.isEmpty()) return@update state
            val last = base.last()
            val validPrev = last.isDigit() || last == ')' || last == 'π' || last == 'e' ||
                last == '!' || last == '%' || base.endsWith("Ans")
            if (!validPrev) return@update state
            recomputePreview(
                state.copy(
                    expression = base + suffix,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun appendSmartParenthesis() {
        _uiState.update { state ->
            val base = if (state.isResultShown) "" else state.expression
            var openCount = 0
            base.forEach { c ->
                when (c) {
                    '(' -> openCount++
                    ')' -> if (openCount > 0) openCount--
                }
            }
            val last = base.lastOrNull()
            val canClose = openCount > 0 && last != null &&
                (last.isDigit() || last == ')' || last == 'π' || last == 'e' ||
                    last == '!' || last == '%' || base.endsWith("Ans"))
            val paren = if (canClose) ")" else "("
            recomputePreview(
                state.copy(
                    expression = base + paren,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun toggleSign() {
        _uiState.update { state ->
            val base = state.expression
            if (base.isEmpty()) {
                return@update state.copy(expression = "−", isResultShown = false, errorMessage = null)
            }
            if (state.isResultShown) {
                val negated = if (base.startsWith("−") || base.startsWith("-")) {
                    base.drop(1)
                } else if (base != "0") {
                    "−$base"
                } else {
                    "0"
                }
                return@update state.copy(
                    expression = negated,
                    lastAnswer = negated,
                    errorMessage = null
                )
            }

            // Toggle unary minus on the trailing number if present
            val regex = Regex("""(\(−([^()]+)\))$""")
            val wrappedMatch = regex.find(base)
            val updated = if (wrappedMatch != null) {
                base.removeRange(wrappedMatch.range) + wrappedMatch.groupValues[2]
            } else {
                val numMatch = Regex("""(\d+(\.\d+)?)$""").find(base)
                if (numMatch != null) {
                    base.removeRange(numMatch.range) + "(−${numMatch.value})"
                } else if (base.endsWith("−")) {
                    base.dropLast(1)
                } else {
                    "$base(−"
                }
            }

            recomputePreview(
                state.copy(
                    expression = updated,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun backspace() {
        _uiState.update { state ->
            if (state.isResultShown) {
                return@update state.copy(
                    expression = "",
                    livePreview = "",
                    isResultShown = false,
                    errorMessage = null
                )
            }
            val expr = state.expression
            if (expr.isEmpty()) return@update state
            val matchedToken = functionTokens.firstOrNull { expr.endsWith(it) }
            val updated = if (matchedToken != null) {
                expr.dropLast(matchedToken.length)
            } else {
                expr.dropLast(1)
            }
            recomputePreview(
                state.copy(
                    expression = updated,
                    errorMessage = null
                )
            )
        }
    }

    fun evaluateEquals() {
        _uiState.update { state ->
            val expr = state.expression.trim()
            if (expr.isEmpty()) return@update state

            val lastAnsDouble = parseLastAnswer(state.lastAnswer)
            when (val res = CalculatorEngine.evaluate(expr, state.angleUnit, lastAnsDouble)) {
                is EvalResult.Success -> {
                    val shouldLog = expr != res.formatted
                    val updatedHistory = if (shouldLog) {
                        val entry = CalculationHistoryEntry(
                            id = UUID.randomUUID().toString(),
                            expression = expr,
                            result = res.formatted,
                            angleUnit = state.angleUnit
                        )
                        (listOf(entry) + state.history).take(40)
                    } else {
                        state.history
                    }
                    state.copy(
                        expression = res.formatted,
                        livePreview = "",
                        isResultShown = true,
                        errorMessage = null,
                        lastAnswer = res.formatted,
                        history = updatedHistory
                    )
                }
                is EvalResult.Error -> {
                    state.copy(
                        errorMessage = res.message,
                        livePreview = ""
                    )
                }
            }
        }
        persistState()
    }

    fun memoryClear() {
        _uiState.update { it.copy(memoryValue = 0.0, hasMemory = false) }
        persistState()
    }

    fun memoryRecall() {
        _uiState.update { state ->
            if (!state.hasMemory) return@update state
            val memStr = CalculatorEngine.formatNumber(state.memoryValue)
            val base = if (state.isResultShown) "" else state.expression
            recomputePreview(
                state.copy(
                    expression = base + memStr,
                    isResultShown = false,
                    errorMessage = null
                )
            )
        }
    }

    fun memoryAdjust(add: Boolean) {
        _uiState.update { state ->
            val expr = state.expression.ifBlank { state.lastAnswer }
            val lastAnsDouble = parseLastAnswer(state.lastAnswer)
            when (val res = CalculatorEngine.evaluate(expr, state.angleUnit, lastAnsDouble)) {
                is EvalResult.Success -> {
                    val nextMem = if (add) state.memoryValue + res.value else state.memoryValue - res.value
                    state.copy(
                        memoryValue = nextMem,
                        hasMemory = true,
                        errorMessage = null
                    )
                }
                is EvalResult.Error -> state.copy(errorMessage = res.message)
            }
        }
        persistState()
    }

    private fun persistState() {
        val repo = repository ?: return
        val snapshot = _uiState.value
        viewModelScope.launch {
            repo.save(snapshot)
        }
    }

    private fun parseLastAnswer(raw: String): Double =
        raw.replace('−', '-').toDoubleOrNull() ?: 0.0

    private fun recomputePreview(state: CalculatorUiState): CalculatorUiState {
        val expr = state.expression.trim()
        if (expr.isEmpty() || expr.replace('−', '-').toDoubleOrNull() != null) {
            return state.copy(livePreview = "")
        }
        val lastAnsDouble = parseLastAnswer(state.lastAnswer)
        val outcome = CalculatorEngine.evaluate(expr, state.angleUnit, lastAnsDouble)
        val preview = when (outcome) {
            is EvalResult.Success -> if (outcome.formatted == expr) "" else outcome.formatted
            is EvalResult.Error -> ""
        }
        return state.copy(livePreview = preview)
    }

    private fun isTrailingZeroReplaceable(expr: String): Boolean {
        if (expr.length < 2) return false
        val before = expr[expr.length - 2]
        return before in binaryOps || before == '('
    }

    private fun hasTrailingDecimalOrExponent(expr: String): Boolean {
        var idx = expr.length - 1
        while (idx >= 0) {
            val c = expr[idx]
            if (c == '.' || c == 'E' || c == 'e') return true
            if (!c.isDigit()) {
                if ((c == '-' || c == '−' || c == '+') && idx > 0 && (expr[idx - 1] == 'E' || expr[idx - 1] == 'e')) {
                    return true
                }
                return false
            }
            idx--
        }
        return false
    }

    private fun hasTrailingExponent(expr: String): Boolean {
        var idx = expr.length - 1
        while (idx >= 0) {
            val c = expr[idx]
            if (c == 'E' || c == 'e') return true
            if (!c.isDigit()) {
                if ((c == '-' || c == '−' || c == '+') && idx > 0 && (expr[idx - 1] == 'E' || expr[idx - 1] == 'e')) {
                    return true
                }
                if (c != '.') return false
            }
            idx--
        }
        return false
    }
}
