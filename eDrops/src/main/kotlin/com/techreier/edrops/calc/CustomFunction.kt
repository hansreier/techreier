package com.techreier.edrops.calc

import com.techreier.edrops.calc.Op.Companion.DEFAULT_LEVEL

data class CustomFunction( //TODO ReierAsk
    override val abbrev: String,
    override val noArgs: Int,
    override val noResults: Int = 1,
    override var prior: Int = DEFAULT_LEVEL
) : OpI {
    override fun isFunction(): Boolean = true
}

data class CustomFunction2(
    override val abbrev: String,
    val params: List<OpI>,
    val rpn: List<OpI> // eller samme token-type som CalcDouble allerede itererer over
) : OpI {
    override val noArgs: Int get() = params.size
    override val noResults: Int = 1
    override var prior: Int = 0
    override fun isFunction(): Boolean = true
}