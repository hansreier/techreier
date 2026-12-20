package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.DEFAULT_LEVEL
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
                    val rawVarPart = assignment.substring(0, eqIndex)
                    val variableName = rawVarPart.trim().lowercase()
                    val existingOp: OpI? = Op.entries.find { it.abbrev.equals(variableName, ignoreCase = true) }
                        ?: calc.customVariables.find { it.abbrev.equals(variableName, ignoreCase = true) }

                    val targetOp = if (existingOp == null) {
                        Trace.info(Scope.PARSE, "new variable: $variableName")
                        val newOp = VarOp(variableName)
                        calc.set(newOp)
                        newOp
                    } else {
                        if (existingOp.isVariable()) {
                            existingOp
                        } else {
                            throw ParseException("Variable exists", ParseError(ILLEGAL_VARIABLES, -1, variableName))
                        }
                    }

                    val expr = Expr(calc, exprText)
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

        val ifStack = ArrayDeque<IfState>()
        val repeatStack = ArrayDeque<RepeatState>()

        for (i in exprList.indices) {
            val lastOperatorToken = exprList[i].tokens.lastOrNull { it is OperatorToken } as? OperatorToken
            val pos = (lastOperatorToken?.position ?: 0) + exprTextOffsets[i]
            val op = lastOperatorToken?.operator ?: Op.DUMMY

            when (op) {
                Op.REPEAT -> {
                    repeatStack.addLast(RepeatState(repeatIndex = i, repeatPos = pos))
                }

                Op.BREAK -> {
                    val state = repeatStack.lastOrNull()
                        ?: throw ParseException("Break without repeat", ParseError(NO_REPEAT, pos, op.abbrev))
                    state.breakIndices.add(i)
                }

                Op.UNTIL -> {
                    val state = repeatStack.removeLastOrNull()
                        ?: throw ParseException("Until without repeat", ParseError(NO_REPEAT, pos, op.abbrev))
                    if (ifStack.isNotEmpty() && (ifStack.last().condIndex > state.repeatIndex)) {
                        throw ParseException(MISSING_ENDIF, ParseError(MISSING_ENDIF, pos, op.abbrev))
                    }
                    boolJump[i] = state.repeatIndex
                    for (breakIdx in state.breakIndices) {
                        skipJump[breakIdx] = i + 1
                    }
                }

                Op.IF -> {
                    ifStack.addLast(IfState(condIndex = i, ifPos = pos))
                }

                Op.ELSEIF -> {
                    val state = ifStack.lastOrNull()
                        ?: throw ParseException("ElseIf without if", ParseError(ELSEIF_WITHOUT_IF, pos, op.abbrev))
                    if (state.hasElse) {
                        throw ParseException("ElseIf after else", ParseError(ELSEIF_AFTER_ELSE, pos, op.abbrev))
                    }
                    boolJump[state.condIndex] = i
                    state.condIndex = i
                    state.exitIndices.add(i)
                }

                Op.ELSE -> {
                    val state = ifStack.lastOrNull()
                        ?: throw ParseException("Else without if", ParseError(NO_IF, pos, op.abbrev))
                    if (state.hasElse) {
                        throw ParseException("Duplicate else", ParseError(DUPLICATE_ELSE, pos, op.abbrev))
                    }
                    boolJump[state.condIndex] = i + 1
                    state.hasElse = true
                    state.exitIndices.add(i)
                }

                Op.ENDIF -> {
                    val state = ifStack.removeLastOrNull()
                        ?: throw ParseException("Endif without if", ParseError(NO_IF, pos, op.abbrev))
                    if (repeatStack.isNotEmpty() && repeatStack.last().repeatIndex > state.condIndex) {
                        throw ParseException("Missing until", ParseError(MISSING_UNTIL, pos, op.abbrev))
                    }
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

        if (repeatStack.isNotEmpty()) {
            val repeatPos = repeatStack.last().repeatPos
            throw ParseException("Missing until", ParseError(MISSING_UNTIL, repeatPos, Op.REPEAT.abbrev))
        }
        if (ifStack.isNotEmpty()) {
            val ifPos = ifStack.last().ifPos
            throw ParseException("If without endif", ParseError(MISSING_ENDIF, ifPos, Op.IF.abbrev))
        }
    }

    fun calculate() {
        Trace.info(Scope.CALC, "calculating multi expressions")

        var i = 0
        var count = 0
        var cameFromFalseJump = false

        while (i < exprList.size) {
            val expr = exprList[i]
            Op.RES.prior = DEFAULT_LEVEL

            Trace.debug(Scope.CALC, "Expression: ${expr.expr}")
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
                        try {
                            val result = expr.result()
                            Trace.info(Scope.CALC, "Result=$result")
                            expr[target] = expr.value(result)
                        } catch (_: ClassCastException) {
                            throw CalcException(INVALID_RESULT, expr.expr, "Invalid result")
                        }
                    }
                }
            }
        }
    }

    fun calculateOld() {
        Trace.info(Scope.CALC, "calculating multi expressions")
        var i = 0
        var from = 0
        var count = 0
        var repeat = false
        while (i < exprList.size) {
            val expr = exprList[i]
            Op.RES.prior = DEFAULT_LEVEL
            Trace.debug(Scope.CALC, "Expression: ${expr.expr}")
            val operator = expr.calculate()
            if (operator == Op.REPEAT) {
                if (repeat) {
                    throw CalcException(CONSECUTIVE_REPEAT, Op.REPEAT.abbrev, "Consequtive repeat")
                }
                repeat = true
                Trace.debug("Repeat from index=$i")
                from = i
                count = 0
            }
            if (operator == Op.UNTIL) {
                if (!repeat) {
                    throw CalcException(NO_REPEAT, Op.UNTIL.abbrev, "Until without repeat")
                }

                count++
                Trace.debug("Inside repeat loop count=$count")
                if (count > MAX_CALC_ITERATIONS) {
                    throw CalcException(MAX_ITERATIONS_EXCEEDED, MAX_CALC_ITERATIONS.toString(), "Too many iterations")
                }

                val stop = expr.bool(expr.result())
                Trace.debug("Until to index=$i stop=$stop count=$count")
                if (stop) {
                    repeat = false
                } else {
                    i = from
                }
            }
            i++
            val target = expr.target
            expr.setType(operator, target)
            try {
                val result = expr.result()
                Trace.info(Scope.CALC, "Result=$result")
                expr[target] = expr.value(result)
            } catch (_: ClassCastException) {
                throw CalcException(INVALID_RESULT, expr.expr, "Invalid result")
            }
        }

    }

    operator fun set(op: OpI, value: T) {
        calc[op] = value
    }

    operator fun get(op: OpI): T {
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
