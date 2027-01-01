package com.techreier.edrops.data.lab

import com.techreier.edrops.data.EN
import com.techreier.edrops.data.NB
import com.techreier.edrops.util.timestamp

object Collatz : IExpression {
    val timestamp = timestamp("01.01.2027 12:00:00")
    const val SEGMENT = "collatznew"
    const val SUBJECT_NO = "Collatz formodning"
    const val SUBJECT_EN = "Collatz conjecture"
    const val POS = 5

    val ABOUT_NB = """
        1. Velg et vilkårlig positivt helttall. 
        2. Hvis tallet er et partall, del tallet med 2. 
        3. Hvis tallet er et oddetall, gang tallet med 3 og pluss på 1. 
        4. Repeter prosessen til tallet ender på 1.
        5. Hvis du ikke får 1 som resultat skal du få en premie.  

        Dette er et uløst matematisk problem, 
        fordi ingen hittil har bevist at dette stemmer. 
        Jeg har ingen ambisjon om å bevise det, men du kan hvis du vil.
    """.trimIndent()

    val ABOUT_EN = """
        1. Select a random positive integer.
        2. If the number is an even number, divide the number by 2.
        3. If the number is an odd number, multiply the number by 3 and add 1.
        4. Repeat the process until the number ends on 1.
        5. If the end result is not one, you will receive a prize.  

        This is an unsolved mathematical problem, 
        because no one has ever proven this is true.
        I have no ambitions to solve it, but you can if you like.
    """.trimIndent()

    val EXPR = """
        decimals(2);
        logSeparator(" → ");
        MAX_VALUE = (2^53 - 1) / 3;
        
        seed = 453567; // Enter start value
      
        value = seed;
  
        repeat;
            log(value);
            if ((value % 2) == 0);
              value = value / 2;
            else;
               if (value > MAX_VALUE);
                  log("Max value exceeded");
                  break;
               endif;   
              value = value * 3 + 1;
            endif;
        until ( value == 1);  

        logline(value);  
         
""".trimIndent()

    override fun no() = Expression(timestamp, SEGMENT, POS, SUBJECT_NO, ABOUT_NB, EXPR, NB)
    override fun en() = Expression(timestamp, SEGMENT, POS, SUBJECT_EN, ABOUT_EN, EXPR, EN)
}