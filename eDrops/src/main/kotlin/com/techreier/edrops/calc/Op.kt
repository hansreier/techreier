package com.techreier.edrops.calc

import com.techreier.edrops.calc.utils.isPseudoLetter
import com.techreier.edrops.calc.utils.isPseudoLetterOrDigit
import com.techreier.edrops.util.Scope
import com.techreier.edrops.util.Trace.err

/*
 * Operator parameters:
 *
 * abbreviation, number of arguments, number of results, priority (0/omitted = highest)
 *
 * Special values:
 * number of arguments = -n    :from -n to stack size
 *                     = -1000 : stack size (including zero)
 * priority = - 1 (not to be used in expressions by the parser
 */
enum class Op(
    override val abbrev: String,
    override val noArgs: Int,
    override val noResults: Int,
    override var prior: Int,
    override val unit: String = ""
) : OpI {
    GT(">", 2, 1, 6),
    LT("<", 2, 1, 6),
    GTE(">=", 2, 1, 6),
    LTE("<=", 2, 1, 6),
    EQ("==", 2, 1, 6),
    NEQ("!=", 2, 1, 6),
    ADD("+", 2, 1, 5),
    NOT("!", 1, 1, 7),
    AND("&&", 2, 1, 8),
    OR("||", 2, 1, 9),
    SUBTRACT("-", 2, 1, 5),
    MULTIPLY("*", 2, 1, 4),
    DIVIDE("/", 2, 1, 4),
    POW("^", 2, 1, 3),
    MODULO("%", 2, 1, 4),
    SEPARATOR(";", 2, 2, 10),
    ABS("abs", 1, 1 ),
    MAX("max", -1, 1),
    MIN("min", -1, 1),
    CYCLE("cycle",2,1),
    SELECT("select", 3 ,1),
    SIGN("sign", 1, 1 ),
    SQR("sqr", 1, 1 ),
    SQRT("sqrt", 1, 1 ),
    SUMOF("sumof", -1, 1),
    SIN("sin", 1, 1),
    COS("cos", 1, 1),
    TAN("tan", 1, 1),
    ASIN("asin", 1, 1),
    ACOS("acos", 1, 1),
    ATAN("atan", 1, 1),
    RAD("rad", 1, 1),
    DEG("deg", 1, 1),
    NEGATE("negate", 1, 1),
    RADIANS("radians", 0, 1, PRIOR_BOOLEAN),
    DEGREES("degrees", 0, 0, PRIOR_IGNORE_PARSE),
    EX("exp", 1, 1),
    LN("ln", 1, 1),
    LOG2("log2", 1, 1),
    LOG10("log10", 1, 1),
    POW10("pow10", 1, 1 ),
    HYP("hyp", 2, 1),
    GYP("gyp", 2, 1),
    EULER("euler", 0, 1),
    C0( "c0",0,1, PRIOR_FUNCTION,"m/s"),
    PI("pi", 0, 1),
    G("g", 0, 1, PRIOR_FUNCTION, "m/s^2"),
    FALSE("false",   0,  1),
    TRUE("true",  0,  1),
    YX("yx", 2, 2, PRIOR_IGNORE_PARSE),
    RANDOM("random", 0, 1),
    TIME("time", 0, 1, PRIOR_FUNCTION, "s"),
    REMOVE("remove", 1, 0, PRIOR_IGNORE_PARSE),
    DUMMY("dummy", 1, 0, PRIOR_IGNORE_PARSE),
    REPEAT("repeat",0,1, PRIOR_BOOLEAN),
    UNTIL("until", 1,1, PRIOR_BOOLEAN),
    IF("if", 1,1, PRIOR_BOOLEAN),
    ELSEIF("elseif", 1,1, PRIOR_BOOLEAN),
    ELSE("else", 0,1, PRIOR_BOOLEAN),
    ENDIF("endif", 0,1, PRIOR_BOOLEAN),
    BREAK("break",0,1, PRIOR_BOOLEAN),
    PRINT("print", -1, 1, PRIOR_BOOLEAN),
    LOG("log", -1, 1, PRIOR_BOOLEAN),
    LOGLINE("logline", -1, 1, PRIOR_BOOLEAN),
    LOGSEPARATOR("logseparator", -1, 1, PRIOR_BOOLEAN),
    DECIMALS("decimals",1,1, PRIOR_BOOLEAN),
    RES("res", 0, 1),
    LEFTP("(", -1, 1, 1),
    RIGHTP(")", -1, 1, 1);

    constructor(abbrev: String, noArgs: Int, noResults: Int) : this(abbrev, noArgs, noResults, PRIOR_FUNCTION)

    fun noArgs(): Int = noArgs
    fun noResults(): Int = noResults

    override fun isOperator(): Boolean = basicOperators.contains(this)
    override fun isParenthesis(): Boolean = parenthesis.contains(this)
    override fun isConstant(): Boolean = constants.contains(this)
    override fun isVariable(): Boolean = variables.contains(this)
    override fun isSymbol(): Boolean = symbols.contains(this)
    override fun isFunction(): Boolean = functions.contains(this)
    override fun isControl(): Boolean = controls.contains(this)

    fun valid(set: Set<Op>): Boolean = set.contains(this)

    companion object {
        val basicOperators = setOf(ADD, SUBTRACT, MULTIPLY, DIVIDE, MODULO, POW, SEPARATOR, GT, LT, GTE, LTE, EQ, NEQ, AND, OR)
        val unaryOperators = setOf(NEGATE, NOT)
        val parenthesis = setOf(LEFTP, RIGHTP)
        val variables = setOf(G, RES, RADIANS)
        val booleanOperators = setOf(GT, LT, GTE, LTE, EQ, NEQ, NOT, AND, OR, TRUE, FALSE, UNTIL, REPEAT, PRINT, LOG, LOGLINE) //not unique list
        val constants = setOf(PI, EULER, C0, TRUE, FALSE, RANDOM, TIME, REPEAT, ENDIF, ELSE, BREAK) // Functions without arguments is considered as a quasi-constant
        val controls = setOf(REPEAT, PRINT,  LOG, LOGLINE, LOGSEPARATOR, UNTIL, IF, ELSE, ELSEIF, ENDIF, BREAK, DECIMALS)
        val symbols = variables + constants
        val functions = setOf(SIN, COS, TAN, ASIN, ACOS, ATAN, SQR, SQRT, DEG, EX, LN, LOG10, LOG2,
            POW10, HYP, GYP, RAD, ABS, SIGN, SUMOF, MAX, MIN, SELECT, UNTIL, IF, ELSEIF, PRINT,
            LOG, LOGLINE, LOGSEPARATOR, DECIMALS, CYCLE
        ) + unaryOperators

        fun operator(abbrev: String): Op? {
            for (o in entries) {
                if (o.abbrev == abbrev.trim().lowercase()) {
                    return o
                }
            }
            return null
        }

        // Return operator based on abbreviation and set of operators
        fun operator(abbrev: String, set: Set<Op>): Op? {
            for (o in set) {
                if (o.abbrev == abbrev.trim().lowercase()) {
                    return o
                }
            }
            return null
        }

        // Return operator in text at expression position. Function used only in preparsing
        // At the moment separator is the only exception to rule (Removed before calculation)
        // TODO ReierAsk Only one return argument allowed. Any usecase for more?
        // TODO Evaluate if error object should be returned and not null, for more precise error message to end user
        fun operator(text: String, pos: Int, set: Set<OpI>): OpMatch {
            val textVar = text.substring(pos).lowercase()
            if (textVar.isNotEmpty()) {
                val validOps = set.filter { (it.prior != PRIOR_IGNORE_PARSE && it.noResults == 1) || it == SEPARATOR }

                val isWord = textVar[0].isPseudoLetter()
                val match = if (isWord) {
                    val word = textVar.takeWhile { it.isPseudoLetterOrDigit() }
                    validOps.find { it.abbrev == word }
                } else {
                    validOps
                        .filter { textVar.startsWith(it.abbrev) }
                        .maxByOrNull { it.abbrev.length }
                }

                if (match != null) return OpMatch(op = match)

                var error = UNPARSEABLE
                var operator: String? = null
                if (!isWord) {
                    error = UNKNOWN_OPERATOR
                    operator = textVar[0].toString()
                }

                err(Scope.PARSE) { "$error $operator" }
                return OpMatch(error = error , operator = operator)
            }
            err(Scope.PARSE) { UNPARSEABLE }
            return OpMatch(error = UNPARSEABLE)
        }

        fun toString(set: Set<Op>): String {
            val allOp = StringBuilder()
            for (o in set) {
                allOp.append(o.abbrev).append(" ")
            }
            return allOp.toString()
        }
    }
}

data class OpMatch(val op: OpI? = null, val error: String? = null, val operator: String? = null)