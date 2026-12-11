package com.laura.launcher.feature.home

import java.util.Locale

/**
 * Lightweight arithmetic evaluator for universal search in the A-Z drawer (e.g. "125*14").
 */
internal fun evaluateMathOrNull(expr: String): String? {
    val clean = expr.replace(" ", "").replace(",", ".")
    if (clean.isEmpty() || clean.all { it.isDigit() || it == '.' }) return null
    if (!clean.any { it in charArrayOf('+', '-', '*', '/') }) return null
    return runCatching {
        var pos = 0
        fun peek(): Char? = clean.getOrNull(pos)
        fun next(): Char = clean[pos++]

        fun parseNumber(): Double {
            val start = pos
            if (peek() == '+' || peek() == '-') pos++
            while (peek()?.let { it.isDigit() || it == '.' } == true) pos++
            return clean.substring(start, pos).toDouble()
        }

        fun parseFactor(): Double = if (peek() == '(') {
            next()
            val v = run {
                var x = parseFactor()
                while (peek() == '*' || peek() == '/') {
                    val op = next()
                    val y = parseFactor()
                    x = if (op == '*') x * y else x / y
                }
                x
            }
            if (peek() == ')') next()
            v
        } else {
            parseNumber()
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (peek() == '*' || peek() == '/') {
                val op = next()
                val y = parseFactor()
                x = if (op == '*') x * y else x / y
            }
            return x
        }

        var x = parseTerm()
        while (peek() == '+' || peek() == '-') {
            val op = next()
            val y = parseTerm()
            x = if (op == '+') x + y else x - y
        }
        if (pos != clean.length || x.isNaN() || x.isInfinite()) return null
        if (x % 1.0 == 0.0) x.toLong().toString() else String.format(Locale.US, "%.4f", x).trimEnd('0').trimEnd('.')
    }.getOrNull()
}
