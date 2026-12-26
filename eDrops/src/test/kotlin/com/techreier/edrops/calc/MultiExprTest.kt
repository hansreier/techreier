package com.techreier.edrops.calc

import com.techreier.edrops.util.Trace
import com.techreier.edrops.calc.utils.errorIndicator
import com.techreier.edrops.calc.utils.sanitize
import com.techreier.edrops.exceptions.CalcException
import com.techreier.edrops.exceptions.ParseException
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.Trace.trace
import com.techreier.edrops.util.TraceLevel
import com.techreier.edrops.util.Scope
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class MultiExprTest {

    val calc = CalcDouble()

    @BeforeEach
    fun setUp() {
        level = TraceLevel.TRACE
        trace("")
        calc[Op.RADIANS] = FALSE
    }

    @Test
    fun happyTest() {

        val input = """
            // A very simple happy expression to parse;
            x = 5;
            // And then we calculate y og z;
            y = 3 * x;
            z = x + y;
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(5.0, expr[Op.X])
        assertEquals(15.0, expr[Op.Y])
        assertEquals(20.0, expr[Op.Z])
    }

    @Test
    fun happyOneExpressionTest() {

        val input = """
            // A very simple happy expression to parse;
            x = sin(90)+cos(90)
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(1.0, expr[Op.X])
    }

    @Test
    fun uninitializedVariableTest() { // Fails on calculate, not parse
        val input = "sin(x)"
        val expr = MultiExpr(calc, input)
        expr.parse()
        val e = assertThrows<CalcException> { expr.calculate() }
        assertEquals(UNKNOWN_VARIABLE, e.key)
    }

    @Test
    fun unknownKeyWordTest() { // Fails on calculate, not parse

        val input = "sin(æ)"
        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(UNPARSEABLE, e.parseError.key)
    }

    @Test
    fun loopTest() {

        val input = """
            x = 30;
            repeat;
                x = x + 1;
                y = x - 30;
                print(x; y; y^2);
            until (x > 35);
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(36.0, expr[Op.X])
    }

    @Test
    fun noAssigmentTest() {

        val input = "sin(90)"

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(1.0, expr[Op.RES])

    }

    @Test
    fun noAssignmentMultiExpressionTest() {

        val input = """
            x = 90;
            sin(x);
            res+3
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(4.0, expr[Op.RES])

    }

    @Test
    fun semiColonForgottenTest() {

        val input = """
            x = 5
            y = 3 * x
            z = x + y
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        assertThrows<ParseException> { expr.parse() }
    }

    @Test
    fun userDefinedVariableTest() {

        val input = """
            // A very simple happy expression to parse;
            y = 1;
            reier = 4  + y;
            reier = reier;
            hans = reier + 3;
            z = hans + reier + y;
        """.trimIndent()

        val expr = MultiExpr(calc, input)

        expr.parse()
        expr.calculate()
        assertEquals(1.0, expr[Op.Y])
        assertEquals(5.0, expr[VarOp("reier")])
        assertEquals(8.0, expr[VarOp("hans")])
        assertEquals(14.0, expr[Op.Z])
    }

    @Test
    fun illegalUserDefinedVariableTest() {

        val input = """
            // Should really fail;
            y = 1;
            sin = 4  + y;
            hans = sin + 3;
          
        """.trimIndent()

        val e = assertThrows<ParseException> {
            val expr = MultiExpr(calc, input)
            expr.parse()
        }
        val errorIndicator = errorIndicator(input.sanitize(), e.parseError)
        Trace.info(errorIndicator)
        assertEquals(ILLEGAL_VARIABLE, e.parseError.key)
    }

    @Test
    fun parseErrorTest() {

        val input = "   x = 5;   y = 3 * x-3;   z = x + y;   "

        val e = assertThrows<ParseException> {
            val expr = MultiExpr(calc, input)
            expr.parse()
        }
        val errorIndicator = errorIndicator(input.sanitize(), e.parseError)
        Trace.info(errorIndicator)
        assertEquals("   x = 5;   y = 3 * x???-3;   z = x + y;   ", errorIndicator )
    }

    @Test
    fun repeatedCalcTest() {
        val startValues = """
           dx = 0.1;
           x = 0;
        """.trimIndent()

        val start = MultiExpr(calc, startValues)
        start.parse()
        start.calculate()

        val input = """
           y = sin(x) + cos(x);
           x = x + dx;
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        do {
            expr.calculate()
            trace(Scope.CALC,"x=${calc[Op.X]}, y=${calc[Op.Y]}")
        } while (calc[Op.X] < 3)

    }

    @Test
    fun emptyInMiddleTest() {
        val input = "   x = 5;   ;   y = x + 2; x  "

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(5.0, calc[Op.X])
        assertEquals(7.0, calc[Op.Y])
        assertEquals(5.0, calc[Op.RES])
    }

    @Test
    fun emptyTest() {
        val input = "  ;   ;   "

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()
    }

    @Test
    fun happyFunctionTest() {

        val input = """
            x = 3;
            f(x) = x^2;
            y = f(x) * 2;
            y2 = f(x) + 2;
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(3.0, expr[Op.X])
        assertEquals(18.0, expr[Op.Y])
        assertEquals(11.0, expr["y2"])
    }

    @Test
    fun functionFirstTest() {

        val input = """
        
            f(x) = x^2;
            
            x = 3;
            f(x)
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(9.0, expr[Op.RES])
    }

    @Test
    fun nameCollisionTest() {

        val input = "x(x) = x^2; x=5; x(x)"
        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(25.0, expr[Op.RES])
    }

    @Test
    fun unusedArgumentTest() {  //TODO ReierAsk fix, perhaps add x to variable list
        val input = "x=-1; f(x) = pi; f(x)"
        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()
        assertEquals(Math.PI, expr[Op.RES], 1e-9)
    }

    @Test
    fun treeArgumentsTest() {
        val input = """
            f(x;y;z) = (x^2)/y + z; 
            x = 2; y = 2; z = 1;
            f(x;y;z)
        """.trimIndent()
        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()
        assertEquals(3.0, expr[Op.RES], 1e-9)
    }

    @Test
    fun Test2() {
        val input = """
            f(aa;bb;cc) = (aa^2)/bb + cc;
            aa = 2; bb = 2; cc = 1;
            aa+bb+cc;
            f(aa;bb;cc)
        """.trimIndent()
        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()
        assertEquals(2.0, expr["aa"], 1e-9)
        assertEquals(5.0, expr[Op.RES], 1e-9)
    }

    @Test
    fun nestedFunctionTest() {

        val input = """
            x = 3;
            f(x) = x^2;
            gg(x) = f(x + 1) * 2;
            y = f(f(x));
            y2 = gg(f(x) - 7);
            y3 = f(gg(x - 1) - 10);
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        expr.calculate()

        assertEquals(3.0, expr[Op.X])
        assertEquals(81.0, expr[Op.Y])      // f(f(3)) = f(9) = 81
        assertEquals(18.0, expr["y2"])      // g(9 - 7) = g(2) = f(3) * 2 = 18
        assertEquals(64.0, expr["y3"])      // f(g(2) - 10) = f(18 - 10) = f(8) = 64
    }

}