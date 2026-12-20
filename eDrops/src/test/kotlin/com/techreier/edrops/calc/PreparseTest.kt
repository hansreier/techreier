package com.techreier.edrops.calc

import com.techreier.edrops.util.Trace.debug
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.TraceLevel
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class PreparseTest : TestBase() {

    val calc = CalcDouble()

    @BeforeEach
    fun setUp() {
        level = TraceLevel.DEBUG
        debug("")
    }

    @Test
    fun happyTest() {
        val input = "3.0(x)+y"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.LEFTP, Op.X, Op.RIGHTP, Op.ADD, Op.Y), calc, input)
    }

    @Test
    fun emptyTest() {
        val input = "  "
        assertPreparse(tokens(), calc, input)
    }

    @Test
    fun expressionNotFoundTest() {
        val input = "Bullshit"
        assertPreparseFails(UNPARSEABLE, calc, input)
    }

    @Test
    fun longExpressionNotFoundTest() {
        val input = "sin dette er forferdelig mange argumenter til en sinus funksjon å være, alt for mange argumenter" +
                "er det, bare tull faktisk"
        assertPreparseFails(UNPARSEABLE, calc, input)
    }

    @Test
    fun longExpressionTest() {
        val input = "(( ( (x ^ 2) + (y ^ 2) ) / ( (x - y) ^ 2 + 1 ) ) * ( (z) - (1) ) ) + ( ( (2.5) * x ) / ( y ) )"
        assertPreparse(
            tokens(Op.LEFTP, Op.LEFTP, Op.LEFTP, Op.LEFTP, Op.X, Op.POW, 2.0, Op.RIGHTP, Op.ADD, Op.LEFTP),
            calc, input, 10
        )
    }

    @Test
    fun longExpressionFailsTest() {
        val input = "(( ( (x ^ 2) + (y ^ 2) ) / ( (ugg - y) ^ 2 + 1 ) ) * ( (z) - (1) ) ) + ( ( (2.5) * x ) / ( y ) )"
        assertPreparseFails(UNPARSEABLE, calc, input)
    }

    @Test
    fun leftParenthesisFailsTest() {
        val input = "( sin(x) + cos((y)"
        assertPreparseFails(TOO_MANY_LEFT_PARENTHESIS, calc, input)
    }

    @Test
    fun rightParenthesisFailsTest() {
        val input = "sin(x)) + cos(y)"
        assertPreparseFails(TOO_MANY_RIGHT_PARENTHESIS, calc, input)
    }

    @Test
    fun doubleParenthesisOKTest() {
        val input = "sin((x))"
        assertPreparse(tokens(Op.SIN, Op.LEFTP, Op.LEFTP, Op.X, Op.RIGHTP, Op.RIGHTP), calc, input)
    }

    @Test
    fun doubleParenthesis2OKTest() {
        val input = "hyp((x;y))"
        assertPreparse(tokens(Op.HYP, Op.LEFTP, Op.LEFTP, Op.X, Op.SEPARATOR,
            Op.Y, Op.RIGHTP, Op.RIGHTP), calc, input)
    }

    @Test
    fun compressedSubtractTest() {
        val input = "5-3"
        assertPreparseFails(MISSING_OPERATOR, calc, input)
    }

    @Test
    fun subtractTest() {
        val input = "5- 3"
        assertPreparse(tokens(5,Op.SUBTRACT, 3), calc, input)
    }

    @Test
    fun subtractFromVariableTest() {
        val input = "x- 3"
        assertPreparse(tokens(Op.X, Op.SUBTRACT, 3), calc, input)
    }

    @Test
    fun subtractFromConstantTest() {
        val input = "pi- 3"
        assertPreparse(tokens(Op.PI, Op.SUBTRACT, 3), calc, input)
    }

    @Test
    fun subtractVariableFromConstantTest() {
        val input = "pi- x"
        assertPreparse(tokens(Op.PI, Op.SUBTRACT, Op.X), calc, input)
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

    @Test
    fun minusTest() {
        val input = "5 - -3"
        assertPreparse(tokens(5.0, Op.SUBTRACT, -3.0), calc, input)
    }

    @Test
    fun doubleOperatorFailsTest() {
        val input = "3 *  / 5"
        assertPreparseFails(MISSING_OPERAND, calc, input)
    }

    @Test
    fun doubleFunkFailsTest() {
        val input = "sin sin(3)"
        assertPreparseFails(CONSECUTIVE_FUNCTIONS, calc, input)
    }

    @Test
    fun varVarOKTest() {
        val input = "x y"
        assertPreparse(tokens(Op.X, Op.MULTIPLY, Op.Y), calc, input)
    }

    @Test
    fun varNumberFailsTest() {
        val input = "x 3"
        assertPreparseFails(MISSING_OPERATOR, calc, input)
    }

    @Test
    fun numberVarOKTest() {
        val input = "3 x"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.X), calc, input)
    }

    @Test
    fun numberVariableExponentialOKTest() {
        val input = "3x^4"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.X, Op.POW, 4.0), calc, input)
    }

    @Test
    fun numberLeftParenthesisOKTest() {
        val input = "3(x+5)"
        assertPreparse(tokens(3.0, Op.MULTIPLY, Op.LEFTP, Op.X, Op.ADD, 5.0, Op.RIGHTP), calc, input)
    }

    @Test
    fun emptyParenthesisFailsTest() {
        val input = "3()"
        assertPreparseFails(EMPTY_PARENTHESIS, calc, input)
    }

    @Test
    fun followingParenthesisOKTest() {
        val input = "(x + 5)(x - 3)"
        assertPreparse(
            tokens(
                Op.LEFTP, Op.X, Op.ADD, 5.0, Op.RIGHTP, Op.MULTIPLY,
                Op.LEFTP, Op.X, Op.SUBTRACT, 3.0, Op.RIGHTP
            ), calc, input
        )
    }

    @Test
    fun justFunctionTest() { // Will be checked later when parsing
        val input = "sin"
        assertPreparse(tokens(Op.SIN), calc, input)
    }

    @Test
    fun justFunctionEmptyArgumentsTest() { // Will be checked later when parsing
        val input = "sin()"
        assertPreparseFails(EMPTY_PARENTHESIS, calc, input)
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
        val input = "-x"
        assertPreparse(tokens(Op.NEGATE, Op.X), calc, input)
    }

    @Test
    fun negateTest2() {
        val input = "- x"
        assertPreparse(tokens(Op.NEGATE, Op.X), calc, input)
    }

    @Test
    fun minusParenthesisNegativeNumberTest() {
        val input = "3 -(-2)"
        assertPreparse(tokens(3, Op.SUBTRACT, Op.LEFTP, -2, Op.RIGHTP), calc, input)
    }

    @Test
    fun strangeNumberFailsTest() {
        val input = "3 * 3..2"
        assertPreparseFails(MISSING_OPERATOR, calc, input)
    }

    @Test
    fun strangeExponentFailsTest() {
        val input = "4-^3 +3"
        assertPreparseFails(MISSING_OPERAND, calc, input)
    }

    @Test
    fun misplacedOperatorTest() {
        val input = "+3"
        assertPreparseFails(MISPLACED_OPERATOR, calc, input)
    }

    @Test
    fun misplacedOperator2Test() {
        val input = "3+"
        assertPreparseFails(MISPLACED_OPERATOR, calc, input)
    }

    @Test
    fun misplacedRightParenthesisTest() {
        val input = ")+2"
        assertPreparseFails(MISPLACED_PARENTHESIS, calc, input)
    }

    @Test
    fun misplacedLeftParenthesisTest() {
        val input = "3+("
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

    @Test
    fun lonelySeparatorFailsTest() {
        val input = ";"
        assertPreparseFails(SEPARATOR_NOT_IN_FUNCTION, calc, input)
    }

    @Test
    fun separatorNotInFunctionFailsTest() {
        val input = "sin(33); cos(44)"
        assertPreparseFails(SEPARATOR_NOT_IN_FUNCTION, calc, input)
    }

    @Test
    fun separatorAfterLeftParenthesisFailsTest() {
        val input = "sin(;33)"
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }

    @Test
    fun separatorBeforeRightParenthesisFailsTest() {
        val input = "sin(33;)"
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }

    @Test
    fun doubleSeparatorFailsTest() {
        val input = "hyp(3; ;4)"
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }

    @Test
    fun missingSeparatorTwoArgumentFuncFailsTest() {
        val input = "hyp(3 4)"
        assertPreparseFails(MISSING_OPERATOR, calc, input)
    }

    @Test
    fun missingSeparatorTwoArgumentFun2FailsTest() {
        val input = "hyp(3 4)"
        assertPreparseFails(MISSING_OPERATOR, calc, input)
    }

    @Test
    fun separatorAfterOperatorFailsTest() {
        val input = "hyp(+;5)"
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }

    @Test
    fun separatorBeforerOperatorFailsTest() {
        val input = "hyp(3;- 5)"
        assertPreparse(tokens(Op.HYP, Op.LEFTP,  3, Op.SEPARATOR, Op.NEGATE, 5, Op.RIGHTP), calc, input)
    }

    @Test
    fun separatorBeforeMinusTest() {
        val input = "hyp(x; -5)"
        assertPreparse(tokens(Op.HYP, Op.LEFTP, Op.X, Op.SEPARATOR, -5, Op.RIGHTP), calc, input)
    }

    @Test
    fun separatorMissingArgumentTest() {
        val input = "hyp( ; -5)"
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }

    @Test
    fun extraSeparatorTest() {
        val input = "sin( ; -5)"
        assertPreparseFails(MISPLACED_SEPARATOR, calc, input)
    }

    @Test
    fun repeatTest() {
        val input = "repeat"
        assertPreparse(tokens(Op.REPEAT), calc, input)
    }

    @Test
    fun printTest() {
        val input = """
            print("x";x;"y";y)
        """.trimIndent()
        assertPreparse(tokens(Op.PRINT, Op.LEFTP,  "x",
            Op.SEPARATOR, Op.X,
            Op.SEPARATOR, "y", Op.SEPARATOR, Op.Y, Op.RIGHTP), calc, input)
    }

    @Test
    fun untilTest() {
        val input = "until(x<3)"
        assertPreparse(tokens(Op.UNTIL, Op.LEFTP, Op.X, Op.LT, 3, Op.RIGHTP), calc, input)

    }

    @Test
    fun ifTest() {
        val input = "if (x<3)"
        assertPreparse(tokens(Op.IF, Op.LEFTP, Op.X, Op.LT, 3, Op.RIGHTP), calc, input)

    }

    @Test
    fun elseTest() {
        val input = "else"
        assertPreparse(tokens(Op.ELSE), calc, input)
    }

    @Test
    fun elseIfTest() {
        val input = "elseIf ( x > 5)"
        assertPreparse(tokens(Op.ELSEIF, Op.LEFTP, Op.X, Op.GT, 5, Op.RIGHTP), calc, input)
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

