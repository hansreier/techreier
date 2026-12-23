package com.techreier.edrops.calc

import com.techreier.edrops.config.logger
import com.techreier.edrops.exceptions.ParseException
import com.techreier.edrops.util.Trace.debug
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.TraceLevel
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.assertEquals

class ExprCommandTest {

    lateinit var calc: CalcDouble

    @BeforeEach
    fun setUp() {
        calc = CalcDouble()
        level = TraceLevel.INFO
        debug("")
    }

    @ParameterizedTest
    @ValueSource(strings = ["repeat", "else", "endif", "break"])
    fun simpleCommandTest(input: String) {
        val expr = Expr(calc, input)
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(TRUE, singleResult, 1e-9)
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
        assertEquals(TRUE, singleResult, 1e-9)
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
        assertEquals(FALSE, singleResult, 1e-9)
        assertEquals(1, calc.stack.size, "Single result is not returned")
    }

    @Test
    fun variableNumberOfArgumentsTest() {
        val input = "until(sum(-2;1;1))"  //Allowed due to the way booleans are handled, it is Double numbers.
        val expr = Expr(calc, input)
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(FALSE, singleResult, 1e-9)
    }

    @ParameterizedTest
    @ValueSource(strings = ["until", "if", "elseif", "print"])
    fun missingArgumentsTest(input: String) {
        val expr = Expr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(MISSING_ARGUMENTS, e.parseError.key)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "until(true;false)",
            "until(x < 3; y < 3; y < 5)",
            "until(select(x; true; false); false)",
            "if(x < 3; y < 3)",
            "elseif(x < 3; y < 3)"
        ]
    )
    fun wrongNoOfArgumentsTest(input: String) {
        val expr = Expr(calc, input)
        val e = assertThrows<ParseException> {
            expr.parse()
            logger.info("Reier")
        }
        assertEquals(WRONG_ARGUMENT_COUNT, e.parseError.key)
    }

    @Test
    fun ifTest() {
        val input = "if (x < 3)"
        val expr = Expr(calc, input)
        expr[Op.X] = 2.0
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(TRUE, singleResult, 1e-9)
        assertEquals(1, calc.stack.size, "Single result is not returned")
    }

    @Test
    fun elseIfTest() {
        val input = "elseif (x < 3)"
        val expr = Expr(calc, input)
        expr[Op.X] = 4.0
        expr.parse()
        expr.calculate()
        val singleResult = expr.result()
        assertNotNull(singleResult)
        assertEquals(FALSE, singleResult, 1e-9)
        assertEquals(1, calc.stack.size, "Single result is not returned")
    }

}
