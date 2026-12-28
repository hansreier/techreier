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
        level = TraceLevel.TRACE
        debug("")
    }


    @Test
    fun customFunctionTest() {
        calc["x"] = 3.0
        val exprfx = Expr(calc,"x^2" )
        val exprgy = Expr(calc,"x^2" )
        val fx = CustomFunction("f(x)", 1,1,exprfx, calc)
        val gy = CustomFunction("f(x)", 1,1,exprgy, calc)
        calc.customFunctions = setOf(fx, gy)
        calc.customFunctions.forEach {
           val expr = (it as CustomFunction).expr
           expr.parse()
           expr.calculate()
        }

        assertEquals(9.0,  calc.result() as Double, 1e-9)
    }

    @Test
    fun nestedCustomFunctionSimulationTest() {

        calc["x"] = 3.0

        val exprH = Expr(calc, "x + 1")
            exprH.parse()
        val exprG = Expr(calc, "x * 2")
            exprG.parse()
        val exprF = Expr(calc, "x ^ 2")
            exprF.parse()

        // Simulate f(g(h(3))):
        exprH.calculate()
        calc["x"] = calc.result() as Double

        exprG.calculate()
        calc["x"] = calc.result() as Double

        exprF.calculate()

        assertEquals(64.0, exprF.result(), 1e-9)
        assertEquals(1, calc.stack.size)
    }

    @Test
    fun twpCustomFunctionsTest() {
        calc["x"] = 3.0
        val exprfx = Expr(calc,"x^2" )
        val exprgy = Expr(calc,"x*2" )
        val fx = CustomFunction("f(x)", 1,1,exprfx, calc)
        val gy = CustomFunction("g(y)", 1,1,exprgy, calc)
        calc.customFunctions = setOf(fx, gy)
        calc.customFunctions.forEach {
            val expr = (it as CustomFunction).expr  //exprStr
            expr.parse()
            expr.calculate(false)
        }
        calc.operate(Op.ADD, 2)
        assertEquals(15.0, calc.result() as Double, 1e-9)
    }

    @Test
    fun customFunctionStackFlowTest() {
        val calc = CalcDouble()
        calc["x"] = 3.0

        val exprfx = Expr(calc,"x^2" )
        val exprgy = Expr(calc,"x + 1" )

        val fx = CustomFunction("f(x)", 1, 1, exprfx, calc)
        val gy = CustomFunction("g(x)", 1, 1, exprgy, calc)
        calc.customFunctions = setOf(fx, gy)

        calc.enter(10.0)


        val exprF = Expr(calc, exprfx.expr)
        exprF.parse()
        exprF.calculate(false)
        calc.enter(2.0)
        calc.operate(Op.MULTIPLY, 2)

        // 10 - (f(x) * 2)  -> -8.0
        calc.operate(Op.SUBTRACT, 2)

        // g(x) / 2
        val exprG = Expr(calc, exprgy.expr)
        exprG.parse()
        exprG.calculate(false)
        calc.enter(2.0)
        calc.operate(Op.DIVIDE, 2)

        // -8.0 + (g(x) / 2) -> -6.0
        calc.operate(Op.ADD, 2)

        assertEquals(-6.0, calc.result() as Double, 1e-9)
        calc.traceStack()
    }

    @Test
    fun customFunctionExprTest() {
        val calc = CalcDouble()
        calc[Op.RES] = 3.0

        val exprfx = Expr(calc, "res^2" )
        val fx = CustomFunction("f(x)", 1, 1, exprfx, calc)
        calc.setCustomFunction(fx)
        fx.expr.parse()

        val expr = Expr(calc, "")

        val tokens = listOf(
            NumberToken(argument = 3.0, pos = 1),
            OperatorToken(operator = Op.RES, pos = 7, noArgs = 0),        // f argument
            OperatorToken(operator = fx, pos = 5, noArgs = 1),       // CustomFunction operator
            OperatorToken(operator = Op.ADD, pos = 3, noArgs = 2),
            NumberToken(argument = 3.0, pos = 10),
            OperatorToken(operator = Op.MULTIPLY, pos = 9, noArgs = 2)
        )

        expr.tokens.clear()
        expr.tokens.addAll(tokens)

        expr.calculate()

        assertEquals(36.0, calc.result() as Double, 1e-9)
        calc.traceStack()
    }

}
