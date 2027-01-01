package com.techreier.edrops.data.lab

import com.techreier.edrops.data.EN
import com.techreier.edrops.data.NB
import com.techreier.edrops.util.timestamp

object PrimeNumbers : IExpression {
    val timestamp = timestamp("29.12.2026 12:00:00")
    const val SEGMENT = "primenumbers"
    const val SUBJECT_NO = "Primtall"
    const val SUBJECT_EN = "Prime numbers"
    const val POS = 7

    val ABOUT_NB = """
       Beregne primetall opp til en grense.
    """.trimIndent()

    val ABOUT_EN = """
        Calculate prime numbers up to a limit.
    """.trimIndent()

    val EXPR = """
decimals(0);
logSeparator(" ");

limit = 100; // Enter limit here

t0 = time;
n = 2;

repeat;
    isPrime = 1;
    d = 2;
    repeat;
        if ((d * d) > n);
            break;
        endif;
        if ((n % d) == 0);
            isPrime = 0;
            break;
        endif;
        d = d + 1;
    until (0);
  
    log(n);
    n = n + 1;
until (n > limit);

t {s} = time - t0;

logline("");
decimals(5);
logline("time used:"; t);

"""

    override fun no() = Expression(timestamp, SEGMENT, POS, SUBJECT_NO, ABOUT_NB, EXPR, NB)
    override fun en() = Expression(timestamp, SEGMENT, POS, SUBJECT_EN, ABOUT_EN, EXPR, EN)
}