package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.basicOperators
import com.techreier.edrops.calc.Op.Companion.symbols
import com.techreier.edrops.calc.Op.Companion.unaryOperators
import com.techreier.edrops.calc.utils.parseDouble
import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace

//One time parse through expression, expr must be sanitized and trimmed
fun <T : Any> preparse(calc: Calc<T>, expr: String): ParseResult {
    var i1: Int
    var i2: Int
    var oper: Oper? = null
    var pLevel = 0
    var leftpPos = 0
    var lastOpType = OpType.EMPTY
    val tokens = arrayListOf<Token>()
    var parseError: ParseError?
    val pos = ParsePosition(0)
    Trace.debug(Scope.PARSE) { "Preparsing: $expr" }
    Trace.trace(Scope.PARSE) { "Custom variables: ${calc.customVariables}" }
    Trace.trace(Scope.PARSE) { "Predefined variables: ${calc.vars}" }
    Trace.trace(Scope.PARSE) { "Custom functions: ${calc.customFunctions}" }
    do {
        val allOperators = buildSet {
            addAll(calc.operators)
            addAll(calc.customVariables)
            addAll(calc.customFunctions)
        }
        var text: String? = null
        var foundOp = OpMatch()
        i1 = pos.index
        while ((i1 < expr.length) && (expr[i1].isWhitespace())) {
            i1++
        }
        pos.index = i1
        if (i1 >= expr.length) break

        val minus = ((expr).isNotEmpty() && (expr[pos.index] == '-'))

        val number =
            when (calc.type) { // parse text to number based on number format allowed in the calculator
                Double::class -> {
                    parseDouble(expr, pos)
                }

                else -> TODO("Implement later")
            }

        if ((number == null) && minus && ((lastOpType == OpType.LEFTP) || lastOpType == OpType.OPERATOR
                    || lastOpType == OpType.NEGATE  || lastOpType == OpType.EMPTY || lastOpType == OpType.SEPARATOR)) {
            oper = Oper(Op.NEGATE, i1)
            i1 = i1 - Op.NEGATE.abbrev.length + 1
        } else {

            //Check if text is found
            if (expr[i1] == '"') {
                val endQuote = expr.indexOf('"', i1 + 1)
                if (endQuote == -1) {
                    parseError = ParseError(UNCLOSED_TEXT, i1, expr.substring(i1))
                    return ParseResult(tokens, parseError)
                }
                text = expr.substring(i1 + 1, endQuote)
                pos.index = endQuote + 1
            } else {
                i2 = pos.index
                if (i2 <= i1) { // Find operator if it exists
                    foundOp = Op.operator(expr, i1, allOperators)
                    oper = foundOp.op?.let { Oper(it, pos.index) }
                }
            }
        }

        if ((number == null) && (text == null)) {   // Operator (including variables and separators)

            if (oper == null) {
                parseError = ParseError(foundOp.error ?: UNPARSEABLE, i1,foundOp.operator ?: "")
                return ParseResult(tokens, parseError)
            }
            when (oper.op) {
                Op.SEPARATOR -> {
                    if (pLevel <= 0) {
                        parseError = ParseError(SEPARATOR_NOT_IN_FUNCTION, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if ((lastOpType == OpType.OPERATOR) || (lastOpType == OpType.LEFTP) || (lastOpType == OpType.SEPARATOR)) {
                        parseError = ParseError(MISPLACED_SEPARATOR, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    lastOpType = OpType.SEPARATOR
                }


                Op.LEFTP -> {
                    if (lastOpType == OpType.SEPARATOR) {
                        parseError = ParseError(MISPLACED_PARENTHESIS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (pos.index == expr.length - 1) {
                        parseError = ParseError(MISPLACED_PARENTHESIS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.NUMBER || lastOpType == OpType.SYMBOL || lastOpType == OpType.RIGHTP) {
                        tokens.add(OperatorToken(Op.MULTIPLY, i1))
                    }
                    pLevel++; leftpPos = i1
                    lastOpType = OpType.LEFTP
                }

                Op.RIGHTP -> {
                    if (lastOpType == OpType.SEPARATOR) {
                        parseError = ParseError(MISPLACED_SEPARATOR, i1 - 1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.LEFTP) {
                        parseError = ParseError(EMPTY_PARENTHESIS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.OPERATOR) {
                        parseError = ParseError(MISPLACED_OPERATOR, i1 - 1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (pos.index == 0) {
                        parseError = ParseError(MISPLACED_PARENTHESIS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    pLevel--
                    lastOpType = OpType.RIGHTP
                }

                in unaryOperators -> {
                    if (lastOpType == OpType.NEGATE){
                        parseError = ParseError(CONSECUTIVE_NEGATE, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.UNARY){
                        parseError = ParseError(CONSECUTIVE_UNARY, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.NUMBER || lastOpType == OpType.SYMBOL || lastOpType == OpType.RIGHTP) {
                        tokens.add(OperatorToken(Op.MULTIPLY, i1))
                    }
                    if (oper.op == Op.NEGATE) {
                        lastOpType = OpType.NEGATE
                    } else {
                        lastOpType = OpType.UNARY
                    }
                }

                in symbols + calc.customVariables -> {

                    if (lastOpType == OpType.FUNCTION){
                        parseError = ParseError(MISSING_PARENTHESIS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.SYMBOL) {
                        tokens.add(OperatorToken(Op.MULTIPLY, i1))
                    }
                    if (lastOpType == OpType.NUMBER) {
                        tokens.add(OperatorToken(Op.MULTIPLY, i1))
                    }
                    if (lastOpType == OpType.RIGHTP) {
                        parseError = ParseError(MISSING_OPERATOR, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    lastOpType = OpType.SYMBOL
                }

                in basicOperators -> {
                    if (lastOpType == OpType.FUNCTION){
                        parseError = ParseError(MISSING_PARENTHESIS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.UNARY){
                        parseError = ParseError(MISPLACED_OPERATOR, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }

                    if (lastOpType == OpType.OPERATOR) {
                        parseError = ParseError(MISSING_OPERAND, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if (lastOpType == OpType.SEPARATOR) {
                        parseError = ParseError(MISSING_OPERAND, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if ((pos.index == 0) || pos.index == expr.length - 1) {
                        parseError = ParseError(MISPLACED_OPERATOR, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    lastOpType = OpType.OPERATOR
                }

                else -> { //Function without arguments should be defined as constants
                    if (! oper.op.isFunction()) {  // Only functions in here of programming error, really
                        Trace.err(Scope.PARSE) { "Preparsing operator ${oper.op.abbrev} off track, programming error" }
                        parseError = ParseError(UNPARSEABLE, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    Trace.debug(Scope.PARSE) { "found function: ${oper.op}" }
                    if (lastOpType == OpType.SYMBOL || (lastOpType == OpType.NUMBER)){
                        tokens.add(OperatorToken(Op.MULTIPLY, i1))
                    }
                    if ((lastOpType == OpType.FUNCTION) ){
                        parseError = ParseError(CONSECUTIVE_FUNCTIONS, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    if ((lastOpType == OpType.RIGHTP) ){
                        parseError = ParseError(MISSING_OPERATOR, i1, oper.op.abbrev)
                        return ParseResult(tokens, parseError)
                    }
                    lastOpType = OpType.FUNCTION
                }
            }
            if (pLevel < 0) {
                parseError = ParseError(TOO_MANY_RIGHT_PARENTHESIS, i1)
                return ParseResult(tokens, parseError)
            }
            tokens.add(OperatorToken(oper.op, oper.pos))
            pos.index = i1 + oper.op.abbrev.length
        } else {
                //number or text
                if (lastOpType == OpType.FUNCTION) {
                    parseError = ParseError(MISSING_PARENTHESIS, i1)
                    return ParseResult(tokens, parseError)
                }
                if (lastOpType == OpType.SYMBOL) {
                    parseError = ParseError(MISSING_OPERATOR, i1)
                    return ParseResult(tokens, parseError)
                }
                if (lastOpType == OpType.NUMBER) {
                    parseError = ParseError(MISSING_OPERATOR, i1)
                    return ParseResult(tokens, parseError)
                }
                if (lastOpType == OpType.TEXT) {
                    parseError = ParseError(MISSING_OPERATOR, i1)
                    return ParseResult(tokens, parseError)
                }
                if (lastOpType == OpType.RIGHTP) {
                    parseError = ParseError(MISSING_OPERATOR, i1)
                    return ParseResult(tokens, parseError)
                }
            if (number != null) {
                lastOpType = OpType.NUMBER
                tokens.add(NumberToken(number, i1))
            } else if (text != null) {
                lastOpType = OpType.TEXT
                if (text.length > MAX_TEXT_VAR_SIZE) {
                    parseError = ParseError(TEXTARG_SIZE_EXCEEDED, i1)
                    return ParseResult(tokens, parseError)
                }
                tokens.add(TextToken(text, i1))
            } else {
                Trace.err(Scope.PARSE) { "Neither number nor text or operator at pos $i1" }
                return ParseResult(tokens, ParseError(UNPARSEABLE, i1))
            }

        }
    } while (pos.index < expr.length)

    if (pLevel > 0) {
        parseError = ParseError(TOO_MANY_LEFT_PARENTHESIS, leftpPos)
        return ParseResult(tokens, parseError)
    }
    return ParseResult(tokens, null)
}

private enum class OpType {
    NUMBER, TEXT, FUNCTION, SYMBOL, OPERATOR, UNARY, SEPARATOR, LEFTP, RIGHTP, EMPTY, NEGATE
}

private data class Oper(
    val op: OpI,
    val pos: Int,
)

data class ParseResult(val tokens: List<Token>, val parseError: ParseError?)

class ParsePosition(var index: Int = 0)