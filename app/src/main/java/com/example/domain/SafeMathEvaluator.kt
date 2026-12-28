package com.example.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Pure safe recursive-descent arithmetic evaluator for Spotlight quick calculations.
 * Supports +, -, *, ×, /, ÷, %, parentheses, unary minus, and French comma or dot decimals.
 */
object SafeMathEvaluator {

    fun evaluate(rawInput: String): String? {
        val cleaned = rawInput
            .trim()
            .replace('×', '*')
            .replace('x', '*')
            .replace('X', '*')
            .replace('÷', '/')
            .replace(',', '.')
            .replace(" ", "")

        if (cleaned.isEmpty()) return null
        // Must contain at least one arithmetic operator so plain numbers don't clutter Spotlight
        if (!cleaned.any { it == '+' || it == '-' || it == '*' || it == '/' || it == '%' }) {
            return null
        }
        // Reject unsupported characters
        if (!cleaned.all { it.isDigit() || it in "+-*/%()." }) {
            return null
        }

        val parser = Parser(cleaned)
        val result = parser.parseExpression() ?: return null
        if (!parser.isAtEnd() || result.isNaN() || result.isInfinite()) return null

        val symbols = DecimalFormatSymbols(Locale.FRANCE)
        val formatter = DecimalFormat("#,##0.######", symbols)
        return formatter.format(result)
    }

    private class Parser(private val text: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= text.length

        private fun peek(): Char? = text.getOrNull(pos)

        private fun consume(): Char = text[pos++]

        fun parseExpression(): Double? {
            var left = parseTerm() ?: return null
            while (pos < text.length) {
                val op = peek()
                if (op == '+' || op == '-') {
                    consume()
                    val right = parseTerm() ?: return null
                    left = if (op == '+') left + right else left - right
                } else {
                    break
                }
            }
            return left
        }

        private fun parseTerm(): Double? {
            var left = parseFactor() ?: return null
            while (pos < text.length) {
                val op = peek()
                if (op == '*' || op == '/' || op == '%') {
                    consume()
                    val right = parseFactor() ?: return null
                    left = when (op) {
                        '*' -> left * right
                        '/' -> if (right == 0.0) return null else left / right
                        else -> if (right == 0.0) return null else left % right
                    }
                } else {
                    break
                }
            }
            return left
        }

        private fun parseFactor(): Double? {
            return when (peek()) {
                '+' -> {
                    consume()
                    parseFactor()
                }
                '-' -> {
                    consume()
                    parseFactor()?.let { -it }
                }
                '(' -> {
                    consume()
                    val inner = parseExpression() ?: return null
                    if (peek() != ')') return null
                    consume()
                    inner
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double? {
            val start = pos
            var hasDot = false
            while (pos < text.length) {
                val ch = text[pos]
                when {
                    ch.isDigit() -> pos++
                    ch == '.' && !hasDot -> {
                        hasDot = true
                        pos++
                    }
                    else -> break
                }
            }
            if (start == pos) return null
            val token = text.substring(start, pos)
            if (token == ".") return null
            return token.toDoubleOrNull()
        }
    }
}
