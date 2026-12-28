package com.techreier.edrops.calc

data class VarOp(
    override val abbrev: String,
    override val noArgs: Int = 0,
    override val noResults: Int = 1,
    override val unit: String =""
) : OpI { //Prior moved out of constructor due to equals and hash code, and compare..
    override var prior: Int = PRIOR_DEFAULT
    override fun isSymbol(): Boolean = true
    override fun isVariable(): Boolean = true
    override fun isOperator(): Boolean = false
    override fun isFunction(): Boolean = false
    override fun isConstant(): Boolean = false
}
