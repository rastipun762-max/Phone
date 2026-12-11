package com.example.simulator.calculator

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cbrt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

sealed interface EvalResult {
    data class Success(val value: Double, val formatted: String) : EvalResult
    data class Error(val message: String) : EvalResult
}

object CalculatorEngine {

    private sealed interface Token {
        data class Number(val value: Double) : Token
        data class Constant(val name: String, val value: Double) : Token
        data class Function(val name: String) : Token
        data class Operator(val symbol: Char) : Token
        data object LeftParen : Token
        data object RightParen : Token
        data object Factorial : Token
        data object Percent : Token
    }

    fun evaluate(
        rawExpression: String,
        angleUnit: AngleUnit = AngleUnit.DEG,
        lastAnswer: Double = 0.0
    ): EvalResult {
        val cleaned = rawExpression.trim()
        if (cleaned.isEmpty()) {
            return EvalResult.Success(0.0, "0")
        }

        val tokens = try {
            tokenize(cleaned, lastAnswer)
        } catch (e: IllegalArgumentException) {
            return EvalResult.Error(e.message ?: "Syntax error")
        }

        if (tokens.isEmpty()) {
            return EvalResult.Success(0.0, "0")
        }

        val withImplicitMul = insertImplicitMultiplication(tokens)
        val balanced = autoCloseParentheses(withImplicitMul)

        return try {
            val parser = Parser(balanced, angleUnit)
            val result = parser.parseExpression()
            if (!parser.isAtEnd()) {
                return EvalResult.Error("Syntax error")
            }
            if (result.isNaN()) {
                return EvalResult.Error("Invalid domain")
            }
            if (result.isInfinite()) {
                return EvalResult.Error("Overflow")
            }
            EvalResult.Success(result, formatNumber(result))
        } catch (e: ArithmeticException) {
            EvalResult.Error(e.message ?: "Math error")
        } catch (e: IllegalArgumentException) {
            EvalResult.Error(e.message ?: "Syntax error")
        }
    }

    fun formatNumber(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return "Overflow"
        val normalized = if (abs(value) < 1e-13) 0.0 else value
        if (normalized == 0.0) return "0"

        val absVal = abs(normalized)
        if (absVal >= 1e12 || absVal < 1e-9) {
            val bd = BigDecimal.valueOf(normalized).round(MathContext(9, RoundingMode.HALF_UP))
            return bd.toString().replace("E+", "E")
        }

        val rounded = BigDecimal.valueOf(normalized)
            .round(MathContext(12, RoundingMode.HALF_UP))
            .stripTrailingZeros()

        val plain = rounded.toPlainString()
        return if (plain == "-0") "0" else plain
    }

    private fun tokenize(expr: String, lastAnswer: Double): List<Token> {
        val out = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val ch = expr[i]
            when {
                ch.isWhitespace() -> i++
                ch.isDigit() || ch == '.' -> {
                    val start = i
                    var hasDot = ch == '.'
                    i++
                    while (i < expr.length) {
                        val c = expr[i]
                        if (c.isDigit()) {
                            i++
                        } else if (c == '.' && !hasDot) {
                            hasDot = true
                            i++
                        } else if ((c == 'E' || c == 'e') && i + 1 < expr.length &&
                            (expr[i + 1].isDigit() || expr[i + 1] == '+' || expr[i + 1] == '-' || expr[i + 1] == '−')
                        ) {
                            i++
                            if (expr[i] == '+' || expr[i] == '-' || expr[i] == '−') i++
                            if (i >= expr.length || !expr[i].isDigit()) {
                                throw IllegalArgumentException("Incomplete exponent")
                            }
                            while (i < expr.length && expr[i].isDigit()) i++
                            break
                        } else {
                            break
                        }
                    }
                    val numStr = expr.substring(start, i).replace('−', '-')
                    val parsed = numStr.toDoubleOrNull()
                        ?: throw IllegalArgumentException("Invalid number")
                    out.add(Token.Number(parsed))
                }
                ch == 'π' -> {
                    out.add(Token.Constant("π", PI))
                    i++
                }
                ch == '√' -> {
                    out.add(Token.Function("sqrt"))
                    i++
                }
                ch == '∛' -> {
                    out.add(Token.Function("cbrt"))
                    i++
                }
                ch == '(' -> {
                    out.add(Token.LeftParen)
                    i++
                }
                ch == ')' -> {
                    out.add(Token.RightParen)
                    i++
                }
                ch == '!' -> {
                    out.add(Token.Factorial)
                    i++
                }
                ch == '%' -> {
                    out.add(Token.Percent)
                    i++
                }
                ch == '+' -> {
                    out.add(Token.Operator('+'))
                    i++
                }
                ch == '-' || ch == '−' -> {
                    out.add(Token.Operator('-'))
                    i++
                }
                ch == '*' || ch == '×' -> {
                    out.add(Token.Operator('*'))
                    i++
                }
                ch == '/' || ch == '÷' -> {
                    out.add(Token.Operator('/'))
                    i++
                }
                ch == '^' -> {
                    out.add(Token.Operator('^'))
                    i++
                }
                ch.isLetter() -> {
                    val start = i
                    while (i < expr.length && (expr[i].isLetterOrDigit() || expr[i] == '⁻' || expr[i] == '¹')) {
                        i++
                    }
                    val word = expr.substring(start, i)
                    when (word.lowercase()) {
                        "pi" -> out.add(Token.Constant("π", PI))
                        "e" -> out.add(Token.Constant("e", Math.E))
                        "ans" -> out.add(Token.Constant("Ans", lastAnswer))
                        "sin⁻¹", "asin" -> out.add(Token.Function("asin"))
                        "cos⁻¹", "acos" -> out.add(Token.Function("acos"))
                        "tan⁻¹", "atan" -> out.add(Token.Function("atan"))
                        "sin", "cos", "tan", "ln", "log", "sqrt", "cbrt", "abs" -> {
                            out.add(Token.Function(word.lowercase()))
                        }
                        else -> throw IllegalArgumentException("Unknown symbol: $word")
                    }
                }
                else -> throw IllegalArgumentException("Unexpected character: $ch")
            }
        }
        return out
    }

    private fun insertImplicitMultiplication(tokens: List<Token>): List<Token> {
        if (tokens.size < 2) return tokens
        val out = mutableListOf<Token>()
        for (idx in tokens.indices) {
            val curr = tokens[idx]
            if (idx > 0) {
                val prev = tokens[idx - 1]
                val prevEndsValue = prev is Token.Number ||
                    prev is Token.Constant ||
                    prev is Token.RightParen ||
                    prev is Token.Factorial ||
                    prev is Token.Percent
                val currStartsValue = curr is Token.Number ||
                    curr is Token.Constant ||
                    curr is Token.Function ||
                    curr is Token.LeftParen

                if (prevEndsValue && currStartsValue) {
                    out.add(Token.Operator('*'))
                }
            }
            out.add(curr)
        }
        return out
    }

    private fun autoCloseParentheses(tokens: List<Token>): List<Token> {
        var balance = 0
        tokens.forEach { token ->
            when (token) {
                Token.LeftParen -> balance++
                Token.RightParen -> if (balance > 0) balance--
                else -> Unit
            }
        }
        if (balance == 0) return tokens
        return tokens + List(balance) { Token.RightParen }
    }

    private class Parser(
        private val tokens: List<Token>,
        private val angleUnit: AngleUnit
    ) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= tokens.size

        private fun peek(): Token? = tokens.getOrNull(pos)

        private fun consume(): Token = tokens[pos++]

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm()
                    left = if (op == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val op = (peek() as? Token.Operator)?.symbol
                if (op == '*' || op == '/') {
                    consume()
                    val right = parseUnary()
                    if (op == '/') {
                        if (abs(right) == 0.0) throw ArithmeticException("Divide by zero")
                        left /= right
                    } else {
                        left *= right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseUnary(): Double {
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '+' || op == '-') {
                consume()
                val operand = parseUnary()
                return if (op == '-') -operand else operand
            }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val op = (peek() as? Token.Operator)?.symbol
            if (op == '^') {
                consume()
                // Right-associative: e.g. 2^3^2 = 2^(3^2) = 512, and allows unary minus like 2^-3
                val exponent = parseUnary()
                return base.pow(exponent)
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    Token.Factorial -> {
                        consume()
                        value = computeFactorial(value)
                    }
                    Token.Percent -> {
                        consume()
                        value /= 100.0
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parsePrimary(): Double {
            val token = peek() ?: throw IllegalArgumentException("Incomplete expression")
            return when (token) {
                is Token.Number -> {
                    consume()
                    token.value
                }
                is Token.Constant -> {
                    consume()
                    token.value
                }
                is Token.LeftParen -> {
                    consume()
                    val inside = parseExpression()
                    if (peek() != Token.RightParen) {
                        throw IllegalArgumentException("Missing closing parenthesis")
                    }
                    consume()
                    inside
                }
                is Token.Function -> {
                    consume()
                    val arg = if (peek() == Token.LeftParen) {
                        consume()
                        val inner = parseExpression()
                        if (peek() != Token.RightParen) {
                            throw IllegalArgumentException("Missing closing parenthesis")
                        }
                        consume()
                        inner
                    } else {
                        parseUnary()
                    }
                    applyFunction(token.name, arg)
                }
                else -> throw IllegalArgumentException("Syntax error")
            }
        }

        private fun applyFunction(name: String, arg: Double): Double {
            return when (name) {
                "sin" -> {
                    val rad = toRadiansIfNeeded(arg)
                    val s = sin(rad)
                    if (abs(s) < 1e-15) 0.0 else s
                }
                "cos" -> {
                    val rad = toRadiansIfNeeded(arg)
                    val c = cos(rad)
                    if (abs(c) < 1e-15) 0.0 else c
                }
                "tan" -> {
                    if (angleUnit == AngleUnit.DEG) {
                        val mod = ((arg % 180.0) + 180.0) % 180.0
                        if (abs(mod - 90.0) < 1e-11) throw ArithmeticException("Undefined (tan 90°)")
                    } else {
                        val cosVal = cos(arg)
                        if (abs(cosVal) < 1e-13) throw ArithmeticException("Undefined tangent")
                    }
                    val t = tan(toRadiansIfNeeded(arg))
                    if (abs(t) < 1e-15) 0.0 else t
                }
                "asin" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error: [-1, 1]")
                    fromRadiansIfNeeded(asin(arg))
                }
                "acos" -> {
                    if (arg < -1.0 || arg > 1.0) throw ArithmeticException("Domain error: [-1, 1]")
                    fromRadiansIfNeeded(acos(arg))
                }
                "atan" -> fromRadiansIfNeeded(atan(arg))
                "ln" -> {
                    if (arg <= 0.0) throw ArithmeticException("Domain error: x > 0")
                    ln(arg)
                }
                "log" -> {
                    if (arg <= 0.0) throw ArithmeticException("Domain error: x > 0")
                    log10(arg)
                }
                "sqrt" -> {
                    if (arg < 0.0) throw ArithmeticException("Domain error: x ≥ 0")
                    sqrt(arg)
                }
                "cbrt" -> cbrt(arg)
                "abs" -> abs(arg)
                else -> throw IllegalArgumentException("Unknown function: $name")
            }
        }

        private fun toRadiansIfNeeded(value: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toRadians(value) else value

        private fun fromRadiansIfNeeded(radians: Double): Double =
            if (angleUnit == AngleUnit.DEG) Math.toDegrees(radians) else radians

        private fun computeFactorial(value: Double): Double {
            if (value < 0.0 || value > 170.0 || abs(value - value.toLong()) > 1e-12) {
                throw ArithmeticException("Factorial requires integer 0..170")
            }
            val n = value.toInt()
            var acc = 1.0
            for (k in 2..n) {
                acc *= k.toDouble()
            }
            return acc
        }
    }
}
