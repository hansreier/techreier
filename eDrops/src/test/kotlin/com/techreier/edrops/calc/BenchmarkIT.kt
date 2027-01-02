package com.techreier.edrops.calc

import org.junit.jupiter.api.Test
import kotlin.math.cos
import kotlin.math.sin

// Test of benchmark compared to the Ask language.
// This is 64 times faster
class TrigBenchmarkIT {

    // Runs the eDrops calculator with the Benchmark expression, averaged over 10 runs
    @Test
    fun benchmarkEdrops() {
        val expr = """
            decimals(5);

            n = $MAX_CALC_ITERATIONS;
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

        // Liten oppvarming så JIT får kompilert løkka
        repeat(10) { runEdrops(expr) }

        val results = List(10) { runEdrops(expr) }
        printResult(results.first().first, results.map { it.second }.average())
    }

    private fun runEdrops(expr: String): Pair<Double, Double> {
        val calc = CalcDouble()
        val multi = MultiExpr(calc, expr)
        multi.parse()
        multi.calculate()
        val sum = calc.printRows[1].values[0].toDouble()
        val time = calc.printRows[1].values[1].toDouble()
        return sum to time
    }

    @Test
    fun benchmarkSinCos() {

        // Liten oppvarming så JIT får kompilert løkka
        repeat(10) { runTrigLoop() }

        val results = List(10) {
            val t0 = System.nanoTime()
            val sum = runTrigLoop()
            sum to (System.nanoTime() - t0) / 1_000_000_000.0
        }
        printResult(results.first().first, results.map { it.second }.average())
    }

    private fun printResult(sum: Double, time: Double) {
        println("sum\ttime")
        println("%.5f\t%.5f".format(sum, time))
    }

    private fun runTrigLoop(): Double {
        var sum = 0.0
        var i = 1
        while (i <= MAX_CALC_ITERATIONS) {
            val d = i.toDouble()
            sum += sin(d) * cos(d)
            i++
        }
        return sum
    }
}