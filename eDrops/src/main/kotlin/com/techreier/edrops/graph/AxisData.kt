package com.techreier.edrops.graph

import com.techreier.edrops.util.Trace
import com.techreier.edrops.config.MAX_HEIGHT_RATIO_FOR_X_SUBTICS
import com.techreier.edrops.config.MIN_HEIGHT_RATIO_FOR_Y_SUBTICS
import com.techreier.edrops.config.TOLERANCE
import com.techreier.edrops.util.Scope
import kotlin.math.*

fun axisData(min: Double, max: Double, noSegments: Int, heightRatio: Double,  xAxis: Boolean, decimalSeparator: Char): AxisData {

    if (max <= min) throw IllegalArgumentException("Max must be greater than min in axis calculation")

    val delta = (max - min) / noSegments
    val log10 = floor(log10(delta) + TOLERANCE).toLong()
    val scale = 10.0.pow(log10.toDouble())
    val seed = delta / scale
    Trace.debug(Scope.GRAPH) { "delta=$delta scale=$scale seed=$seed" }
    val niceRange = niceNumber(seed)
    Trace.debug(Scope.GRAPH) { "niceRange=$niceRange" }
    val tickStep = niceRange.result * scale
    var subSectionsPerSection = niceRange.subTics
    val subTickStep = tickStep / subSectionsPerSection
    val subTickMin = correctToStep(min, subTickStep, true)
    val subTickMax = correctToStep(max, subTickStep, false)
    val subSectionCount = ((subTickMax - subTickMin) / subTickStep + TOLERANCE).toInt()
    val tickMin = correctToStep(subTickMin, tickStep, false)
    val tickMax = correctToStep(subTickMax, tickStep, true)

    if (xAxis) {
        if (heightRatio > MAX_HEIGHT_RATIO_FOR_X_SUBTICS) subSectionsPerSection = 0
    } else {
        if (heightRatio < MIN_HEIGHT_RATIO_FOR_Y_SUBTICS) subSectionsPerSection = 0
    }

    val sectionCount = ((tickMax - tickMin) / tickStep + TOLERANCE).toInt()
    return AxisData(
        sectionCount, tickStep, tickMin, tickMax,
        subSectionsPerSection, subSectionCount, subTickStep, subTickMin, subTickMax, decimalSeparator
    )
}

fun correctToStep(value: Double, step: Double, down: Boolean): Double {
    return if (down) {
        val corr = value + step * TOLERANCE
        corr - corr.mod(step)
    } else {
        val corr = value - step * TOLERANCE
        corr - corr.mod(step) + step
    }
}

data class AxisData(
    val sectionCount: Int,
    val tickStep: Double,
    val tickMin: Double,
    val tickMax: Double,
    val subSectionsPerSection: Int,
    val subSectionCount: Int,
    val subTickStep: Double,
    val subTickMin: Double,
    val subTickMax: Double,
    val decimalSeparator: Char
)
