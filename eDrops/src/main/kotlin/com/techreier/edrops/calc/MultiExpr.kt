package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.DEFAULT_LEVEL
import com.techreier.edrops.calc.utils.errorIndicator
import com.techreier.edrops.calc.utils.isValidVarName
import com.techreier.edrops.calc.utils.maskComments
import com.techreier.edrops.calc.utils.sanitize
import com.techreier.edrops.calc.utils.splitMultiExpr
import com.techreier.edrops.exceptions.CalcException
import com.techreier.edrops.exceptions.ParseException
import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace

class MultiExpr<T : Any>(val calc: Calc<T>, multiExpr: String) {

    val multiExpr = maskComments(multiExpr).sanitize()
    val exprList = mutableListOf<Expr<T>>()
    var boolJump = IntArray(0)
    var skipJump = IntArray(0)
    var exprTextOffsets = mutableListOf<Int>()

    fun parse() {

        splitMultiExpr(multiExpr).forEach { (assignment, globalAssignmentOffset) ->
            val trimmed = assignment.trim()
            Trace.info(Scope.PARSE, "Multiexpr: $assignment")
            if (trimmed.isEmpty()) return@forEach
            if (trimmed.startsWith(COMMENT_PREFIX)) return@forEach

            val eqIndex = findAssignIndex(assignment)
            val exprText = assignment.substring(eqIndex + 1)
            val exprTextOffset = globalAssignmentOffset + eqIndex + 1
            exprTextOffsets.add(exprTextOffset)

            try {
                if (eqIndex != -1) {
                    val rawVarPart = assignment.substring(0, eqIndex).trim()
                    if (rawVarPart.length > MAX_LEFT_LENGTH) {
                        throw ParseException(
                            "Too many characters in symbol",
                            ParseError(ILLEGAL_LEFT_LENGTH, 0, rawVarPart)
                        )
                    }
                    val parenStart = rawVarPart.indexOf('(')
                    val isFunction = parenStart != -1 && rawVarPart.endsWith(")")
                    val variableName = (if (isFunction) rawVarPart.substring(0, parenStart).trim() else rawVarPart).lowercase()

                    if (!variableName.isValidVarName()) {  //TODO ReierAsk wrong error message for functions.
                        throw ParseException(
                            "Illegal variable name",
                            ParseError(ILLEGAL_VARIABLE_NAME, -1, variableName)
                        )
                    }
                    val expr = Expr(calc, exprText)
                    val existingOp: OpI? = Op.entries.find { it.abbrev.equals(variableName, ignoreCase = true) }
                        ?: calc.customVariables.find { it.abbrev.equals(variableName, ignoreCase = true) }
                        ?: calc.customFunctions.find { it.abbrev.equals(variableName, ignoreCase = true) }
                    val targetOp = if (isFunction) {
                        if (existingOp != null) {
                            throw ParseException("Symbol exists", ParseError(USED_SYMBOL, -1, variableName))
                        }
                        val argContent = rawVarPart.substring(parenStart + 1, rawVarPart.length - 1).trim()
                        val params = if (argContent.isEmpty()) emptyList() else argContent.split(';').map { it.trim() }
                        params.forEach { paramName ->
                            if (paramName.isNotEmpty()) {
                                calc.setCustomVariable(VarOp(paramName))
                            }
                        }
                        val noArgs = params.size
                        Trace.info(Scope.PARSE, "new function: $variableName, noArgs: $noArgs")
                        val newOp = CustomFunction(variableName, noArgs, 1, expr, calc)
                        calc.setCustomFunction(newOp)
                        newOp
                    } else {
                        if (existingOp == null) {
                            Trace.info(Scope.PARSE, "new variable: $variableName")
                            val newOp = VarOp(variableName)
                            calc.setCustomVariable(newOp)
                            newOp
                        } else if (existingOp.isVariable()) {
                            existingOp
                        } else {
                            throw ParseException("Symbol exists", ParseError(USED_SYMBOL, -1, variableName))
                        }
                    }

                    expr.parse()
                    expr.target = targetOp
                    exprList.add(expr)
                } else {
                    val expr = Expr(calc, assignment)
                    expr.parse()
                    expr.target = Op.RES
                    exprList.add(expr)
                }
            } catch (e: ParseException) {
                e.parseError.position += exprTextOffset
                throw e
            }
        }
        parseStatements()
    }

    fun parseStatements() {
        boolJump = IntArray(exprList.size) { -1 }
        skipJump = IntArray(exprList.size) { -1 }

        val stack = ArrayDeque<Any>()

        for (i in exprList.indices) {
            val lastOperatorToken = exprList[i].tokens.lastOrNull { it is OperatorToken } as? OperatorToken
            val pos = (lastOperatorToken?.position ?: 0) + exprTextOffsets[i]
            val op = lastOperatorToken?.operator ?: Op.DUMMY

            when (op) {
                Op.REPEAT -> {
                    stack.addLast(RepeatState(repeatIndex = i, repeatPos = pos))
                }

                Op.BREAK -> {
                    val state = stack.lastOrNull { it is RepeatState } as? RepeatState
                        ?: throw ParseException("Break without repeat", ParseError(NO_REPEAT, pos, op.abbrev))
                    state.breakIndices.add(i)
                }

                Op.UNTIL -> {
                    val state = stack.lastOrNull() as? RepeatState
                        ?: throw ParseException(
                            if (stack.isNotEmpty()) "Missing endif" else "Until without repeat",
                            ParseError(if (stack.isNotEmpty()) MISSING_ENDIF else NO_REPEAT, pos, op.abbrev)
                        )
                    stack.removeLast()
                    boolJump[i] = state.repeatIndex
                    for (breakIdx in state.breakIndices) {
                        skipJump[breakIdx] = i + 1
                    }
                }

                Op.IF -> {
                    stack.addLast(IfState(condIndex = i, ifPos = pos))
                }

                Op.ELSEIF -> {
                    val state = stack.lastOrNull() as? IfState
                        ?: throw ParseException(
                            if (stack.isNotEmpty()) "Missing until" else "ElseIf without if",
                            ParseError(if (stack.isNotEmpty()) MISSING_UNTIL else ELSEIF_WITHOUT_IF, pos, op.abbrev)
                        )
                    if (state.hasElse) {
                        throw ParseException("ElseIf after else", ParseError(ELSEIF_AFTER_ELSE, pos, op.abbrev))
                    }
                    boolJump[state.condIndex] = i
                    state.condIndex = i
                    state.exitIndices.add(i)
                }

                Op.ELSE -> {
                    val state = stack.lastOrNull() as? IfState
                        ?: throw ParseException(
                            if (stack.isNotEmpty()) "Missing until" else "Else without if",
                            ParseError(if (stack.isNotEmpty()) MISSING_UNTIL else NO_IF, pos, op.abbrev)
                        )
                    if (state.hasElse) {
                        throw ParseException("Duplicate else", ParseError(DUPLICATE_ELSE, pos, op.abbrev))
                    }
                    boolJump[state.condIndex] = i + 1
                    state.hasElse = true
                    state.exitIndices.add(i)
                }

                Op.ENDIF -> {
                    val state = stack.lastOrNull() as? IfState
                        ?: throw ParseException(
                            if (stack.isNotEmpty()) "Missing until" else "Endif without if",
                            ParseError(if (stack.isNotEmpty()) MISSING_UNTIL else NO_IF, pos, op.abbrev)
                        )
                    stack.removeLast()
                    if (!state.hasElse) {
                        boolJump[state.condIndex] = i + 1
                    }
                    for (exitIdx in state.exitIndices) {
                        skipJump[exitIdx] = i + 1
                    }
                }

                else -> {} // Skip handling all other statements
            }
        }

        if (stack.isNotEmpty()) {
            when (val top = stack.last()) {
                is RepeatState -> throw ParseException("Missing until", ParseError(MISSING_UNTIL, top.repeatPos, Op.REPEAT.abbrev))
                is IfState -> throw ParseException("If without endif", ParseError(MISSING_ENDIF, top.ifPos, Op.IF.abbrev))
            }
        }
    }

    fun calculate() {
        Trace.info(Scope.CALC, "calculating multi expression")

        var i = 0
        var count = 0
        var cameFromFalseJump = false

        while (i < exprList.size) {
            val expr = exprList[i]
            if (expr.target.isFunction()) { //Skip function definitions in calculation
                i++
                continue
            }
            Op.RES.prior = DEFAULT_LEVEL

            Trace.debug(Scope.CALC, "Expression: ${expr.expr}")
            try {
                val operator = expr.calculate()

                if (operator == Op.ELSE || (operator == Op.ELSEIF && !cameFromFalseJump)) {
                    i = skipJump[i]
                    cameFromFalseJump = false
                } else {
                    cameFromFalseJump = false

                    when (operator) {
                        Op.IF, Op.ELSEIF -> {
                            val cond = expr.bool(expr.result())
                            if (cond) {
                                i++
                            } else {
                                i = boolJump[i]
                                cameFromFalseJump = true
                            }
                        }

                        Op.ENDIF -> {
                            i++
                        }

                        Op.REPEAT -> {
                            count = 0
                            i++
                        }

                        Op.BREAK -> {
                            i = skipJump[i]
                        }

                        Op.UNTIL -> {
                            count++
                            if (count > MAX_CALC_ITERATIONS) {
                                throw CalcException(
                                    MAX_ITERATIONS_EXCEEDED,
                                    MAX_CALC_ITERATIONS.toString(),
                                    "Too many iterations"
                                )
                            }
                            val stop = expr.bool(expr.result())
                            i = if (stop) i + 1 else boolJump[i] + 1
                        }

                        else -> {
                            i++
                            val target = expr.target
                            expr.setType(operator, target)
                            val result = expr.result()
                            Trace.info(Scope.CALC, "Result=$result")
                            expr[target] = expr.value(result)
                        }
                    }
                }
            } catch (e: CalcException) {
                e.errorIndicator = errorIndicator(expr.expr)
                throw e
            } catch (_: ClassCastException) {
                throw CalcException(INVALID_RESULT, expr.expr, "Invalid result", errorIndicator(expr.expr))
            }
        }
    }

    operator fun set(op: OpI, value: T) {
        calc[op] = value
    }

    operator fun get(op: OpI): T {
        return calc[op]
    }

    operator fun get(op: String): T {
        return calc[op]
    }

    fun findAssignIndex(s: String): Int {
        for (i in s.indices) {
            if (s[i] == '=') {
                val prev = s.getOrNull(i - 1)
                val next = s.getOrNull(i + 1)
                if (prev !in listOf('=', '<', '>', '!') && next != '=') {
                    return i
                }
            }
        }
        return -1
    }

    private class IfState(
        var condIndex: Int,
        val ifPos: Int,
        var hasElse: Boolean = false,
        val exitIndices: MutableList<Int> = mutableListOf()
    )

    private class RepeatState(
        val repeatIndex: Int,
        val repeatPos: Int,
        val breakIndices: MutableList<Int> = mutableListOf()
    )

}
