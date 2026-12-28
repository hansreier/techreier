package com.techreier.edrops.calc

import com.techreier.edrops.util.Trace.debug
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.TraceLevel
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class PreparseTest : TestBase() {

    val calc = CalcDouble()

    @BeforeEach
    fun setUp() {
        level = TraceLevel.DEBUG
        debug("")
    }

    @Test
    fun happyTest() {
        val input = "3.0(res)+pi"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.LEFTP, Op.RES, Op.RIGHTP, Op.ADD, Op.PI), calc, input)
    }

    @Test
    fun emptyTest() {
        val input = "  "
        assertPreparse(tokens(), calc, input)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "Bullshit",
            "sin dette er forferdelig mange argumenter til en sinus funksjon å være, alt for mange argumenterer det, bare tull faktisk",
            "(( ( (x ^ 2) + (y ^ 2) ) / ( (ugg - y) ^ 2 + 1 ) ) * ( (z) - (1) ) ) + ( ( (2.5) * x ) / ( y ) )"
        ]
    )
    fun unparseableFailsTest(input: String) {
        assertPreparseFails(UNPARSEABLE, calc, input)
    }

    @Test
    fun longExpressionTest() {
        val input = "(( ( (res ^ 2) + (pi ^ 2) ) / ( (res - pi) ^ 2 + 1 ) ) * ( (euler) - (1) ) ) + ( ( (2.5) * res ) / ( pi ) )"
        assertPreparse(
            tokens(Op.LEFTP, Op.LEFTP, Op.LEFTP, Op.LEFTP, Op.RES, Op.POW, 2.0, Op.RIGHTP, Op.ADD, Op.LEFTP),
            calc, input, 10
        )
    }

    @Test
    fun leftParenthesisFailsTest() {
        val input = "( sin(res) + cos((pi)"
        assertPreparseFails(TOO_MANY_LEFT_PARENTHESIS, calc, input)
    }

    @Test
    fun rightParenthesisFailsTest() {
        val input = "sin(res)) + cos(pi)"
        assertPreparseFails(TOO_MANY_RIGHT_PARENTHESIS, calc, input)
    }

    @Test
    fun doubleParenthesisOKTest() {
        val input = "sin((res))"
        assertPreparse(tokens(Op.SIN, Op.LEFTP, Op.LEFTP, Op.RES, Op.RIGHTP, Op.RIGHTP), calc, input)
    }

    @Test
    fun doubleParenthesis2OKTest() {
        val input = "hyp((res;pi))"
        assertPreparse(tokens(Op.HYP, Op.LEFTP, Op.LEFTP, Op.RES, Op.SEPARATOR,
            Op.PI, Op.RIGHTP, Op.RIGHTP), calc, input)
    }

    @Test
    fun subtractTest() {
        val input = "5- 3"
        assertPreparse(tokens(5,Op.SUBTRACT, 3), calc, input)
    }

    @Test
    fun subtractFromVariableTest() {
        val input = "res- 3"
        assertPreparse(tokens(Op.RES, Op.SUBTRACT, 3), calc, input)
    }

    @Test
    fun subtractFromConstantTest() {
        val input = "pi- 3"
        assertPreparse(tokens(Op.PI, Op.SUBTRACT, 3), calc, input)
    }

    @Test
    fun subtractVariableFromConstantTest() {
        val input = "pi- res"
        assertPreparse(tokens(Op.PI, Op.SUBTRACT, Op.RES), calc, input)
    }



    @Test
    fun negativeNumberOnlyTest() {
        val input = "-2"
        assertPreparse(tokens(-2), calc, input)
    }

    @Test
    fun negativeNumberAfterOperatorTest() {
        val input = "2^-2"
        assertPreparse(tokens(2, Op.POW, -2), calc, input)
    }

    @Test
    fun negativeNumberAfterRightParantesisTest() {
        val input = "2(-2)"
        assertPreparse(tokens(2, Op.MULTIPLY, Op.LEFTP, -2, Op.RIGHTP), calc,   input)
    }

    @ParameterizedTest
    @ValueSource(strings = ["3 *  / 5", "4-^3 +3"])
    fun missingOperandFailsTest(input: String) {
        assertPreparseFails(MISSING_OPERAND, calc, input)
    }

    @Test
    fun doubleFunkFailsTest() {
        val input = "sin sin(3)"
        assertPreparseFails(CONSECUTIVE_FUNCTIONS, calc, input)
    }

    @Test
    fun varVarOKTest() {
        val input = "res pi"
        assertPreparse(tokens(Op.RES, Op.MULTIPLY, Op.PI), calc, input)
    }

    @Test
    fun numberVarOKTest() {
        val input = "3 res"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.RES), calc, input)
    }

    @Test
    fun numberVariableExponentialOKTest() {
        val input = "3res^4"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.RES, Op.POW, 4.0), calc, input)
    }

    @Test
    fun numberLeftParenthesisOKTest() {
        val input = "3(res+5)"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.LEFTP, Op.RES, Op.ADD, 5.0, Op.RIGHTP), calc, input)
    }

    @Test
    fun followingParenthesisOKTest() {
        val input = "(res + 5)(res - 3)"
        assertPreparse(
            tokens(
                Op.LEFTP, Op.RES, Op.ADD, 5.0, Op.RIGHTP, Op.MULTIPLY,
                Op.LEFTP, Op.RES, Op.SUBTRACT, 3.0, Op.RIGHTP
            ), calc, input
        )
    }

    @Test
    fun justFunctionTest() { // Will be checked later when parsing
        val input = "sin"
        assertPreparse(tokens(Op.SIN), calc, input)
    }

    @Test
    fun justMinusTest() {
        val input = "-"
        assertPreparse(tokens(Op.NEGATE), calc, input)
    }

    @Test
    fun minusNegativeNumberTest() {
        val input = "3 --2"
        assertPreparse(tokens(3, Op.SUBTRACT, -2), calc, input)
    }

    @Test
    fun minusSpaceNegativeNumberTest() {
        val input = "3 - -2"
        assertPreparse(tokens(3, Op.SUBTRACT, -2), calc, input)
    }

    @Test
    fun negateTest() {
        val input = "-res"
        assertPreparse(tokens(Op.NEGATE, Op.RES), calc, input)
    }

    @Test
    fun negateTest2() {
        val input = "- res"
        assertPreparse(tokens(Op.NEGATE, Op.RES), calc, input)
    }

    @Test
    fun minusParenthesisNegativeNumberTest() {
        val input = "3 -(-2)"
        assertPreparse(tokens(3, Op.SUBTRACT, Op.LEFTP, -2, Op.RIGHTP), calc, input)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "5-3",
            "res 3",
            "3 * 3..2",
            "hyp(3 4)"
        ]
    )
    fun missingOperatorFailsTest(input: String) {
        assertPreparseFails(MISSING_OPERATOR, calc, input)
    }

    @ParameterizedTest
    @ValueSource(strings = ["+3", "3+"])
    fun misplacedOperatorFailsTest(input: String) {
        assertPreparseFails(MISPLACED_OPERATOR, calc, input)
    }

    @ParameterizedTest
    @ValueSource(strings = [")+2", "3+("])
    fun misplacedParenthesisFailsTest(input: String) {
        assertPreparseFails(MISPLACED_PARENTHESIS, calc, input)
    }

    @Test
    fun separatorOKTest() {
        val input = "3+hyp(4;5)"
        assertPreparse(tokens(
            3, Op.ADD, Op.HYP, Op.LEFTP, 4, Op.SEPARATOR, 5, Op.RIGHTP
            ), calc, input
        )
    }

    @ParameterizedTest
    @ValueSource(strings = [";", "sin(33); cos(44)"])
    fun separatorNotInFunctionFailsTest(input: String) {
        assertPreparseFails(SEPARATOR_NOT_IN_FUNCTION, calc, input)
    }


    @ParameterizedTest
    @ValueSource(
        strings = [
            "sin(;33)",
            "sin(33;)",
            "hyp(3; ;4)",
            "hyp(+;5)",
            "hyp( ; -5)",
            "sin( ; -5)"
        ]
    )
    fun misplacedSeparatorFailsTest(input: String) {
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }


    @Test
    fun separatorBeforeOperatorTest() {
        val input = "hyp(3;- 5)"
        assertPreparse(tokens(Op.HYP, Op.LEFTP,  3, Op.SEPARATOR, Op.NEGATE, 5, Op.RIGHTP), calc, input)
    }

    @Test
    fun separatorBeforeMinusTest() {
        val input = "hyp(res; -5)"
        assertPreparse(tokens(Op.HYP, Op.LEFTP, Op.RES, Op.SEPARATOR, -5, Op.RIGHTP), calc, input)
    }

    @Test
    fun repeatTest() {
        val input = "repeat"
        assertPreparse(tokens(Op.REPEAT), calc, input)
    }

    @Test
    fun printTest() {
        val input = """
            print("res";res;"radians";radians)
        """.trimIndent()
        assertPreparse(tokens(Op.PRINT, Op.LEFTP,  "res",
            Op.SEPARATOR, Op.RES,
            Op.SEPARATOR, "radians", Op.SEPARATOR, Op.RADIANS, Op.RIGHTP), calc, input)
    }

    @Test
    fun untilTest() {
        val input = "until(res<3)"
        assertPreparse(tokens(Op.UNTIL, Op.LEFTP, Op.RES, Op.LT, 3, Op.RIGHTP), calc, input)

    }

    @ParameterizedTest
    @ValueSource(strings = ["3()", "sin()", "until()"])
    fun emptyParenthesisFailsTest(input: String) {
        assertPreparseFails(EMPTY_PARENTHESIS, calc, input)
    }

    @Test
    fun ifTest() {
        val input = "if (res<3)"
        assertPreparse(tokens(Op.IF, Op.LEFTP, Op.RES, Op.LT, 3, Op.RIGHTP), calc, input)

    }

    @Test
    fun elseTest() {
        val input = "else"
        assertPreparse(tokens(Op.ELSE), calc, input)
    }

    @Test
    fun elseIfTest() {
        val input = "elseIf ( res > 5)"
        assertPreparse(tokens(Op.ELSEIF, Op.LEFTP, Op.RES, Op.GT, 5, Op.RIGHTP), calc, input)
    }

    @Test
    fun endIfTest() {
        val input = "endif"
        assertPreparse(tokens(Op.ENDIF), calc, input)
    }

    @Test
    fun breakTest() {
        val input = "break"
        assertPreparse(tokens(Op.BREAK), calc, input)
    }

}

