package com.techreier.edrops.calc

const val MAX_EXPRESSION_DEPTH = 100
const val MAX_CALC_DEPTH = 30
const val MAX_TOKENS = 1000
const val MAX_TEXT_VAR_SIZE = 40
const val MAX_PRINT_COLUMN_SIZE = 10
const val OPERATOR_TEXT_LOG_SIZE = 8
const val EPSILON = 1e-12
const val TRUE = 1.0
const val FALSE = 0.0
const val COMMENT_PREFIX = "//"
const val MAX_CALC_ITERATIONS = 100000
const val MAX_CUSTOM_VARIABLES = 50
const val MAX_CUSTOM_FUNCTIONS = 20
const val MAX_CALC_INPUT_SIZE = 50000
const val MAX_LEFT_LENGTH = 40
// Parsing errors
const val TOO_MANY_VARIABLES ="TooManyVariables"
const val TOO_MANY_FUNCTIONS ="TooManyFunctions"
const val USED_SYMBOL = "UsedSymbol"
const val UNIT_ALREADY_DEFINED = "UnitAlreadyDefined"
const val ILLEGAL_VARIABLE_NAME = "IllegalVariableName"
const val ILLEGAL_FUNCTION_NAME = "IllegalFunctionName"
const val ILLEGAL_LEFT_LENGTH = "IllegalLeftLength"
const val MISSING_OPERATOR = "MissingOperator"
const val UNPARSEABLE = "Unparseable"
const val UNCLOSED_TEXT = "UnclosedText"
const val TEXTARG_SIZE_EXCEEDED = "TextArgSizeExceeded"
const val EMPTY_PARENTHESIS = "EmptyParenthesis"
const val MISPLACED_PARENTHESIS = "MisplacedParenthesis"
const val MISSING_PARENTHESIS = "MissingParenthesis"
const val MISSING_ARGUMENTS ="MissingArguments"
const val PARENTHESIS_MESS = "ParenthesisMess"
const val TOO_MANY_LEFT_PARENTHESIS = "TooManyLeftParenthesis"
const val WRONG_ARGUMENT_COUNT = "WrongArgumentCount"
const val TOO_MANY_RIGHT_PARENTHESIS = "TooManyRightParenthesis"
const val MISPLACED_OPERATOR = "MisplacedOperator"
const val MISPLACED_COMMAND = "MisplacedCommand"
const val OPERATOR_MISMATCH = "OperatorMismatch"
const val MISPLACED_SEPARATOR = "MisplacedSeparator"
const val MISSING_OPERAND = "MissingOperand"
const val CONSECUTIVE_FUNCTIONS = "ConsecutiveFunctions"
const val CONSECUTIVE_NEGATE = "ConsecutiveNegate"
const val CONSECUTIVE_UNARY = "ConsecutiveUnary"
const val SEPARATOR_NOT_IN_FUNCTION = "SeparatorNotInFunction"
const val EXPRESSION_DEPTH_EXCEEDED = "ExpressionDepthExceeded"
const val CALC_DEPTH_EXCEEDED = "CalcDepthExceeded"
const val MAX_TOKENS_EXCEEDED = "MaxTokensExceeded"
const val DUPLICATE_ELSE ="DuplicateElse"
const val NO_IF ="NoIf"
const val ELSEIF_WITHOUT_IF = "ElseifWithoutIf"
const val ELSEIF_AFTER_ELSE="ElseifAfterElse"
const val MISSING_ENDIF="MissingEndif"
const val MISSING_UNTIL="MissingUntil"

// Calculation errors
const val CALCULATION_ERROR = "CalculationError"
const val TOO_FEW_ARGUMENTS = "TooFewArguments"
const val TOO_MANY_ARGUMENTS = "TooManyArguments"
const val INVALID_ARGUMENT = "InvalidArguments"
const val INVALID_RESULT = "InvalidResult"
const val NO_RESULT ="NoResult"
const val MULTIPLE_RESULTS = "MultipleResults"
const val UNKNOWN_VARIABLE = "UnknownVariable"
const val DOUBLE_FORMAT_ERROR = "DoubleFormatError"
const val BIG_INTEGER_FORMAT_ERROR = "BigIntegerFormatError"
const val BIG_DECIMAL_FORMAT_ERROR = "BigDecimalFormatError"
const val UNKNOWN_OPERATOR = "UnknownOperator"
const val NO_REPEAT = "NoRepeat"
const val MAX_ITERATIONS_EXCEEDED = "MaxIterationsExceeded"
const val TOO_MANY_COLUMNS ="TooManyColumns"
const val DECIMAL_RANGE="DecimalRange"

// Fake other variable types in presentation
const val PRIOR_BOOLEAN = -1
const val PRIOR_INTEGER = -2
const val PRIOR_IGNORE_PARSE = -10
const val PRIOR_FUNCTION = 2
const val PRIOR_DEFAULT = 2

//Symbols that are interpreted as ordinary letters (used for variables primarely)
val PSEUDO_LETTERS = charArrayOf('_', '?','[',']', '@')
