package com.techreier.edrops.data.lab

import com.techreier.edrops.data.EN
import com.techreier.edrops.data.NB
import com.techreier.edrops.util.timestamp

object CarStopDistance : IExpression {
    val timestamp = timestamp("17.05.2025 07:00:00")
    const val SEGMENT = "carstopdistance"
    const val SUBJECT_NO = "Bil bremselengde"
    const val SUBJECT_EN = "Car stopping distance"
    const val POS = 4

    val ABOUT_NB = """
        Beregner reaksjonslengde, bremselengde og total stopplengde for en bil (i meter).   

        - Juster **speed**, **reaction_time** og **friction**.
        - Typisk friksjon: **0.8** (tørr asfalt), **0.5** (våt asfalt), **0.25** (snø) og **0.15** (is).
    """.trimIndent()

    val ABOUT_EN = """
        Calculates reaction distance, braking distance, and total stopping distance for a car (in meters).  

         - Adjust **speed**, **reaction_time**, and **friction**.
         - Typical friction: **0.8** (dry asphalt), **0.5** (wet asphalt), **0.25** (snow), and **0.15** (ice).
    """.trimIndent()

    val EXPR = """
        decimals(1);
       
        speed {km/h} = 30;
        t {s} = 1.0; // time
        f = 0.25;    // friction
        g = 9.81;    // gravitational force
        print("speed"; "stop [m]"; "brake [m]");
        
        repeat;
            v {m/s} = speed / 3.6;
            s_r {m} = v * t;
            s_b {m} = (v^2) / (2 * f * g);
            s {m} = s_r + s_b;
            print(speed; s; s_b);
            speed = speed + 10;
        until(speed > 120);
        
        // s_b = brake distance 
        // s_r = reaction distance
        // s   = total stopping distance
        // v   = speed meter / second
""".trimIndent()

    override fun no() = Expression(timestamp, SEGMENT, POS, SUBJECT_NO, ABOUT_NB, EXPR, NB)
    override fun en() = Expression(timestamp, SEGMENT, POS, SUBJECT_EN, ABOUT_EN, EXPR, EN)
}