package com.techreier.edrops.util

import com.techreier.edrops.config.DEFAULT_TIMEZONE
import com.techreier.edrops.config.DOUBLE_FIXED_PRECISION_DEFAULT
import com.techreier.edrops.config.DOUBLE_FLOAT_PRECISION_DEFAULT
import com.techreier.edrops.config.MAX_DECIMALS
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.context.i18n.LocaleContextHolder
import org.springframework.util.StringUtils
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

private val logger = LoggerFactory.getLogger("com.techreier.edrops.util")
const val DATE_PATTERN = "dd.MM.yyyy"
const val TIMESTAMP_PATTERN = "yyMMddHHmmss"

// Return built version as simple timestamp with minutes or date. If time is not there current time is used.
// timestamp used for caching of frontend files, this is the reason for reversed format without separators.
// timestamp returnes is Oslo time.
fun buildVersion(utc: String?, short: Boolean = false): String {
    val instant = try {
        if (!utc.isNullOrBlank()) {
            Instant.parse(utc)
        } else {
            Instant.now()
        }
    } catch (ex: DateTimeParseException) {
        logger.error("${ex.message}, falling back to current time")
        Instant.now()
    }

    val pattern = if (short) DATE_PATTERN else TIMESTAMP_PATTERN
    return DateTimeFormatter.ofPattern(pattern).format(instant.atZone(ZoneId.of(DEFAULT_TIMEZONE)))
}

fun timestamp(datetime: String): Instant {
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
    return LocalDateTime.parse(datetime, formatter).atZone(ZoneId.of(DEFAULT_TIMEZONE)).toInstant()
}

// Return valid language code actually used in this project based on rule
// If language code does not exist return default (english)
fun getValidProjectLanguageCode(languageCode: String): String =
    if (languageCode in listOf("nn", "no", "nb")) "nb" else "en"


// Spring localized message given messageSource, key and arguments
fun msg(messageSource: MessageSource, key: String, args: Array<Any>? = null): String {
    val locale = LocaleContextHolder.getLocale()
    return messageSource.getMessage(key, args, "??$key??", locale) as String
}

// Spring localized message given messageSource, key and language code
fun msg(messageSource: MessageSource, key: String, languageCode: String): String {
    val locale = StringUtils.parseLocaleString(languageCode)
    return messageSource.getMessage(key, null, "??$key??", locale) as String
}

// Formatting functions

// Return a formatted String of date given a pattern
fun ZonedDateTime?.text(datePattern: String): String {
    val locale = LocaleContextHolder.getLocale()
    val formatter = DateTimeFormatter.ofPattern(datePattern, locale)
    return this?.format(formatter) ?: ""
}

fun Double?.fixed(precision: Int = DOUBLE_FIXED_PRECISION_DEFAULT): String {
    val locale = LocaleContextHolder.getLocale()
    return this?.let { String.format(locale, "%.${precision}f", this) } ?: ""
}

fun Double?.float(precision: Int = DOUBLE_FLOAT_PRECISION_DEFAULT): String {
    val locale = LocaleContextHolder.getLocale()
    return this?.let { String.format(locale, "%.${precision}g", this) } ?: ""
}

// TODO ReierAsk. JVM dependencies are still here
fun Double.axisFormat(
    maxDecimals: Int = MAX_DECIMALS,
    decimalSeparator: Char = '.',
    minThreshold: Double = 1e-12
): String {
    if (abs(this) < minThreshold) return "0"

    val pattern = if (abs(this) !in 0.001..<10000.0) "0.##E0" else "0." + "#".repeat(maxDecimals)
    val symbols = DecimalFormatSymbols(Locale.US).apply {
        this.decimalSeparator = decimalSeparator
    }
    return DecimalFormat(pattern, symbols).format(this)
}

fun Double.autoFormat(decimalSeparator: Char = '.'): String {
    if (this == 0.0) return "0"
    if (isNaN() || isInfinite()) return toString()

    val formatted = if (this % 1.0 == 0.0 && abs(this) < 1e7) {
        toLong().toString()
    } else {
        toString()
    }
    return if (decimalSeparator == '.') formatted
    else formatted.replace('.', decimalSeparator)
}

fun Double.formatCompact(
    decimals: Int = 2,
    decimalSeparator: Char = '.',
    trimZeros: Boolean = true,
    minThreshold: Double = 1e-12
): String {
    if (!this.isFinite()) return this.toString()
    val absVal = abs(this)
    if (this == 0.0 || absVal < minThreshold) {
        return if (trimZeros || decimals <= 0) "0" else "0$decimalSeparator${"0".repeat(decimals)}"
    }

    val useScientific = absVal !in 1e-3..<1e7
    var exp = if (useScientific) floor(log10(absVal)).toInt() else 0
    val mantissa = this / 10.0.pow(exp)

    val factor = 10.0.pow(decimals)
    var rounded = round(mantissa * factor) / factor

    if (useScientific && abs(rounded) >= 10.0) {
        rounded /= 10.0
        exp += 1
    }

    val raw = rounded.toString()
    val numStr = if (trimZeros) {
        val trimmed = if (raw.endsWith(".0")) raw.dropLast(2) else raw
        if (decimalSeparator == '.') trimmed else trimmed.replace('.', decimalSeparator)
    } else {
        val dotIdx = raw.indexOf('.')
        if (decimals <= 0) {
            if (dotIdx == -1) raw else raw.substring(0, dotIdx)
        } else if (dotIdx == -1) {
            raw + decimalSeparator + "0".repeat(decimals)
        } else {
            val intPart = raw.substring(0, dotIdx)
            val decPart = raw.substring(dotIdx + 1).padEnd(decimals, '0').take(decimals)
            "$intPart$decimalSeparator$decPart"
        }
    }

    return if (useScientific) "${numStr}E$exp" else numStr
}
fun String.strip(): String {
    val result = this.replaceFirst('\n'.toString(), "")
    return result
}