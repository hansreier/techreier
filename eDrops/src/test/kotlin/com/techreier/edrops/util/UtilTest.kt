package com.techreier.edrops.util

import com.techreier.edrops.calc.ParseError
import com.techreier.edrops.calc.utils.errorIndicator
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.slf4j.LoggerFactory

class UtilTest {

    private val logger = LoggerFactory.getLogger("com.techreier.edrops.util")

    @Test
    fun buildVersionFromIso8601WinterTest() {
        val timeStamp = buildVersion("2025-03-22T18:36:08Z", false)
        assertEquals("250322193608", timeStamp)
    }

    @Test
    fun buildVersionFromIso8601SummerTest() {
        val timeStamp = buildVersion("2025-04-22T18:36:08Z", false)
        assertEquals("250422203608", timeStamp)
    }

    @Test
    fun buildShortVersionFromIso8601Test() {
        val timeStamp = buildVersion("2025-03-22T18:36:08Z", true)
        assertEquals("22.03.2025", timeStamp)
    }

    @Test
    fun invalidTimeStamp() {
        val timeStamp = buildVersion("2025-03-22T18:36:08", false)
        assertEquals(12, timeStamp.length)
        assertThat(timeStamp.toLongOrNull()).isNotNull()
    }

    @Test
    fun emptyTimeStamp() {
        val timeStamp = buildVersion("", true)
        assertThat(timeStamp).isNotNull()
        assertThat(timeStamp).isNotEmpty()
    }

    @Test
    fun nullTimeStamp() {
        val timeStamp = buildVersion(null, false)
        assertThat(timeStamp).isNotNull()
        assertThat(timeStamp).isNotEmpty()
        logger.info("Current timestamp {}: {}", TIMESTAMP_PATTERN, timeStamp)
    }

    @Test
    fun errorIndicatorTest() {
        Trace.level = TraceLevel.DEBUG
        val position = 2
        val parseError = ParseError("key",position,"^")
        val errorIndicator = errorIndicator("x^^2", parseError)
        Trace.debug("Error position=$position errorIndicator=$errorIndicator")
        assertNotNull(errorIndicator)
        assertEquals("???",errorIndicator.substring(position, position + 3))
    }

    @Test
    fun errorIndicatorUnclosedQuoteTest() {
        Trace.level = TraceLevel.DEBUG
        val expr = "navn == \"Ola"
        val position = expr.length
        val parseError = ParseError("key", position, "")
        val errorIndicator = errorIndicator(expr, parseError)
        Trace.debug("Error position=$position errorIndicator=$errorIndicator")
        assertNotNull(errorIndicator)
        assertEquals("navn == \"Ola???\"", errorIndicator)
    }

    @Test
    fun errorIndicatorClosedQuoteTest() {
        Trace.level = TraceLevel.DEBUG
        val expr = "navn == \"Ola\" +"
        val position = expr.length
        val parseError = ParseError("key", position, "")
        val errorIndicator = errorIndicator(expr, parseError)
        Trace.debug("Error position=$position errorIndicator=$errorIndicator")
        assertNotNull(errorIndicator)
        assertEquals("navn == \"Ola\" +???", errorIndicator)
    }

    @Test
    fun traceTest() {
        Trace.level = TraceLevel.DEBUG

        val position = 55;
        val errorIndicator="error at position 33"

        Trace.info("Error position=$position errorIndicator=$errorIndicator")
        Trace.info {"Error position=$position errorIndicator=$errorIndicator" }
        Trace.info(Scope.PARSE) { "Error position=$position errorIndicator=$errorIndicator" }

    }
}