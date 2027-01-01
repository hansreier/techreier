package com.techreier.edrops.data.lab

import com.techreier.edrops.data.EN
import com.techreier.edrops.data.NB
import com.techreier.edrops.util.timestamp

object FuncSolverBisection : IExpression {
    val timestamp = timestamp("17.05.2025 07:00:00")
    const val SEGMENT = "funcsolvebisection"
    const val SUBJECT_NO = "Løse likning med halveringsmetoden"
    const val SUBJECT_EN = "Solve equation with the bisection method"
    const val POS = 2

    val ABOUT_NB = """
        Løser en likning på formen f(x) = 0 ved hjelp av halveringsmetoden (bisection).  

        - Endre uttrykket for **y** inni løkka for å løse en annen likning.
        - Juster startintervallet **xmin** og **xmax** slik at funksjonen skifter fortegn i intervallet.
        - Toleransen styres av betingelsen i **until(...)** (f.eks. **1e-6**).
    """.trimIndent()

    val ABOUT_EN = """
        Solves an equation of the form f(x) = 0 using the bisection method.  

        - Change the expression for **y** inside the loop to solve a different equation.
        - Adjust the initial interval **xmin** and **xmax** so that the function changes sign within it.
        - Tolerance is controlled by the condition in **until(...)** (e.g. **1e-6**).
    """.trimIndent()

    val EXPR = """
        
    f(x) = x^2 - 2;    
        
    decimals(6);
    xmin = 1;
    xmax = 2;
    x = xmin;
    ymin = 0;
    first = true;
    
    print("x"; "y");

    repeat;
        y = f(x);
        print(x; y);

        if (first);
            ymin = y;
            first = false;
        elseif (ymin * y < 0);
            xmax = x;
        else;
            xmin = x;
            ymin = y;
        endif;

        x = (xmin + xmax) / 2;
    until (abs(y) < 0.000001);
""".trimIndent()

    override fun no() = Expression(timestamp, SEGMENT, POS, SUBJECT_NO, ABOUT_NB, EXPR, NB)
    override fun en() = Expression(timestamp, SEGMENT, POS, SUBJECT_EN, ABOUT_EN, EXPR, EN)
}