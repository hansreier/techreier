package com.techreier.edrops.exceptions

import com.techreier.edrops.calc.ParseError

open class BlogException(msg: String, val key: String) : Exception(msg)

class BlogNotFoundException(msg: String) : BlogException(msg, "blogNotFound")

class PostNotFoundException(msg: String) : BlogException(msg, "postNotFound")

class TopicNotFoundException(msg: String) : BlogException(msg, "topicNotFound")

class DuplicateBlogException(msg: String) : BlogException(msg, "blogDuplicate")

class StateNotFoundException(msg: String) :BlogException(msg, "stateNotFound")

class NotAuthorizedException(msg: String) : BlogException(msg, "notAuthorized")

class ParentBlogException(msg: String) : Exception(msg)

class ParseException(msg: String, val parseError: ParseError) : Exception("$msg [Error type: $parseError]")

class VariableException(msg: String, val variable: String) : Exception(msg)

class CalcException(val key: String, val oper: String, val detailMessage: String? = null, var errorIndicator: String? = null) :
    Exception("$key for $oper ${detailMessage?.let {": $it"} ?: "" }")