package com.techreier.edrops.calc

data class CustomFunction(
    override val abbrev: String,
    override val noArgs: Int,
    override val noResults: Int = 1,
    val expr: Expr<*>,
    val calc: Calc<*>) : OpI {
    override var prior: Int = PRIOR_DEFAULT
    override val unit: String = ""
    override fun isFunction(): Boolean = true

    override fun toString(): String =
        "CustomFunction(abbrev=$abbrev, noArgs=$noArgs, exprStr=${expr.expr})"
}
