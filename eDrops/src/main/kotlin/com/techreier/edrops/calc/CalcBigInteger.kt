package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.basicOperators
import com.techreier.edrops.calc.Op.Companion.constants
import com.techreier.edrops.calc.Op.Companion.functions
import com.techreier.edrops.calc.Op.Companion.parenthesis
import com.techreier.edrops.calc.Op.Companion.variables
import com.techreier.edrops.exceptions.CalcException
import com.techreier.edrops.util.Trace.err
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode
import kotlin.collections.set
import kotlin.reflect.KClass
import kotlin.reflect.cast


class CalcBigInteger : Calc<BigInteger>() {
    override val type: KClass<BigInteger> = BigInteger::class
    override val vars: MutableMap<OpI, BigInteger> = mutableMapOf()

    init {
        if (type != BigInteger::class) {
            throw IllegalArgumentException("Feil parameter ${type.simpleName} , må være ${BigInteger::class}.")
        }
        val missing = operators.filter { it !in (functions + constants +basicOperators + variables + parenthesis) }
        require(missing.isEmpty()) {
            "Operators missing in operator lists: $missing"
        }
    }

    override  fun getFromStack(): BigInteger = stack.removeFirst() as BigInteger

    override fun value(value: Any): BigInteger = value as BigInteger

    override operator fun set(op: OpI, value: BigInteger) {
        vars[op] = value
    }

    override fun setAll(newVars: Map<OpI, BigInteger>) {
        vars.putAll(newVars)
    }

    override operator fun get(op: OpI): BigInteger {
        val variable = vars[op] ?: throw IllegalArgumentException("No variable ${op.abbrev}")
        return variable
    }

    override operator fun get(name: String): BigInteger {
        val op = vars.keys.find { it.abbrev == name }
            ?: throw IllegalArgumentException("No variable $name")
        return get(op)
    }

    override operator fun set(name: String, value: BigInteger) {
        val op = vars.keys.find { it.abbrev == name }
            ?: customVariables.find { it.abbrev == name }
            ?: VarOp(name).also { customVariables + it }
        set(op, value)
    }

    override fun bool(value: Any): Boolean = when (value) {
        is Boolean -> value
        is BigInteger -> value == BigInteger.ONE
        else -> throw ClassCastException("Cannot convert ${value::class.simpleName} to Boolean")
    }

    // TODO Too simple parsing
    override fun parseValue(input: String): BigInteger {
        try {
            return input.toBigInteger()
        } catch (_: NumberFormatException) {
            err { "$input : Error. Wrong BigInteger format. " }
            throw CalcException(BIG_INTEGER_FORMAT_ERROR, input)
        }
    }

    override fun enter(number: Number) {
        try {
            val b = when (number) {
                is BigInteger -> number
                is BigDecimal -> number.setScale(0, RoundingMode.HALF_EVEN).toBigInteger()
                is Double -> BigDecimal.valueOf(number)
                    .setScale(0, RoundingMode.HALF_EVEN).toBigInteger()
                else -> BigInteger.valueOf(number.toLong())
            }
            stack.addFirst(b)
        } catch (_: NumberFormatException) {
            throw CalcException(BIG_INTEGER_FORMAT_ERROR, number.toString())
        } finally {
            traceStack { number.toString() }
        }
    }

    override fun opr(operator: OpI, noArgs: Int) {
        val arg = stack.iterator()
        val r = arrayOfNulls<BigInteger>(2)
        var resultCount = 1

        val x: BigInteger
        val y: BigInteger

        when (operator) {
            Op.ADD -> {
                y = arg.next() as BigInteger
                x = arg.next() as BigInteger
                r[0] = x.add(y)
            }
            Op.SUBTRACT -> {
                y = arg.next() as BigInteger
                x = arg.next() as BigInteger
                r[0] = x.subtract(y)
            }
            Op.MULTIPLY -> {
                y = arg.next() as BigInteger
                x = arg.next() as BigInteger
                r[0] = x.multiply(y)
            }
            Op.DIVIDE -> {
                y = arg.next() as BigInteger
                x = arg.next() as BigInteger
                r[0] = x.divide(y)
            }
            Op.NEGATE -> {
                x = arg.next() as BigInteger
                r[0] = -x
            }

            Op.ABS -> {
                x = arg.next() as BigInteger
                r[0] = x.abs()
            }

            Op.TRUE -> {
                r[0] = BigInteger.ONE
            }

            Op.FALSE -> {
                r[0] = BigInteger.ZERO
            }

            Op.SIGN -> {
                val x = arg.next() as BigInteger
                r[0] = BigInteger.valueOf(x.signum().toLong())
            }

            Op.SQR -> {
                x = arg.next() as BigInteger
                r[0] = x.multiply(x)
            }

            Op.POW -> {
                y = arg.next() as BigInteger
                x = arg.next() as BigInteger
                r[0] = x.pow(y.intValueExact())
            }

            Op.POW10 -> {
                val x = arg.next() as BigInteger
                r[0] = BigInteger.TEN.pow(x.intValueExact())
            }

            Op.LOG10 -> {
                val x = arg.next() as BigInteger
                val logVal = if (x > BigInteger.ZERO) {
                    BigInteger.valueOf((x.toString().length - 1).toLong())
                } else {
                    BigInteger.ZERO
                }
                r[0] = logVal
            }

            Op.SUMOF -> {
                var sum = BigInteger.ZERO
               repeat (noArgs) {
                    val x = arg.next() as BigInteger
                    sum = sum.add(x)
                }
                r[0] = sum
            }

            Op.MAX -> {
                var maximum = arg.next() as BigInteger
                repeat(noArgs - 1) {
                    maximum = maximum.max(arg.next() as BigInteger )
                }
                r[0] = maximum
            }

            Op.MIN -> {
                var minimum = arg.next() as BigInteger
                repeat(noArgs - 1) {
                    minimum = minimum.min(arg.next() as BigInteger )
                }
                r[0] = minimum
            }

            Op.REMOVE -> {
                resultCount = 0
            }
            Op.YX -> {
                r[0] = arg.next() as BigInteger
                r[1] = arg.next() as BigInteger
                resultCount = 2
            }
            in variables, in customVariables -> {
                val variable = vars[operator]
                variable ?: throw (CalcException(UNKNOWN_VARIABLE, operator.abbrev))
                r[0] = variable
            }
            else -> {
                err { "Implementation of ${operator.abbrev} forgotten for ${type.simpleName}" }
                resultCount = 0
            }
        }

        repeat (noArgs) {
            stack.removeFirst()
        }

        for (i in 0 until resultCount) {
            stack.addFirst(type.cast(r[i]!!))
        }
    }
}