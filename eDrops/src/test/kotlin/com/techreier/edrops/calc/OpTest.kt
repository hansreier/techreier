package com.techreier.edrops.calc

import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace.info
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.Trace.trace
import com.techreier.edrops.util.TraceLevel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class OpTest {

    @BeforeEach
    fun setUp() {
        level = TraceLevel.INFO
        trace("")
    }

    @Test
    fun operatorGroupsTest() {
        val calcOps = CalcDouble().operators
        val supportedFunctions = Op.functions.filter { it in calcOps }.toSet()

        info(Scope.CALC, Op.toString(Op.basicOperators))
        info(Scope.CALC, Op.toString(supportedFunctions))
        info(Scope.CALC, Op.toString(Op.constants))
        info(Scope.CALC, Op.toString(Op.parenthesis))
        info(Scope.CALC, Op.toString(Op.variables))


        assertTrue(Op.basicOperators.isNotEmpty())
        assertTrue(supportedFunctions.isNotEmpty())
        assertTrue(Op.constants.isNotEmpty())
        assertTrue(Op.parenthesis.isNotEmpty())
        assertTrue(Op.variables.isNotEmpty())

        assertTrue(Op.toString(Op.basicOperators).isNotBlank())
        assertTrue(Op.toString(supportedFunctions).isNotBlank())
        assertTrue(Op.toString(Op.constants).isNotBlank())

        assertTrue(Op.SIN in supportedFunctions)
        assertTrue(Op.SELECT in supportedFunctions)
        assertTrue(Op.GT in calcOps)
        assertTrue(Op.GTE in calcOps)
        assertTrue(Op.EQ in calcOps)
        assertTrue(Op.NEQ in calcOps)

        assertTrue(Op.basicOperators.intersect(Op.functions).isEmpty())
    }

    @Test
    fun findComparisonOperatorsTest() {
        val ops = CalcDouble().operators
        assertEquals(OpMatch(Op.GTE), Op.operator(">= 5", 0, ops))
        assertEquals(OpMatch(Op.LTE), Op.operator("<= 5", 0, ops))
        assertEquals(OpMatch(Op.EQ), Op.operator("== 5", 0, ops))
        assertEquals(OpMatch(Op.NEQ), Op.operator("!= 5", 0, ops))
        assertEquals(OpMatch(Op.GT), Op.operator("> 5", 0, ops))
        assertEquals(OpMatch(Op.LT), Op.operator("< 5", 0, ops))
    }

    @Test
    fun findComparisonOperatorsWithoutSpaceTest() {
        val ops = CalcDouble().operators
        assertEquals(OpMatch(Op.GTE), Op.operator("10>=5", 2, ops))
        assertEquals(OpMatch(Op.LTE), Op.operator("10<=5", 2, ops))
        assertEquals(OpMatch(Op.EQ), Op.operator("10==5", 2, ops))
        assertEquals(OpMatch(Op.NEQ), Op.operator("10!=5", 2, ops))
        assertEquals(OpMatch(Op.GT), Op.operator("10>5", 2, ops))
        assertEquals(OpMatch(Op.LT), Op.operator("10<5", 2, ops))
    }

    @Test
    fun findFunctionAndCaseInsensitiveTest() {
        val ops = CalcDouble().operators
        assertEquals(OpMatch(Op.SIN,), Op.operator("sin(1)", 0, ops))
        assertEquals(OpMatch(Op.SIN), Op.operator("SIN(1)", 0, ops))
        assertEquals(OpMatch(Op.SELECT), Op.operator("select(1;2;1)", 0, ops))
        assertEquals(OpMatch(Op.LOG2), Op.operator("log2(8)", 0, ops))
    }

    @Test
    fun partialWordShouldNotMatchFunctionTest() {
        val ops = CalcDouble().operators
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("sinus(1)", 0, ops))
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("selected", 0, ops))
    }

    @Test
    fun unknownOrEmptyInputReturnsErrorTest() {
        val ops = CalcDouble().operators
        assertEquals(OpMatch(error = UNKNOWN_OPERATOR, operator = "#"), Op.operator("#", 0, ops))
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("", 0, ops))
        assertEquals(OpMatch(error = UNKNOWN_OPERATOR, operator = "1"), Op.operator("123", 0, ops))
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("???", 0, ops))
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("abc", 3, ops))
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("sing", 0, ops))
        assertEquals(OpMatch(op = Op.SIN), Op.operator("sin#", 0, ops))
        assertEquals(OpMatch(error = UNKNOWN_OPERATOR, operator = "#"), Op.operator("sin#", 3, ops))
    }


    @Test
    fun operatorPrecedenceOrderTest() {
        assertTrue(Op.GT.prior > Op.ADD.prior)
        assertTrue(Op.LT.prior > Op.ADD.prior)
        assertTrue(Op.GTE.prior > Op.ADD.prior)
        assertTrue(Op.LTE.prior > Op.ADD.prior)
        assertTrue(Op.EQ.prior > Op.ADD.prior)
        assertTrue(Op.NEQ.prior > Op.ADD.prior)
    }

    @Test
    fun operatorUnderScoreTest() {
        val ops = CalcDouble().operators
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("_si", 0, ops))
        assertEquals(OpMatch(error = UNPARSEABLE), Op.operator("sin_x", 0, ops))
        assertEquals(OpMatch(Op.SIN), Op.operator("sin", 0, ops))
        assertEquals(OpMatch(Op.LTE), Op.operator("<=", 0, ops))
    }
}
