package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.DEFAULT_LEVEL

data class CustomFunction( //TODO ReierAsk
    override val abbrev: String,
    override val noArgs: Int,
    override val noResults: Int = 1,
    val funcExpr: String,
    val calc: Calc<*>

) : OpI {
    override var prior: Int = DEFAULT_LEVEL
    override fun isFunction(): Boolean = true
    val expr = Expr(calc, funcExpr)
}
