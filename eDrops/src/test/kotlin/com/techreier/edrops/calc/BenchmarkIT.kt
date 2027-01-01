package com.techreier.edrops.calc

import org.junit.jupiter.api.Test
import kotlin.math.cos
import kotlin.math.sin

// Test of benchmark compared to the Ask language.
// This is 64 times faster
class TrigBenchmarkIT {

    @Test
    fun benchmarkSinCos() {
        val n = 100_000

        // Liten oppvarming så JIT får kompilert løkka
        repeat(10) { runTrigLoop(n) }

        val t0 = System.nanoTime()
        val sum = runTrigLoop(n)
        val t = (System.nanoTime() - t0) / 1_000_000_000.0

        println("sum\ttime")
        println("%.4f\t%.4f".format(sum, t))
    }

    private fun runTrigLoop(n: Int): Double {
        var sum = 0.0
        var i = 1
        while (i <= n) {
            val d = i.toDouble()
            sum += sin(d) * cos(d)
            i++
        }
        return sum
    }
}