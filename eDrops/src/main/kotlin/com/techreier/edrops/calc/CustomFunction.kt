package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.DEFAULT_LEVEL

data class CustomFunction(
    override val abbrev: String,
    override val noArgs: Int,
    override val noResults: Int = 1,
    val expr: Expr<*>,
    val calc: Calc<*>

) : OpI {
    override var prior: Int = DEFAULT_LEVEL
    override fun isFunction(): Boolean = true
  //  val expr = Expr(calc, exprStr) //TODO ReierAsk probable this is created elsewhere

    override fun toString(): String =
        "CustomFunction(abbrev=$abbrev, noArgs=$noArgs, exprStr=$expr.exprStr)"
}
