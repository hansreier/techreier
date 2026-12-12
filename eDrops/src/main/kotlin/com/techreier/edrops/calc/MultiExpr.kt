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

    fun parse() {
        splitMultiExpr(multiExpr).forEach { (assignment, globalAssignmentOffset) ->
            val trimmed = assignment.trim()
            Trace.info(Scope.PARSE, "Multiexpr: $assignment")
            if (trimmed.isEmpty()) return@forEach
            if (trimmed.startsWith(COMMENT_PREFIX)) return@forEach

          //  val eqIndex = assignment.indexOf('=')
            val eqIndex = findAssignIndex(assignment)
            val exprText = assignment.substring(eqIndex + 1)
            val exprTextOffset = globalAssignmentOffset + eqIndex + 1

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
    }

    fun calculate() {
        Trace.info(Scope.CALC, "calculating multi expressions")
        var i = 0
        var from = 0
        var count = 0
        var repeat = false
        while (i < exprList.size ) {
            val expr = exprList[i]
            Op.RES.prior = DEFAULT_LEVEL
            Trace.debug(Scope.CALC, "Expression: ${expr.expr}")
            val operator = expr.calculate()
            if (operator == Op.REPEAT) {
                if (repeat) {
                    throw CalcException( CONSECUTIVE_REPEAT, Op.REPEAT.abbrev,"Consequtive repeat")
                }
                repeat = true
                Trace.debug("Repeat from index=$i")
                from = i
                count = 0
            }
            if (operator == Op.UNTIL) {
                if (!repeat) {
                    throw CalcException( NO_REPEAT, Op.UNTIL.abbrev,"Until without repeat")
                }

                count++
                Trace.debug("Inside repeat loop count=$count")
                if (count  > MAX_CALC_ITERATIONS) {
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
}
