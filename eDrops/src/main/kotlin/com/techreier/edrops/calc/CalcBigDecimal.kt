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
import java.math.MathContext
import java.math.RoundingMode
import kotlin.reflect.KClass
import kotlin.reflect.cast


class CalcBigDecimal : Calc<BigDecimal>() {
    override val type: KClass<BigDecimal> = BigDecimal::class
    override val vars: MutableMap<OpI, BigDecimal> = mutableMapOf()

    var scale: Int = 20

    init {
        if (type != BigDecimal::class) {
            throw IllegalArgumentException("Feil parameter ${type.simpleName} , må være ${BigDecimal::class}.")
        }
        val missing = operators.filter { it !in (functions + constants +basicOperators + variables + parenthesis) }
        require(missing.isEmpty()) {
            "Operators missing in operator lists: $missing"
        }
    }

    override  fun getFromStack(): BigDecimal = stack.removeFirst() as BigDecimal

    override fun value(value: Any): BigDecimal = value as BigDecimal

    override operator fun set(op: OpI, value: BigDecimal) {
        vars[op] = value
    }

    override fun setAll(newVars: Map<OpI, BigDecimal>) {
        vars.putAll(newVars)
    }

    override operator fun get(op: OpI): BigDecimal {
        val variable = vars[op] ?: throw IllegalArgumentException("No variable ${op.abbrev}")
        return variable
    }

    override operator fun get(name: String): BigDecimal {
        val op = vars.keys.find { it.abbrev == name }
            ?: throw IllegalArgumentException("No variable $name")
        return get(op)
    }

    override operator fun set(name: String, value: BigDecimal) {
        val op = vars.keys.find { it.abbrev == name }
            ?: customVariables.find { it.abbrev == name }
            ?: VarOp(name).also { customVariables + it }
        set(op, value)
    }

    override fun bool(value: Any): Boolean = when (value) {
        is Boolean -> value
        is BigDecimal -> value.compareTo(BigDecimal.ONE) == 0
        else -> throw ClassCastException("Cannot convert ${value::class.simpleName} to Boolean")
    }


    //TODO Too simple parsing
    override fun parseValue(input: String): BigDecimal {
        try {
            return input.toBigDecimal()
        } catch (_: NumberFormatException) {
            err { "$input : Error. Wrong BigDecimal format. " }
            throw CalcException(BIG_DECIMAL_FORMAT_ERROR, input)
        }
    }

    override fun enter(number: Number) {
        try {
            val b = when (number) {
                is BigDecimal -> number
                is BigInteger -> BigDecimal(number)
                else -> BigDecimal(number.toString())
            }
            stack.addFirst(b)
        } catch (_: NumberFormatException) {
            throw CalcException(BIG_DECIMAL_FORMAT_ERROR, number.toString())
        } finally {
            traceStack { number.toString() }
        }
    }


    override fun opr(operator: OpI, noArgs: Int) {
        val arg = stack.iterator()
        val x: BigDecimal
        val y: BigDecimal
        val r = arrayOfNulls<BigDecimal>(2)
        var resultCount = 1

        when (operator) {
            Op.ADD -> {
                y = arg.next() as BigDecimal
                x = arg.next() as BigDecimal
                r[0] = x.add(y)
            }

            Op.SUBTRACT -> {
                y = arg.next() as BigDecimal
                x = arg.next() as BigDecimal
                r[0] = x.subtract(y)
            }

            Op.MULTIPLY -> {
                y = arg.next() as BigDecimal
                x = arg.next() as BigDecimal
                r[0] = x.multiply(y)
            }

            Op.DIVIDE -> {
                y = arg.next() as BigDecimal
                x = arg.next() as BigDecimal
                r[0] = x.divide(y, scale, RoundingMode.HALF_UP)
            }

            Op.NEGATE -> {
                x = arg.next() as BigDecimal
                r[0] = -x
            }

            Op.ABS -> {
                x = arg.next() as BigDecimal
                r[0] = x.abs()
            }

            Op.SIGN -> {
                x = arg.next() as BigDecimal
                r[0] = BigDecimal.valueOf(x.signum().toLong())
            }

            Op.SQR -> {
                val x = arg.next() as BigDecimal
                r[0] = x * x
            }

            Op.SQRT -> {
                val x = arg.next() as BigDecimal
                r[0] = x.sqrt(MathContext.DECIMAL128) //TODO verify DECIMAL120
            }

            Op.POW -> {
                val y = arg.next() as BigDecimal
                val x = arg.next() as BigDecimal
                val rd: BigDecimal
                val yInt = y.toInt()

                if (yInt >= 0) {
                    rd = x.pow(yInt)
                } else {
                    val aa = x.pow(-yInt)
                    rd = BigDecimal.ONE.divide(aa, scale, RoundingMode.HALF_UP)
                }
                val rm = y.remainder(BigDecimal.ONE)
                val finalRd = if (rm.compareTo(BigDecimal.ZERO) != 0) {
                    rd.multiply(BigDecimal.valueOf(Math.pow(x.toDouble(), rm.toDouble())))
                } else {
                    rd
                }
                r[0] = finalRd
            }

            Op.POW10 -> {
                val x = arg.next() as BigDecimal
                val exp = x.toInt() // Forventer heltallseksponent for 10^

                val result = if (exp >= 0) {
                    BigDecimal.ONE.movePointRight(exp)
                } else {
                    BigDecimal.ONE.movePointLeft(-exp)
                }

                r[0] = result
            }

            Op.LOG10 -> {
                val x = arg.next() as BigDecimal
                val logResult = Math.log10(x.toDouble())
                r[0] = BigDecimal.valueOf(logResult)
            }

            Op.SUMOF -> {
                var sum = BigDecimal.ZERO
                repeat(noArgs) {
                    val x = arg.next() as BigDecimal
                    sum = sum.add(x)
                }
                r[0] = sum
            }

            Op.MAX -> {
                var maximum = arg.next() as BigDecimal
                repeat(noArgs - 1) {
                    maximum = maximum.max(arg.next() as BigDecimal )
                }
                r[0] = maximum
            }

            Op.MIN -> {
                var minimum = arg.next() as BigDecimal
                repeat(noArgs - 1) {
                    minimum = minimum.min(arg.next() as BigDecimal)
                }
                r[0] = minimum
            }

            Op.TRUE -> {
                r[0] = BigDecimal.ONE
            }

            Op.FALSE -> {
                r[0] = BigDecimal.ZERO
            }

            Op.REMOVE -> {
                resultCount = 0
            }
            Op.YX -> {
                r[0] = arg.next() as BigDecimal
                r[1] = arg.next() as BigDecimal
                resultCount = 2
            }

            in variables, in customVariables -> {
                val variable = vars[operator]
                variable ?: throw (CalcException(UNKNOWN_VARIABLE, operator.abbrev))
                r[0] = variable
            }

            else -> {
                err { "Implementation of ${operator.abbrev} forgotten for ${type.simpleName}." }
                resultCount = 0
            }
        }

        repeat(noArgs) {
            stack.removeFirst()
        }

        for (i in 0 until resultCount) {
            stack.addFirst(type.cast(r[i]!!))
        }
    }
}