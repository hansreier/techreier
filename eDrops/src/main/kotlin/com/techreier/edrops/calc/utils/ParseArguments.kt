package com.techreier.edrops.calc.utils

import com.techreier.edrops.calc.*
import com.techreier.edrops.exceptions.ParseException
import com.techreier.edrops.util.Trace.debug
import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace

fun parseArguments(rangeIn: Range, tokens: List<Token>): ArgumentInfo {
    var balance = 0
    var push = true
    val arguments = ArrayList<Token>()
    var i = rangeIn.min + 1
    var min = rangeIn.min + 1
    var max = rangeIn.max
    var parenthesis = false
    var up = false
    var updown = false
    if (rangeIn.max >= tokens.size) throw(IllegalStateException("Range exceed max size ${tokens.size} of token array"))
    if (rangeIn.min >= rangeIn.max) {
        val error = ParseError(MISSING_ARGUMENTS, tokens[rangeIn.min].position, "error")
        throw ParseException("Error parsing arguments", error)
    }
    val function = (tokens[rangeIn.min] as OperatorToken)
    val noOperatorArgs = function.operator.noArgs
    val noExpectedArgs = function.noArgs
    if (noOperatorArgs != noExpectedArgs) { //Should really not be posssible, but
        val error = ParseError(WRONG_ARGUMENT_COUNT, tokens[rangeIn.min].position, function.operator.abbrev)
        throw ParseException("Error parsing arguments", error)
    }
    val operatorText = (tokens[rangeIn.min] as OperatorToken).operator.abbrev
    var noSeparators = 0
    debug(Scope.PARSE) { "parse arguments for $operatorText range=${rangeIn} expr=${tokens.toExpr(rangeIn)}" }
    do {
        when {
            tokens[i].isValue() -> arguments.add(tokens[i])
            tokens[i].isLeftP() -> {
                balance++
                parenthesis = true
                if (up) updown = true
                if (balance == 1) min = i + 1
            }

            tokens[i].isRightP() -> {
                balance--
                parenthesis = true
                up = true
                if (balance == 0) max = i - 1
            }

            tokens[i].isSeparator() -> {
                if (balance == 1) {
                    Trace.trace { "Separator" }; noSeparators++
                }
            }

            tokens[i].isFunction() -> {
                push = false
            }

            tokens[i].isOperator() -> {
                push = false
            }
        }
        i++
    } while ((i <= rangeIn.max) && ((balance > 0) || (!parenthesis && (arguments.size < noExpectedArgs))))

val range = if (parenthesis) Range(min, max) else Range(min, min) //Required for Negate function

    debug(Scope.PARSE) { "arguments found for $operatorText range=${range} count=${arguments.size}" }

    if ((function.noArgs >=0) && (noSeparators + 1) != function.noArgs ) {
        val error = ParseError(WRONG_ARGUMENT_COUNT, tokens[range.min].position, operatorText)
        throw ParseException("Error parsing arguments", error)
    }

    if (balance != 0) {
        val error = ParseError(MISPLACED_PARENTHESIS, tokens[range.min].position, operatorText)
        throw ParseException("Error parsing arguments", error)
    }

    if (push) {
        if (noExpectedArgs <0) { //Function with variable arguments allowed.
            function.noArgs = arguments.size
        } else {
            if (arguments.size != noExpectedArgs) {
                val error = ParseError(WRONG_ARGUMENT_COUNT, tokens[range.min].position, operatorText)
                throw ParseException("Error parsing arguments", error)
            }
        }
        if (updown) {
            val error = ParseError(PARENTHESIS_MESS, tokens[range.min].position, operatorText)
            throw ParseException("Error parsing arguments", error)
        }

    }

    return ArgumentInfo(range, i, arguments, push)
}