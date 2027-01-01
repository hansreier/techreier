package com.techreier.edrops.data.lab

import com.techreier.edrops.data.EN
import com.techreier.edrops.data.NB
import com.techreier.edrops.util.timestamp

object Benchmark : IExpression {
    val timestamp = timestamp("29.12.2026 12:00:00")
    const val SEGMENT = "benchmark"
    const val SUBJECT_NO = "Benchmark"
    const val SUBJECT_EN = "Benchmark"
    const val POS = 6

    val ABOUT_NB = """
        Måler hvor lang tid en løkke med matematiske beregninger tar ved hjelp av`time`.

        - Juster **n** for å endre antall iterasjoner.
        - Bytt ut uttrykket inni løkka hvis du vil teste andre funksjoner.
    """.trimIndent()

    val ABOUT_EN = """
        Measures how long a loop with mathematical calculations takes using `time`.

        - Adjust **n** to change the number of iterations.
        - Swap the expression inside the loop to test other functions.
    """.trimIndent()

    val EXPR = """
        decimals(4);

        n = 100000;
        i = 1;
        sum = 0;

        t0 = time;

        repeat;
            sum = sum + sin(i) * cos(i);
            i = i + 1;
        until(i > n);

        t = time - t0;

        print("sum"; "time");
        print(sum; t);
""".trimIndent()

    override fun no() = Expression(timestamp, SEGMENT, POS, SUBJECT_NO, ABOUT_NB, EXPR, NB)
    override fun en() = Expression(timestamp, SEGMENT, POS, SUBJECT_EN, ABOUT_EN, EXPR, EN)
}