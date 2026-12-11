package com.example.simulator.calculator

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ProEduSky

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onExitToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        viewModel.attachRepository(CalculatorRepository(context.applicationContext))
        runCatching { focusRequester.requestFocus() }
    }

    BackHandler(enabled = state.isHistoryOpen) {
        viewModel.toggleHistory(false)
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown || state.isHistoryOpen) {
                    return@onPreviewKeyEvent false
                }
                when (keyEvent.key) {
                    Key.Enter, Key.NumPadEnter -> {
                        viewModel.evaluateEquals()
                        true
                    }
                    Key.Backspace -> {
                        viewModel.backspace()
                        true
                    }
                    Key.Escape, Key.Delete -> {
                        viewModel.clearAll()
                        true
                    }
                    else -> {
                        val ch = keyEvent.nativeKeyEvent.unicodeChar.toChar()
                        when (ch) {
                            in '0'..'9' -> {
                                viewModel.appendDigit(ch.toString())
                                true
                            }
                            '.', ',' -> {
                                viewModel.appendDecimal()
                                true
                            }
                            '+' -> {
                                viewModel.appendOperator('+')
                                true
                            }
                            '-', '−' -> {
                                viewModel.appendOperator('−')
                                true
                            }
                            '*', '×' -> {
                                viewModel.appendOperator('×')
                                true
                            }
                            '/', '÷' -> {
                                viewModel.appendOperator('÷')
                                true
                            }
                            '^' -> {
                                viewModel.appendOperator('^')
                                true
                            }
                            '(' -> {
                                viewModel.appendToken("(")
                                true
                            }
                            ')' -> {
                                viewModel.appendToken(")")
                                true
                            }
                            '%' -> {
                                viewModel.appendPostfix("%")
                                true
                            }
                            '!' -> {
                                viewModel.appendPostfix("!")
                                true
                            }
                            '=' -> {
                                viewModel.evaluateEquals()
                                true
                            }
                            'e', 'E' -> {
                                val expr = state.expression
                                if (expr.isNotEmpty() && expr.last().isDigit() && !state.isResultShown) {
                                    viewModel.appendScientificExponent()
                                } else {
                                    viewModel.appendToken("e")
                                }
                                true
                            }
                            'p', 'P' -> {
                                viewModel.appendToken("π")
                                true
                            }
                            else -> false
                        }
                    }
                }
            }
            .testTag("launched_app_calculator")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CalculatorTopBar(
                state = state,
                onSelectMode = viewModel::setMode,
                onToggleHistory = { viewModel.toggleHistory() },
                onCloseApp = onExitToHome
            )

            HorizontalDivider()

            AnimatedContent(
                targetState = state.isHistoryOpen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "calculator_history_transition",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { historyOpen ->
                if (historyOpen) {
                    CalculatorHistoryPanel(
                        history = state.history,
                        onSelectEntry = { entry, useResult ->
                            viewModel.restoreHistoryEntry(entry, useResultOnly = useResult)
                        },
                        onClearHistory = viewModel::clearHistory,
                        onCloseHistory = { viewModel.toggleHistory(false) }
                    )
                } else {
                    CalculatorWorkspace(
                        state = state,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorTopBar(
    state: CalculatorUiState,
    onSelectMode: (CalculatorMode) -> Unit,
    onToggleHistory: () -> Unit,
    onCloseApp: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Segmented Mode Selector (Standard | Scientific)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CalculatorMode.entries.forEach { mode ->
                    val selected = state.mode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else Color.Transparent
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("calc_mode_${mode.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleHistory,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("calc_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "Calculation History",
                        tint = if (state.isHistoryOpen) MaterialTheme.colorScheme.primary
                        else if (state.history.isNotEmpty()) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onCloseApp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("calc_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Calculator"
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorWorkspace(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        val isLandscape = maxWidth > maxHeight * 1.15f
        val isCompactHeight = maxHeight < 380.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorDisplayCard(
                state = state,
                compact = isCompactHeight,
                onToggleAngle = viewModel::toggleAngleUnit,
                onToggleSign = viewModel::toggleSign,
                onInsertAns = { viewModel.appendToken("Ans") }
            )

            AnimatedVisibility(visible = state.mode == CalculatorMode.SCIENTIFIC || state.hasMemory) {
                MemoryStrip(
                    hasMemory = state.hasMemory,
                    onMemoryClear = viewModel::memoryClear,
                    onMemoryRecall = viewModel::memoryRecall,
                    onMemoryAdd = { viewModel.memoryAdjust(add = true) },
                    onMemorySub = { viewModel.memoryAdjust(add = false) }
                )
            }

            if (isLandscape && state.mode == CalculatorMode.SCIENTIFIC) {
                // Side-by-side Scientific + Standard pads in Landscape
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScientificKeypadSection(
                        state = state,
                        viewModel = viewModel,
                        compact = isCompactHeight,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    StandardKeypadSection(
                        viewModel = viewModel,
                        compact = isCompactHeight,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AnimatedVisibility(
                        visible = state.mode == CalculatorMode.SCIENTIFIC,
                        modifier = Modifier.weight(0.42f, fill = true)
                    ) {
                        ScientificKeypadSection(
                            state = state,
                            viewModel = viewModel,
                            compact = isCompactHeight,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    StandardKeypadSection(
                        viewModel = viewModel,
                        compact = isCompactHeight,
                        modifier = Modifier
                            .weight(if (state.mode == CalculatorMode.SCIENTIFIC) 0.58f else 1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CalculatorDisplayCard(
    state: CalculatorUiState,
    compact: Boolean,
    onToggleAngle: () -> Unit,
    onToggleSign: () -> Unit,
    onInsertAns: () -> Unit
) {
    val exprScroll = rememberScrollState()
    LaunchedEffect(state.expression) {
        exprScroll.scrollTo(exprScroll.maxValue)
    }

    val exprFontSize = when {
        compact -> 22.sp
        state.expression.length > 18 -> 22.sp
        state.expression.length > 12 -> 26.sp
        state.mode == CalculatorMode.SCIENTIFIC -> 28.sp
        else -> 34.sp
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = if (compact) 8.dp else 12.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
        ) {
            // Top Telemetry Chips (Angle Unit, Memory, ±, Ans)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DisplayChip(
                        label = state.angleUnit.label,
                        highlighted = state.mode == CalculatorMode.SCIENTIFIC,
                        onClick = onToggleAngle,
                        testTagName = "calc_angle_toggle"
                    )
                    if (state.hasMemory) {
                        DisplayChip(
                            label = "M",
                            highlighted = true,
                            onClick = null,
                            testTagName = "calc_memory_badge"
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DisplayChip(
                        label = "±",
                        highlighted = false,
                        onClick = onToggleSign,
                        testTagName = "calc_sign_toggle"
                    )
                    DisplayChip(
                        label = "Ans",
                        highlighted = false,
                        onClick = onInsertAns,
                        testTagName = "calc_ans_chip"
                    )
                }
            }

            // Scrollable Expression Line
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(exprScroll),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = state.expression.ifEmpty { "0" },
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = exprFontSize,
                    maxLines = 1,
                    color = when {
                        state.expression.isEmpty() -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        state.isResultShown -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.testTag("calc_display_expression")
                )
            }

            // Live Preview or Error Line
            val subText = when {
                state.errorMessage != null -> state.errorMessage
                state.livePreview.isNotEmpty() -> "= ${state.livePreview}"
                state.isResultShown -> "Ans saved"
                else -> ""
            }
            Text(
                text = subText.ifEmpty { " " },
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = if (compact) 12.sp else 14.sp,
                color = if (state.errorMessage != null) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calc_display_preview")
            )
        }
    }
}

@Composable
private fun DisplayChip(
    label: String,
    highlighted: Boolean,
    onClick: (() -> Unit)?,
    testTagName: String
) {
    val bg = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val fg = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .testTag(testTagName)
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun MemoryStrip(
    hasMemory: Boolean,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySub: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf(
            Triple("MC", hasMemory, onMemoryClear),
            Triple("MR", hasMemory, onMemoryRecall),
            Triple("M+", true, onMemoryAdd),
            Triple("M-", true, onMemorySub)
        ).forEach { (label, enabled, action) ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 0.85f else 0.35f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = enabled, onClick = action)
                    .testTag("calc_mem_${label.lowercase()}")
            ) {
                Text(
                    text = label,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}

private enum class KeyStyle {
    NUMBER,
    OPERATOR,
    ACTION_CLEAR,
    EQUALS,
    SCIENTIFIC,
    SCIENTIFIC_ACTIVE
}

@Composable
private fun ScientificKeypadSection(
    state: CalculatorUiState,
    viewModel: CalculatorViewModel,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val inv = state.isInverse
    val scrollState = rememberScrollState()

    BoxWithConstraints(modifier = modifier) {
        val spacing = 5.dp
        val colWidth = ((maxWidth - (spacing * 4)) / 5.25f).coerceAtLeast(48.dp)

        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(scrollState)
                .testTag("calc_scientific_scroll_row"),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            // Column 1: INV, sqrt/x^2, x!
            Column(
                modifier = Modifier.width(colWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKeyButton(
                    label = "INV",
                    style = if (inv) KeyStyle.SCIENTIFIC_ACTIVE else KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = viewModel::toggleInverse,
                    testTagName = "calc_key_inv",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = if (inv) "x²" else "√",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = {
                        if (inv) viewModel.appendPostfix("^2") else viewModel.appendToken("√(")
                    },
                    testTagName = "calc_key_sqrt",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "x!",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendPostfix("!") },
                    testTagName = "calc_key_fact",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            // Column 2: sin/asin, ln/e^x, |x|
            Column(
                modifier = Modifier.width(colWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKeyButton(
                    label = if (inv) "sin⁻¹" else "sin",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken(if (inv) "sin⁻¹(" else "sin(") },
                    testTagName = "calc_key_sin",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = if (inv) "eˣ" else "ln",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken(if (inv) "e^(" else "ln(") },
                    testTagName = "calc_key_ln",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "|x|",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken("abs(") },
                    testTagName = "calc_key_abs",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            // Column 3: cos/acos, log/10^x, (
            Column(
                modifier = Modifier.width(colWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKeyButton(
                    label = if (inv) "cos⁻¹" else "cos",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken(if (inv) "cos⁻¹(" else "cos(") },
                    testTagName = "calc_key_cos",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = if (inv) "10ˣ" else "log",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken(if (inv) "10^(" else "log(") },
                    testTagName = "calc_key_log",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "(",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken("(") },
                    testTagName = "calc_key_lparen",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            // Column 4: tan/atan, x^y, )
            Column(
                modifier = Modifier.width(colWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKeyButton(
                    label = if (inv) "tan⁻¹" else "tan",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken(if (inv) "tan⁻¹(" else "tan(") },
                    testTagName = "calc_key_tan",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "xʸ",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendOperator('^') },
                    testTagName = "calc_key_pow",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = ")",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken(")") },
                    testTagName = "calc_key_rparen",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            // Column 5: pi, e, cbrt/x^3
            Column(
                modifier = Modifier.width(colWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKeyButton(
                    label = "π",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken("π") },
                    testTagName = "calc_key_pi",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "e",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken("e") },
                    testTagName = "calc_key_e",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = if (inv) "x³" else "∛",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = {
                        if (inv) viewModel.appendPostfix("^3") else viewModel.appendToken("∛(")
                    },
                    testTagName = "calc_key_cbrt",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            // Column 6 (Scrollable Scientific Extensions): EE, 1/x, Ans
            Column(
                modifier = Modifier.width(colWidth).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                CalcKeyButton(
                    label = "EE",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = viewModel::appendScientificExponent,
                    testTagName = "calc_key_ee",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "1/x",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = viewModel::appendReciprocal,
                    testTagName = "calc_key_recip",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                CalcKeyButton(
                    label = "Ans",
                    style = KeyStyle.SCIENTIFIC,
                    compact = compact,
                    onClick = { viewModel.appendToken("Ans") },
                    testTagName = "calc_key_ans_sci",
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StandardKeypadSection(
    viewModel: CalculatorViewModel,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: AC, (), %, /
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalcKeyButton(
                label = "AC",
                style = KeyStyle.ACTION_CLEAR,
                compact = compact,
                onClick = viewModel::clearAll,
                testTagName = "calc_key_ac",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKeyButton(
                label = "( )",
                style = KeyStyle.OPERATOR,
                compact = compact,
                onClick = viewModel::appendSmartParenthesis,
                testTagName = "calc_key_parens",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKeyButton(
                label = "%",
                style = KeyStyle.OPERATOR,
                compact = compact,
                onClick = { viewModel.appendPostfix("%") },
                testTagName = "calc_key_percent",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKeyButton(
                label = "÷",
                style = KeyStyle.OPERATOR,
                compact = compact,
                onClick = { viewModel.appendOperator('÷') },
                testTagName = "calc_key_div",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 2: 7, 8, 9, x
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("7", "8", "9").forEach { d ->
                CalcKeyButton(
                    label = d,
                    style = KeyStyle.NUMBER,
                    compact = compact,
                    onClick = { viewModel.appendDigit(d) },
                    testTagName = "calc_key_$d",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            CalcKeyButton(
                label = "×",
                style = KeyStyle.OPERATOR,
                compact = compact,
                onClick = { viewModel.appendOperator('×') },
                testTagName = "calc_key_mul",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 3: 4, 5, 6, -
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("4", "5", "6").forEach { d ->
                CalcKeyButton(
                    label = d,
                    style = KeyStyle.NUMBER,
                    compact = compact,
                    onClick = { viewModel.appendDigit(d) },
                    testTagName = "calc_key_$d",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            CalcKeyButton(
                label = "−",
                style = KeyStyle.OPERATOR,
                compact = compact,
                onClick = { viewModel.appendOperator('−') },
                testTagName = "calc_key_sub",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 4: 1, 2, 3, +
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("1", "2", "3").forEach { d ->
                CalcKeyButton(
                    label = d,
                    style = KeyStyle.NUMBER,
                    compact = compact,
                    onClick = { viewModel.appendDigit(d) },
                    testTagName = "calc_key_$d",
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
            CalcKeyButton(
                label = "+",
                style = KeyStyle.OPERATOR,
                compact = compact,
                onClick = { viewModel.appendOperator('+') },
                testTagName = "calc_key_add",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 5: 0, ., Backspace, =
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CalcKeyButton(
                label = "0",
                style = KeyStyle.NUMBER,
                compact = compact,
                onClick = { viewModel.appendDigit("0") },
                testTagName = "calc_key_0",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcKeyButton(
                label = ".",
                style = KeyStyle.NUMBER,
                compact = compact,
                onClick = viewModel::appendDecimal,
                testTagName = "calc_key_dot",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalcIconKeyButton(
                contentDesc = "Backspace",
                style = KeyStyle.NUMBER,
                compact = compact,
                onClick = viewModel::backspace,
                testTagName = "calc_key_backspace",
                modifier = Modifier.weight(1f).fillMaxHeight()
            ) { tint ->
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Backspace",
                    tint = tint,
                    modifier = Modifier.size(if (compact) 16.dp else 19.dp)
                )
            }
            CalcKeyButton(
                label = "=",
                style = KeyStyle.EQUALS,
                compact = compact,
                onClick = viewModel::evaluateEquals,
                testTagName = "calc_key_equals",
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun CalcKeyButton(
    label: String,
    style: KeyStyle,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val (bg, fg) = resolveKeyColors(style)
    val fontSize = when (style) {
        KeyStyle.SCIENTIFIC, KeyStyle.SCIENTIFIC_ACTIVE -> if (compact) 11.sp else 13.sp
        KeyStyle.OPERATOR, KeyStyle.EQUALS -> if (compact) 16.sp else 20.sp
        else -> if (compact) 15.sp else 18.sp
    }
    val shape = RoundedCornerShape(if (compact) 11.dp else 15.dp)

    Surface(
        color = bg,
        shape = shape,
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .testTag(testTagName)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = if (style == KeyStyle.EQUALS || style == KeyStyle.OPERATOR) {
                    FontWeight.Bold
                } else {
                    FontWeight.SemiBold
                },
                fontSize = fontSize,
                color = fg,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CalcIconKeyButton(
    contentDesc: String,
    style: KeyStyle,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    iconContent: @Composable (Color) -> Unit
) {
    val (bg, fg) = resolveKeyColors(style)
    val shape = RoundedCornerShape(if (compact) 11.dp else 15.dp)
    Surface(
        color = bg,
        shape = shape,
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = contentDesc }
            .testTag(testTagName)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            iconContent(fg)
        }
    }
}

@Composable
private fun resolveKeyColors(style: KeyStyle): Pair<Color, Color> {
    return when (style) {
        KeyStyle.NUMBER -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurface
        KeyStyle.OPERATOR -> ProEduSky.copy(alpha = 0.22f) to MaterialTheme.colorScheme.primary
        KeyStyle.ACTION_CLEAR -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
        KeyStyle.EQUALS -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
        KeyStyle.SCIENTIFIC -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f) to MaterialTheme.colorScheme.onSecondaryContainer
        KeyStyle.SCIENTIFIC_ACTIVE -> MaterialTheme.colorScheme.secondary to MaterialTheme.colorScheme.onSecondary
    }
}

@Composable
private fun CalculatorHistoryPanel(
    history: List<CalculationHistoryEntry>,
    onSelectEntry: (CalculationHistoryEntry, Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onCloseHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("calc_history_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Calculation History",
                style = MaterialTheme.typography.titleMedium
            )
            if (history.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearHistory,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("calc_clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Clear", fontSize = 12.sp)
                }
            }
        }

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Calculate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "No calculations yet",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Tap = on any expression to store it here for reuse.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(history, key = { it.id }) { entry ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectEntry(entry, false) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = entry.angleUnit.label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = entry.expression,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.End
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectEntry(entry, true) }
                                ) {
                                    Text(
                                        text = "= ${entry.result}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onCloseHistory,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("calc_history_done_button")
        ) {
            Text("Back to Keypad")
        }
    }
}
