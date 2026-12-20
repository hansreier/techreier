package com.techreier.edrops.calc

import com.techreier.edrops.exceptions.ParseException
import com.techreier.edrops.util.Trace.level
import com.techreier.edrops.util.Trace.trace
import com.techreier.edrops.util.TraceLevel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ParseTest {

    val calc = CalcDouble()

    @BeforeEach
    fun setUp() {
        level = TraceLevel.INFO
        trace("")
    }

    @Test
    fun noJumpTest() {

        val input = """
            x = 5;
            y = 3 * x;
            z = x + y;
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        assertThat(expr.boolJump).containsExactly(-1, -1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1)
    }

    @Test
    fun repeatUntilTest() {

        val input = """
            x = 0;           // 0
            repeat;          // 1
                x = x + 1;   // 2
            until (x > 5);   // 3
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()
        assertThat(expr.boolJump).containsExactly(-1, -1, -1, 1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1)
    }

    @Test
    fun repeatUntilInsideRepeatUntilTest() {

        val input = """
            x = 0;               // 0
            repeat;              // 1
                x = x + 1;       // 2
                y = 0;           // 3
                repeat;          // 4;
                    y = y + 1;   // 5;
                until (y > 2);   // 6;
            until (x > 5);       // 7;
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, -1, -1, -1, -1, -1, 4, 1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, -1, -1, -1, -1)
    }

    @Test
    fun ifElseIfElseTest() {

        val input = """
            x = 2;               // 0
            if (x == 1);         // 1
                y = 10;          // 2
            elseif (x == 2);     // 3
                y = 20;          // 4
            else;                // 5
                y = 30;          // 6
            endif;               // 7
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, 3, -1, 6, -1, -1, -1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, 8, -1, 8, -1, -1)
    }

    @Test
    fun ifInsideIfTest() {

        val input = """
            x = 1;               // 0
            if (x > 0);          // 1
                if (x > 5);      // 2
                    y = 1;       // 3
                else;            // 4
                    y = 2;       // 5
                endif;           // 6
            else;                // 7
                y = 3;           // 8
            endif;               // 9
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, 8, 5, -1, -1, -1, -1, -1, -1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, 7, -1, -1, 10, -1, -1)
    }

    @Test
    fun ifInsideElseIfTest() {

        val input = """
            x = 2;               // 0
            if (x == 1);         // 1
                y = 1;           // 2
            elseif (x == 2);     // 3
                if (x > 0);      // 4
                    y = 2;       // 5
                else;            // 6
                    y = 3;       // 7
                endif;           // 8
            else;                // 9
                y = 4;           // 10
            endif;               // 11
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, 3, -1, 10, 7, -1, -1, -1, -1, -1, -1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, 12, -1, -1, 9, -1, -1, 12, -1, -1)
    }

    @Test
    fun ifInsideRepeatTest() {

        val input = """
            x = 0;               // 0
            repeat;              // 1
                if (x > 1);      // 2
                    x = x + 2;   // 3
                else;            // 4
                    x = x + 1;   // 5
                endif;           // 6
            until (x > 5);       // 7
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, -1, 5, -1, -1, -1, -1, 1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, 7, -1, -1, -1)
    }

    @Test
    fun repeatInsideIfTest() {

        val input = """
            x = 0;               // 0
            if(x == 0);         // 1
                repeat;          // 2
                    x = x + 1;   // 3
                until(x > 2);   // 4
            else;                // 5
                x = -1;          // 6
            endif;               // 7
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, 6, -1, -1, 2, -1, -1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, -1, 8, -1, -1)
    }

    @Test
    fun breakInsideRepeatTest() {

        val input = """
            x = 0;               // 0
            repeat;              // 1
                x = x + 1;       // 2
                if (x == 3);     // 3
                    break;       // 4
                endif;           // 5
            until (x > 5);       // 6
            y = 1;               // 7
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, -1, -1, 6, -1, -1, 1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, 7, -1, -1, -1)
    }

    @Test
    fun multipleElseIfTest() {

        val input = """
            x = 3;               // 0
            if (x == 1);         // 1
                y = 1;           // 2
            elseif (x == 2);     // 3
                y = 2;           // 4
            elseif (x == 3);     // 5
                y = 3;           // 6
            else;                // 7
                y = 4;           // 8
            endif;               // 9
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, 3, -1, 5, -1, 8, -1, -1, -1, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, 10, -1, 10, -1, 10, -1, -1)
    }

    @Test
    fun emptyIfTest() {

        val input = """
            x = 1;               // 0
            if (x > 0);          // 1
            endif;               // 2
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, 3, -1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1)
    }

    @Test
    fun crossedNestingTest() {  //TODO ReierAsk gikk rett gjennom
        val input = "repeat; if (x > 0); until (x > 5); endif"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(MISSING_ENDIF, e.parseError.key)
    }

    @Test
    fun crossedNestingReverseTest() {
        val input = "if (x > 0); repeat; x = x + 1; endif; until (x > 5)"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(MISSING_UNTIL, e.parseError.key)
    }

    @Test
    fun repeatInsideIfInsideRepeatTest() {
        val input = """
            x = 0;                 // 0
            repeat;                // 1
                if (x == 0);       // 2
                    repeat;        // 3
                        x = 1;     // 4
                    until (x > 0); // 5
                endif;             // 6
            until (x > 5);         // 7
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, -1, 7, -1, -1, 3, -1, 1)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, -1, -1, -1, -1)
    }

    @Test
    fun crossedNestingAfterValidIfTest() {
        val input = """
            x = 0;
            if (x == 0);
                x = 1;
            endif;
            repeat;
                if (x > 0);
            until (x > 5);
            endif;
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(MISSING_ENDIF, e.parseError.key)
    }

    @Test
    fun missingRepeatTest() {

        val input = "break"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(NO_REPEAT, e.parseError.key)
    }

    @Test
    fun missingUntilTest() {
        val input = "repeat; x = x + 1;"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(MISSING_UNTIL, e.parseError.key)
    }

    @Test
    fun missingRepeatForUntilTest() {
        val input = "until(x > 5)"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(NO_REPEAT, e.parseError.key)
    }

    @Test
    fun missingEndifTest() {
        val input = "if (x > 0); x = 1;"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(MISSING_ENDIF, e.parseError.key)
    }

    @Test
    fun missingIfForElseTest() {
        val input = "else; x = 1; endif"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(NO_IF, e.parseError.key)
    }

    @Test
    fun missingIfForElseifTest() {
        val input = "elseif (x > 0); x = 1; endif"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(ELSEIF_WITHOUT_IF, e.parseError.key)
    }

    @Test
    fun missingIfForEndifTest() {
        val input = "endif"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(NO_IF, e.parseError.key)
    }

    @Test
    fun missingConditionInIfTest() {
        val input = "if (); x = 1; endif"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
        assertEquals(EMPTY_PARENTHESIS, e.parseError.key)
    }

    @Test
    fun missingConditionInUntilTest() {
        val input = "repeat; x = 1; until()"

        val expr = MultiExpr(calc, input)
        val e = assertThrows<ParseException> { expr.parse() }
         assertEquals(EMPTY_PARENTHESIS, e.parseError.key)
    }

    @Test
    fun combinedCalculationTest() {

        val input = """
            n = 1;                         // 0
            total = 0;                     // 1
            repeat;                        // 2
                if (n > 6);                // 3
                    break;                 // 4
                elseif (n == 2);           // 5
                    total = total + n * n; // 6
                elseif (n == 4);           // 7
                    total = total + n * n; // 8
                else;                      // 9
                    total = total + 1;     // 10
                endif;                     // 11
                n = n + 1;                 // 12
            until (n > 10);                // 13
        """.trimIndent()

        val expr = MultiExpr(calc, input)
        expr.parse()

        assertThat(expr.boolJump).containsExactly(-1, -1, -1, 5, -1, 7, -1, 10, -1, -1, -1, -1, -1, 2)
        assertThat(expr.skipJump).containsExactly(-1, -1, -1, -1, 14, 12, -1, 12, -1, 12, -1, -1, -1, -1)
    }


}