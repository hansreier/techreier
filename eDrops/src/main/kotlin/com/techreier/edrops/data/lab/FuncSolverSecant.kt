package com.techreier.edrops.data.lab

import com.techreier.edrops.data.EN
import com.techreier.edrops.data.NB
import com.techreier.edrops.util.timestamp

object FuncSolverSecant : IExpression {
    val timestamp = timestamp("17.05.2025 07:00:00")
    const val SEGMENT = "funcsolvesecant"
    const val SUBJECT_NO = "Løse likning med sekantmetoden"
    const val SUBJECT_EN = "Solve equation with the secant method"
    const val POS = 1

    val ABOUT_NB = """
        Løser en likning på formen f(x) = 0 ved hjelp av sekantmetoden.

- Endre uttrykket for **y** inni løkka for å løse en annen likning.
- Juster de to startverdiene **xmin** og **xmax** nær der du forventer å finne roten.
- Toleransen styres av betingelsen i **until(...)** (f.eks. **1e-6**).
    """.trimIndent()

    val ABOUT_EN = """
        Solves an equation of the form f(x) = 0 using the secant method.

- Change the expression for **y** inside the loop to solve a different equation.
- Adjust the two starting values **xmin** and **xmax** close to where you expect the root to be.
- Tolerance is controlled by the condition in **until(...)** (e.g. **1e-6**).
    """.trimIndent()

    val EXPR = """
    decimals(6);
    xmin = 1;
    xmax = 2;
    x = xmin;
    x0 = 0;
    y0 = 0;
    first = true;
    print("x"; "y");

    repeat;
        y = x^2 - 2;      // y = f(x) = 0
        print(x; y);

        if (first);
            x0 = x;
            y0 = y;
            x = xmax;
            first = false;
        else;
            denom = y - y0;
            if (abs(denom) < 1e-15);
                break;
            endif;

            next = x - y * (x - x0) / denom;
            x0 = x;
            y0 = y;
            x = next;
        endif;
    until (abs(y) < 0.000001);
""".trimIndent()

    override fun no() = Expression(timestamp, SEGMENT, POS, SUBJECT_NO, ABOUT_NB, EXPR, NB)
    override fun en() = Expression(timestamp, SEGMENT, POS, SUBJECT_EN, ABOUT_EN, EXPR, EN)
}