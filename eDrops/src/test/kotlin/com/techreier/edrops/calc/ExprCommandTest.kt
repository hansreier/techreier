package com.techreier.edrops.calc

import com.techreier.edrops.util.Trace.debug
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.TraceLevel
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import kotlin.test.assertEquals

class ExprCommandTest {

    lateinit var calc: CalcDouble

    @BeforeEach
    fun setUp() {
        calc = CalcDouble()
        level = TraceLevel.INFO
        debug("")
    }

    @Test
    fun repeatTest() {
        val input = "repeat"
        val expr = Expr(calc, input)
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(1.0, singleResult, 1e-9)
        assertEquals(1, calc.stack.size, "Single result is not returned")
    }

    @Test
    fun printTest() {
        val input = """
            print("x";x;"y";y)
        """.trimIndent()
        val expr = Expr(calc, input)
        expr[Op.X] = 4.0
        expr[Op.Y] = 3.0
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(1.0, singleResult, 1e-9)
        assertEquals(1, calc.stack.size, "Single result is not returned")
        assertEquals(1, calc.printRows.size)
        assertEquals("x", calc.printRows[0].values[0])
        assertEquals("4", calc.printRows[0].values[1])
        assertEquals("y", calc.printRows[0].values[2])
        assertEquals("3", calc.printRows[0].values[3])
    }

    @Test
    fun untilTest() {
        val input = "until(x < 3)"
        val expr = Expr(calc, input)
        expr[Op.X] = 4.0
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(0.0, singleResult, 1e-9)
        assertEquals(1, calc.stack.size, "Single result is not returned")
    }

}
