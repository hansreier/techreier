package com.techreier.edrops.calc

import com.techreier.edrops.util.Trace.debug
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.TraceLevel
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class ExprUserFunctionTest {

    lateinit var calc: CalcDouble

    @BeforeEach
    fun setUp() {
        calc = CalcDouble()
        level = TraceLevel.INFO
        debug("")
    }

    /*
    @Test
    fun customFunctionTest() {
        calc[Op.X] = 3.0
        calc.customFunctions.
        calc.customFunctions.add(CustomFunction("f(x)", 1,1,"x^2", calc))
        calc.customFunctions.add(CustomFunction("f(y)", 1,1,"sin(y)", calc))
        calc.customFunctions[0].expr.parse()
        calc.customFunctions[1].expr.parse()
        calc.customFunctions[0].expr.calculate()
        assertEquals(9.0,  calc.result() as Double, 1e-9)
    }*/

    @Test
    fun nestedCustomFunctionSimulationTest() {
        val exprH = Expr(calc, "x + 1")
            exprH.parse()
        val exprG = Expr(calc, "x * 2")
            exprG.parse()
        val exprF = Expr(calc, "x ^ 2")
            exprF.parse()

        calc[Op.X] = 3.0

        // Simulate f(g(h(3))):
        exprH.calculate()
        calc[Op.X] = calc.result() as Double

        exprG.calculate()
        calc[Op.X] = calc.result() as Double

        exprF.calculate()

        assertEquals(64.0, exprF.result(), 1e-9)
        assertEquals(1, calc.stack.size)
    }

    @Test
    fun sumOfTwoCustomFunctionsSimulationTest() {

        val exprF = Expr(calc, "x ^ 2")
        exprF.parse()
        val exprG = Expr(calc, "x + 1")
        exprG.parse()

        calc[Op.X] = 3.0
        exprF.calculate(false)

        calc[Op.X] = 4.0
        exprG.calculate(false)

        calc.operate(Op.ADD, 2)
        assertEquals(14.0, calc.result() as Double, 1e-9)
    }

}
