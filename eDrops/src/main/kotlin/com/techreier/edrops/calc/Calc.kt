package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.booleanOperators
import com.techreier.edrops.calc.Op.Companion.variables
import com.techreier.edrops.calc.utils.PrintRow
import com.techreier.edrops.util.Trace
import com.techreier.edrops.exceptions.CalcException
import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace.err
import kotlin.reflect.KClass

abstract class Calc<T: Any> {
    abstract val type: KClass<T>
    abstract val vars: MutableMap<OpI, T>
    var customFunctions: Set<OpI> = emptySet()  //The use of immutable set can be discussed here.
    val printRows = mutableListOf<PrintRow>()
    var customVariables: Set<OpI> = emptySet() //The use of immutable set can be discussed her
    val stack = ArrayDeque<Any>()
    val s = Op.entries.size
    val logBuffer = StringBuilder()
    var rowSeparator: String = " "
    var colSeparator: String =  " "
    var depth = 0
    var decimalSeparator ='.'
    //Common operators for all calculators
    var operators: Set<OpI>  = setOf(
        Op.ADD,Op.LOG10, Op.POW10,
        Op.SUBTRACT, Op.DIVIDE, Op.MULTIPLY, Op.SQR, Op.POW,
        Op.SEPARATOR, Op.LEFTP, Op.RIGHTP, Op.NEGATE, Op.ABS, Op.SIGN,
        Op.SUMOF, Op.MAX, Op.MIN, Op.SELECT, Op.TRUE, Op.FALSE, Op.REPEAT, Op.UNTIL,
        Op.IF, Op.ELSEIF, Op.ELSE,Op.ENDIF, Op.BREAK
    ) + variables

    fun clear() {
        stack.clear()
    }

    abstract fun getFromStack(): T

    abstract fun value(value: Any): T

    abstract operator fun set(op: OpI, value: T)

    abstract fun parseValue(input: String): T

    abstract fun setAll(newVars: Map<OpI, T>)

    abstract operator fun get(op: OpI): T

    abstract operator fun get(name: String): T

    abstract operator fun set(name: String, value: T)

    abstract fun bool(value: Any): Boolean

    abstract fun enter(number: Number)

    fun setCustomVariable(op: OpI) {
        if (customVariables.size >= MAX_CUSTOM_VARIABLES) {
            throw CalcException(TOO_MANY_VARIABLES, op.abbrev)
        }
        operators += op
        customVariables += op
    }

    fun setCustomFunction(op: OpI) {
        if (customFunctions.size >= MAX_CUSTOM_FUNCTIONS) {
            throw CalcException(TOO_MANY_FUNCTIONS, op.abbrev)
        }
        operators += op
        customFunctions += op
    }

    fun setType(op: OpI, variable: OpI) {
        variable.prior = when {
            op in booleanOperators -> PRIOR_BOOLEAN
            op in variables || op in customVariables -> op.prior
            else -> PRIOR_DEFAULT
        }
    }

    fun enter(number: String) {
        try {
            val value = parseValue(number)
            stack.addFirst(value)
        } finally {
            traceStack { number }
        }
    }

    fun enterText(text: String) {
        try {
            stack.addFirst(text)
        } finally {
            traceStack { text }
        }
    }

    protected abstract fun opr(operator: OpI, noArgs: Int)


    fun operate(operator: OpI, noRealArgs: Int = operator.noArgs): Any? {
        var noArgs = noRealArgs
        try {
            if (noArgs <= -1000) // Allow for RPN direct input of variable number of arguments.
                noArgs = stack.size
            else if (noArgs < 0) {
                noArgs = maxOf(stack.size, -noArgs)
            }

            if (stack.size < noArgs) {
                err(Scope.CALC) { "${operator.abbrev} : Too few arguments ${stack.size}, must be $noArgs! or more" }
                throw CalcException(TOO_FEW_ARGUMENTS, operator.abbrev)
            }

            if (operator !in operators) {
                err(Scope.CALC) { "Operator ${operator.abbrev} invalid for ${type.simpleName}." }
                throw CalcException(INVALID_ARGUMENT, operator.abbrev)
            }

            opr(operator, noArgs)

            return stack.firstOrNull()

        } catch (e: Exception) {
            err(Scope.CALC) { "Calculation error: ${operator.abbrev} ${e.message}." }
            when (e) {
                is CalcException -> {
                    throw CalcException (e.key, e.oper, e.detailMessage)
                }
                is ArithmeticException -> {
                    throw CalcException(CALCULATION_ERROR, operator.abbrev, e.message)
                }
                is IllegalArgumentException -> {
                    throw CalcException(INVALID_ARGUMENT, operator.abbrev, e.message)
                }
                is ClassCastException -> {
                    throw CalcException(INVALID_ARGUMENT, operator.abbrev, e.message)
                }
                else -> {
                    throw e
                }
            }
        }  finally {
            traceStack { operator.abbrev }
        }
    }

    fun result(): Any {
        traceStack { "Result: " }
        if (stack.isEmpty()) throw CalcException(NO_RESULT, "calc")
        if (stack.size > 1) throw CalcException(MULTIPLE_RESULTS, "calc")
        return stack.first()
    }

    fun allResults(): ArrayList<Any> {
        val list = ArrayList(stack)
        list.reverse()
        return list
    }

    // Log the stack
    inline fun traceStack(operation: () -> String = { "" }) {
        Trace.trace(Scope.CALC) {
            val stack = stack.joinToString(separator = " ", prefix = "[", postfix = "]")
            val paddedOp = operation().padEnd(OPERATOR_TEXT_LOG_SIZE, ' ')
            "$paddedOp$stack"
        }
    }

    // Use entered text or if direct match on operator, operator name and unit
    fun resolveLabel(label: String): String {
        val variable: OpI? = Op.entries.find { it.abbrev.equals(label, ignoreCase = true) }
            ?: customVariables.find { it.abbrev.equals(label, ignoreCase = true) }
            ?: customFunctions.find { it.abbrev.equals(label, ignoreCase = true) }
        return if (variable != null && variable.unit.isNotEmpty()) {
            "$label [${variable.unit}]"
        } else {
            label
        }
    }

}