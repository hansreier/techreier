package com.techreier.edrops.calc.utils

import com.techreier.edrops.calc.ILLEGAL_FUNCTION_NAME
import com.techreier.edrops.calc.ILLEGAL_VARIABLE_NAME
import com.techreier.edrops.exceptions.ParseException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test


class ParseTargetTest {

    @Test
    fun `simple variable`() {
        val result = parseTarget("x")
        assertEquals("x", result.name)
        assertFalse(result.isFunction)
        assertEquals("",result.unit)
    }

    @Test
    fun `variable with whitespace and uppercase`() {
        val result = parseTarget("  MyVar  ")
        assertEquals("myvar", result.name)
        assertFalse(result.isFunction)
        assertEquals("",result.unit)
    }

    // Variable tests
    @Test
    fun `variable with unit`() {
        val result = parseTarget("v {km/h}")
        assertEquals("v", result.name)
        assertFalse(result.isFunction)
        assertEquals("km/h", result.unit)
    }

    @Test
    fun `variable with unit without space and extra whitespace inside braces`() {
        val result = parseTarget("  speed{  m/s  }  ")
        assertEquals("speed", result.name)
        assertFalse(result.isFunction)
        assertEquals("m/s", result.unit)
    }

    @Test
    fun `variable with empty braces`() {
        val result = parseTarget("x {}")
        assertEquals("x", result.name)
        assertFalse(result.isFunction)
        assertEquals("", result.unit)
    }

    // Valid function test

    @Test
    fun `simple function`() {
        val result = parseTarget("f(x)")
        assertEquals("f", result.name)
        assertTrue(result.isFunction)
        assertEquals("",result.unit)
    }

    @Test
    fun `function with whitespace and uppercase`() {
        val result = parseTarget("  MyFunc ( x , y )  ")
        assertEquals("myfunc", result.name)
        assertTrue(result.isFunction)
        assertEquals("",result.unit)
    }

    // Errors variables

    @Test
    fun `empty variable name throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("   ")
        }
        assertEquals(ILLEGAL_VARIABLE_NAME, ex.parseError.key)
    }

    @Test
    fun `illegal variable name throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("123abc")
        }
        assertEquals(ILLEGAL_VARIABLE_NAME, ex.parseError.key)
    }

    @Test
    fun `unclosed brace in variable throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("v {m/s")
        }
        assertEquals(ILLEGAL_VARIABLE_NAME, ex.parseError.key)
    }

    @Test
    fun `reversed braces in variable throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("v }m/s{")
        }
        assertEquals(ILLEGAL_VARIABLE_NAME, ex.parseError.key)
    }

    @Test
    fun `missing variable name before unit throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget(" {m/s}")
        }
        assertEquals(ILLEGAL_VARIABLE_NAME, ex.parseError.key)
    }

    // Errors functions

    @Test
    fun `empty function name throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("(x)")
        }
        assertEquals(ILLEGAL_FUNCTION_NAME, ex.parseError.key)
    }

    @Test
    fun `illegal function name throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("1f(x)")
        }
        assertEquals(ILLEGAL_FUNCTION_NAME, ex.parseError.key)
    }

    @Test
    fun `function with unit syntax before paren throws`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("f {m/s}(x)")
        }
        assertEquals(ILLEGAL_FUNCTION_NAME, ex.parseError.key)
    }

    @Test
    fun `unclosed paren is not treated as function and throws illegal variable name`() {
        val ex = assertThrows(ParseException::class.java) {
            parseTarget("f(x")
        }
        assertEquals(ILLEGAL_VARIABLE_NAME, ex.parseError.key)
    }
}