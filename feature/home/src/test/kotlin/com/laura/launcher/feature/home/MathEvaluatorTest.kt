package com.laura.launcher.feature.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MathEvaluatorTest {

    @Test
    fun `evaluates basic arithmetic operators`() {
        assertEquals("5", evaluateMathOrNull("2+3"))
        assertEquals("6", evaluateMathOrNull("10-4"))
        assertEquals("1750", evaluateMathOrNull("125*14"))
        assertEquals("5", evaluateMathOrNull("20/4"))
    }

    @Test
    fun `respects operator precedence and whitespace`() {
        assertEquals("14", evaluateMathOrNull("2+3*4"))
        assertEquals("7", evaluateMathOrNull("10-6/2"))
        assertEquals("28", evaluateMathOrNull(" 12 + 8 * 2 "))
    }

    @Test
    fun `evaluates decimals with dot and comma separators`() {
        assertEquals("3.75", evaluateMathOrNull("1.5+2.25"))
        assertEquals("3", evaluateMathOrNull("1,5*2"))
        assertEquals("2.5", evaluateMathOrNull("10/4"))
    }

    @Test
    fun `evaluates parenthesized factors`() {
        assertEquals("10", evaluateMathOrNull("(2*3)+4"))
        assertEquals("8", evaluateMathOrNull("2*(12/3)"))
        assertEquals("10", evaluateMathOrNull("(10/2)*(6/3)"))
    }

    @Test
    fun `returns null for invalid or non-arithmetic inputs`() {
        assertNull(evaluateMathOrNull(""))
        assertNull(evaluateMathOrNull("   "))
        assertNull(evaluateMathOrNull("42"))
        assertNull(evaluateMathOrNull("3.14"))
        assertNull(evaluateMathOrNull("chrome"))
        assertNull(evaluateMathOrNull("hello+world"))
        assertNull(evaluateMathOrNull("5+"))
        assertNull(evaluateMathOrNull("*3"))
        assertNull(evaluateMathOrNull("1/0"))
        assertNull(evaluateMathOrNull("0/0"))
    }
}
