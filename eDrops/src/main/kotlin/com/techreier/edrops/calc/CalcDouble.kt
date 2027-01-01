package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.basicOperators
import com.techreier.edrops.calc.Op.Companion.constants
import com.techreier.edrops.calc.Op.Companion.functions
import com.techreier.edrops.calc.Op.Companion.parenthesis
import com.techreier.edrops.calc.Op.Companion.variables
import com.techreier.edrops.calc.utils.PrintRow
import com.techreier.edrops.calc.utils.VarType
import com.techreier.edrops.calc.utils.varType
import com.techreier.edrops.config.MAX_DECIMALS
import com.techreier.edrops.exceptions.CalcException
import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace
import com.techreier.edrops.util.Trace.err
import com.techreier.edrops.util.formatCompact
import kotlin.Double.Companion.NaN
import kotlin.math.*
import kotlin.random.Random
import kotlin.reflect.KClass
import kotlin.time.DurationUnit
import kotlin.time.TimeSource

private const val DEGREES_TO_RADIANS = PI / 180
private const val RADIANS_TO_DEGREES = 180 / PI

class CalcDouble : Calc<Double>() {
    override val type: KClass<Double> = Double::class
    override val vars: MutableMap<OpI, Double> = mutableMapOf()
    var decimals = 4
    private val startTime = TimeSource.Monotonic.markNow()
    var radians = true

    init {
        operators += setOf(Op.SIN, Op.COS, Op.TAN, Op.ASIN, Op.ACOS, Op.ATAN, Op.RAD, Op.DEG, Op.EX, Op.LN, Op.LOG2,
            Op.SQRT, Op.EULER, Op.PI, Op.C0, Op.HYP, Op.GYP, Op.NEGATE, Op.RANDOM, Op.TIME, Op.SELECT, Op.GT, Op.LT,
            Op.GTE, Op.LTE, Op.EQ, Op.NEQ, Op.NOT, Op.AND, Op.OR, Op.PRINT,
            Op.LOG, Op.LOGLINE, Op.LOGSEPARATOR, Op.DECIMALS, Op.CYCLE, Op.MODULO
        )

        this[Op.RADIANS] = TRUE //Check for consistency in set of enums
        val missing = operators.filter { it !in (functions + constants + basicOperators + variables + parenthesis) }
        require(missing.isEmpty()) {
            "Operators missing in operator lists: $missing"
        }

    }

    override fun getFromStack(): Double = stack.removeFirst() as Double

    override fun value(value: Any): Double = value as Double

    override operator fun set(op: OpI, value: Double) {
        vars[op] = when (op.varType) {
            VarType.NUMBER -> value
            VarType.BOOLEAN -> if (value > 0.5) 1.0 else 0.0
            VarType.INTEGER -> if (value.isFinite()) value.roundToInt().toDouble() else NaN
        }
        if (op == Op.RADIANS) radians = (vars[op] ?: 0.0) > 0.5
    }

    override fun setAll(newVars: Map<OpI, Double>) {
        vars.putAll(newVars)
    }

    override operator fun get(op: OpI): Double {
        val variable = vars[op] ?: throw IllegalArgumentException("No variable ${op.abbrev}")
        return variable
    }

    override operator fun get(name: String): Double {
        val op = vars.keys.find { it.abbrev == name } ?: throw IllegalArgumentException("No variable $name")
        return get(op)
    }

    override operator fun set(name: String, value: Double) {
        val op = vars.keys.find { it.abbrev == name } ?: customVariables.find { it.abbrev == name } ?: VarOp(name
        ).also { customVariables += it; operators += it; }
        set(op, value)
    }

    override fun bool(value: Any): Boolean = when (value) {
        is Boolean -> value
        is Number -> value.toDouble() > 0.5
        else -> throw ClassCastException("Cannot convert ${value::class.simpleName} to Boolean")
    }

    override fun parseValue(input: String): Double {
        try {
            return input.toDouble()
        } catch (_: NumberFormatException) {
            throw CalcException(DOUBLE_FORMAT_ERROR, input)
        }
    }

    override fun enter(number: Number) {
        stack.addFirst(number.toDouble())
        traceStack { number.toString() }
    }

    override fun opr(operator: OpI, noArgs: Int) {
        val x: Double
        val y: Double
        val arg = stack.iterator()
        val r = ArrayList<Double>()

        when (operator) {
            Op.ADD -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(x + y)
            }

            Op.SUBTRACT -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(x - y)
            }

            Op.MULTIPLY -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(x * y)
            }

            Op.MODULO -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(x.mod(y))
            }

            Op.DIVIDE -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(x / y)
            }

            Op.GT -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if (x - y > tol(x, y)) TRUE else FALSE)
            }

            Op.LT -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if (y - x > tol(x, y)) TRUE else FALSE)
            }

            Op.GTE -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if (x - y >= -tol(x, y)) TRUE else FALSE)
            }

            Op.LTE -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if (y - x >= -tol(x, y)) TRUE else FALSE)
            }

            Op.EQ -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if (abs(x - y) <= tol(x, y)) TRUE else FALSE)
            }

            Op.NEQ -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if (!(abs(x - y) <= tol(x, y))) TRUE else FALSE)
            }


            Op.AND -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if ((x > 0.5) && (y > 0.5)) TRUE else FALSE)
            }

            Op.OR -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(if ((x > 0.5) || (y > 0.5)) TRUE else FALSE)
            }

            Op.NEGATE -> {
                x = arg.nextDouble()
                r.add(-x)
            }

            Op.ABS -> {
                x = arg.nextDouble()
                r.add(abs(x))
            }

            Op.SIGN -> {
                x = arg.nextDouble()
                r.add(sign(x))
            }

            Op.SQR -> {
                x = arg.nextDouble()
                r.add(x * x)
            }

            Op.SQRT -> {
                x = arg.nextDouble()
                r.add(sqrt(x))
            }

            Op.POW -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(x.pow(y))
            }

            Op.SIN -> {
                x = arg.nextDouble()
                if (radians) r.add(sin(x).cleanZero())
                else r.add(sin(x * DEGREES_TO_RADIANS).cleanZero())
            }

            Op.ASIN -> {
                x = arg.nextDouble()
                if (radians) r.add(asin(x))
                else r.add(asin(x) * RADIANS_TO_DEGREES)
            }

            Op.COS -> {
                x = arg.nextDouble()
                if (radians) r.add(cos(x).cleanZero())
                else r.add(cos(x * DEGREES_TO_RADIANS).cleanZero())
            }

            Op.ACOS -> {
                x = arg.nextDouble()
                if (radians) r.add(acos(x))
                else r.add(acos(x) * RADIANS_TO_DEGREES)
            }

            Op.TAN -> {
                x = arg.nextDouble()
                if (radians) r.add(tan(x).cleanZero())
                else r.add(tan(x * DEGREES_TO_RADIANS).cleanZero())
            }

            Op.ATAN -> {
                x = arg.nextDouble()
                if (radians) r.add(atan(x))
                else r.add(atan(x) * RADIANS_TO_DEGREES)
            }

            Op.RAD -> {
                x = arg.nextDouble()
                r.add(x * DEGREES_TO_RADIANS)
            }

            Op.DEG -> {
                x = arg.nextDouble()
                r.add(x * RADIANS_TO_DEGREES)
            }

            Op.EX -> {
                x = arg.nextDouble()
                r.add(exp(x))
            }

            Op.LN -> {
                x = arg.nextDouble()
                r.add(ln(x))
            }

            Op.LOG10 -> {
                x = arg.nextDouble()
                r.add(log10(x))
            }

            Op.LOG2 -> {
                x = arg.nextDouble()
                r.add(log2(x))
            }

            Op.POW10 -> {
                x = arg.nextDouble()
                r.add(10.0.pow(x))
            }

            // Calculate hypotenuse
            Op.HYP -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(hypot(x, y))
            }

            // Right triangle leg from hypotenuse x and leg y: sqrt(x^2 - y^2)
            Op.GYP -> {
                y = arg.nextDouble()
                x = arg.nextDouble()
                r.add(sqrt(x * x - y * y))
            }

            Op.PI -> {
                r.add(PI)
            }

            Op.EULER -> {
                r.add(E)
            }

            Op.C0 -> {
                r.add(299792458.0)
            }

            Op.TRUE, Op.ELSE, Op.REPEAT, Op.ENDIF, Op.BREAK -> {
                r.add(TRUE)
            }

            Op.FALSE -> {
                r.add(FALSE)
            }

            Op.NOT -> {
                x = arg.nextDouble()
                r.add(if (x > 0.5) FALSE else TRUE)
            }

            Op.SELECT -> { // Mimics an IF statement
                val y = arg.nextDouble()
                val x = arg.nextDouble()
                val flag = arg.nextDouble()
                r.add(if (flag > 0.5) x else y)
            }

            Op.IF, Op.ELSEIF, Op.UNTIL -> {
                x = arg.nextDouble()
                r.add(if (x > 0.5) TRUE else FALSE)
            }

            Op.CYCLE -> {
                y = arg.nextDouble()
                x = arg.nextDouble() + 1
                r.add(if (y <= EPSILON || x >= y - EPSILON) 0.0 else x)

            }

            Op.PRINT -> {
                if (noArgs > MAX_PRINT_COLUMN_SIZE) {
                    throw CalcException(TOO_MANY_COLUMNS, "$MAX_PRINT_COLUMN_SIZE for ${Op.PRINT.abbrev}")
                }
                printRows.add(PrintRow(argList(arg, noArgs)))
                r.add(TRUE)
            }

            Op.LOG -> {
                logBuffer.append( argList(arg, noArgs).joinToString(colSeparator)).append(rowSeparator)
                r.add(TRUE)
            }

            Op.LOGLINE -> {
                logBuffer.append(argList(arg, noArgs).joinToString(colSeparator)).append('\n')
                r.add(TRUE)
            }


            Op.LOGSEPARATOR -> {
                if (noArgs > 2) throw CalcException(TOO_MANY_ARGUMENTS, Op.LOGSEPARATOR.abbrev)
                rowSeparator = arg.next() as String
                colSeparator = if (noArgs == 2) arg.next() as String else " "
                r.add(TRUE)
            }

            Op.DECIMALS -> {
                x = arg.nextDouble()
                if (x !in 0.0..MAX_DECIMALS.toDouble()) throw CalcException(DECIMAL_RANGE,
                    " [0..$MAX_DECIMALS] for ${Op.DECIMALS.abbrev}"
                )
                decimals = x.roundToInt()
                r.add(TRUE)
            }

            Op.RANDOM -> {
                r.add(Random.nextDouble())
            }

            Op.TIME -> {
                r.add(startTime.elapsedNow().toDouble(DurationUnit.SECONDS))
            }

            Op.SUMOF -> {
                r.add(0.0)
                repeat(noArgs) {
                    val x = arg.nextDouble()
                    r[0] = r.first() + x
                }
            }

            Op.MAX -> {
                var maximum = arg.nextDouble()
                repeat(noArgs - 1) {
                    maximum = max(maximum, arg.nextDouble())
                }
                r.add(maximum)
            }

            Op.MIN -> {
                var minimum = arg.nextDouble()
                repeat(noArgs - 1) {
                    minimum = min(minimum, arg.nextDouble())
                }
                r.add(minimum)
            }

            Op.REMOVE -> {}
            Op.YX -> {
                r.add(arg.nextDouble())
                r.add(arg.nextDouble())
            }

            in variables, in customVariables -> {
                val variable = vars[operator]
                variable ?: throw (CalcException(UNKNOWN_VARIABLE, operator.abbrev))
                r.add(variable)
            }

            is CustomFunction -> {
                if (operator !in customFunctions) {
                    throw CalcException(UNKNOWN_OPERATOR, operator.abbrev)
                }
                Trace.debug(Scope.CALC) { "Custom function: $operator" }
                val args = List(operator.noArgs) { stack.removeFirst() as Number }.reversed()
                operator.expr.calculate(args)

                return
            }

            else -> {
                val errorText = "Implementation of ${operator.abbrev} forgotten for ${type.simpleName}"
                err { "Implementation of ${operator.abbrev} forgotten for ${type.simpleName}" }
                throw (CalcException(UNKNOWN_OPERATOR, operator.abbrev, errorText))
            }
        }

        repeat(noArgs) {
            Trace.trace(Scope.CALC) { "Removes ${stack.first()} from stack" }
            stack.removeFirst()
        }

        for (res in r) {
            stack.addFirst(res)
        }
    }

    //to be used for rounding to zero for some selected functions
    private fun Double.cleanZero(): Double = if (abs(this) < EPSILON) 0.0 else this

    // Qualy Double equals
    private fun tol(x: Double, y: Double) = EPSILON * maxOf(1.0, abs(x), abs(y))

    private fun MutableIterator<Any>.nextDouble(): Double = when (val a = this.next()) {
        is Number -> a.toDouble()
        else -> throw ClassCastException()
    }

    private fun argList(arg: MutableIterator<Any>, noArgs: Int): List<String> {
        return buildList(noArgs) {
            repeat(noArgs) {
                val formatted = when (val a = arg.next()) {
                    is Double -> a.formatCompact(decimals, decimalSeparator)
                    else -> resolveLabel(a.toString())
                }
                add(formatted)
            }
        }.asReversed()
    }
}

