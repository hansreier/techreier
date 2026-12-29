package com.techreier.edrops.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import kotlin.Double.Companion.NaN

class DoubleTest {

    @Test
    fun double10Test() {
        val double = 10.0
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("10", text)
    }

    @Test
    fun doubleNegativeZeroTest() {
        val double = -0.00
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("0", text)
    }


    @Test
    fun doubleFormatPositiveTest() {
        val double = 32.1300
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("32.13", text)
    }

    @Test
    fun doubleFormatRoundositiveTest() {
        val double = 32.13504999
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("32.135", text)
    }

    @Test
    fun doubleFormatNegativeTest() {
        val double = -32.1300
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("-32.13", text)
    }

    @Test
    fun doubleFormatZeroTest() {
        val double = 0.0
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("0", text)
    }

    @Test
    fun doubleFormatPositiveETest() {
        val double = 13.3E22
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("1.33E23", text)
    }

    @Test
    fun doubleFormatNegativeETest() {
        val double = -13.3E22
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("-1.33E23", text)
    }

    @Test
    fun doubleFormatE99Test() {
        val double = 9.99999E23
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("1E24", text)
    }

    @Test
    fun doubleFormatSmallPositiveETest() {
        val double = 0.00001234
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("1.234E-5", text)
    }

    @Test
    fun doubleFormatSmallNegativeETest() {
        val double = -0.00001234
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("-1.234E-5", text)
    }

    @Test
    fun doubleFormatThresholdUpperBelowTest() {
        val double = 9999999.0
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("9999999", text)
    }

    @Test
    fun doubleFormatThresholdUpperAtTest() {
        val double = 10000000.0
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("1E7", text)
    }

    @Test
    fun doubleFormatThresholdLowerAtTest() {
        val double = 0.0001
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("1E-4", text)
    }

    @Test
    fun doubleFormatThresholdLowerBelowTest() {
        val double = 0.00009
        val text = double.formatCompact(4)
        Trace.debug(text)
        assertEquals("9E-5", text)
    }

    @Test
    fun doubleFormatCommaSeparatorTest() {
        val double = 32.13
        val text = double.formatCompact(decimals = 4, decimalSeparator = ',')
        Trace.debug(text)
        assertEquals("32,13", text)
    }

    @Test
    fun doubleFormatCommaSeparatorETest() {
        val double = 1.33E23
        val text = double.formatCompact(decimals = 4, decimalSeparator = ',')
        Trace.debug(text)
        assertEquals("1,33E23", text)
    }

    @Test
    fun doubleFormatZeroDecimalsRoundTest() {
        val double = 32.6
        val text = double.formatCompact(decimals = 0)
        Trace.debug(text)
        assertEquals("33", text)
    }

    @Test
    fun doubleFormatZeroValueZeroDecimalsNoTrimTest() {
        val double = 0.0
        val text = double.formatCompact(decimals = 0, trimZeros = false)
        Trace.debug(text)
        assertEquals("0", text)
    }

    @Test
    fun doubleFormatRegularNoTrimTest() {
        val double = 32.13
        val text = double.formatCompact(decimals = 4, trimZeros = false)
        Trace.debug(text)
        assertEquals("32.1300", text)
    }

    @Test
    fun doubleFormatWholeNumberNoTrimTest() {
        val double = 10.0
        val text = double.formatCompact(decimals = 4, trimZeros = false)
        Trace.debug(text)
        assertEquals("10.0000", text)
    }

    @Test
    fun doubleFormatSmallNegativeRoundToZeroTest() {
        val double = -0.00001
        val text = double.formatCompact(decimals = 2)
        Trace.debug(text)
        assertEquals("-1E-5", text)
    }

    @Test
    fun doubleFormatE99WithZerosTest() {
        val double = 9.99999E23
        val text = double.formatCompact(decimals =  4, trimZeros = false)
        Trace.debug(text)
        assertEquals("1.0000E24", text)
    }

    @Test
    fun doubleFormatNanTest() {
        val double = NaN
        val text = double.formatCompact(decimals =  4, trimZeros = false)
        Trace.debug(text)
        assertEquals("NaN", text)
    }

    @Test
    fun doubleFormatInfinityTest() {
        val double = Double.POSITIVE_INFINITY
        val text = double.formatCompact(decimals =  4, trimZeros = false)
        Trace.debug(text)
        assertEquals("Infinity", text)
    }

    @Test
    fun doubleFormatNegativeInfinityTest() {
        val double = Double.NEGATIVE_INFINITY
        val text = double.formatCompact(decimals =  4, trimZeros = false)
        Trace.debug(text)
        assertEquals("-Infinity", text)
    }

    @Test
    fun doubleFormatMinThresholdTest() {
        val double = 1.1102230246251565E-16
        val text = double.formatCompact(decimals = 4, minThreshold = 1e-12)
        Trace.debug(text)
        assertEquals("0", text)
    }

    @Test
    fun doubleFormatBelowMinThresholdDisabledTest() {
        val double = 1.1102230246251565E-16
        val text = double.formatCompact(decimals = 4, minThreshold = 0.0)
        Trace.debug(text)
        assertEquals("1.1102E-16", text)
    }

    @Test
    fun doubleFormatFloatingPointNoiseDefaultDecimalsTest() {
        val text = 2.00000000001.formatCompact()
        Trace.debug(text)
        assertEquals("2", text)
        val textWithOne = 2.10000000001.formatCompact()
        Trace.debug(textWithOne)
        assertEquals("2.1", textWithOne)
    }

    @Test
    fun doubleFormatScientificUpperLowerTest() {
        val double = 500000.0
        val text = double.formatCompact(scientificUpper = 1e5)
        Trace.debug(text)
        assertEquals("5E5", text)
        val negativeText = (-500000.0).formatCompact(scientificUpper = 1e5)
        Trace.debug(negativeText)
        assertEquals("-5E5", negativeText)
    }


}