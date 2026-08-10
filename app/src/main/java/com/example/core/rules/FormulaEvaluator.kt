package com.example.core.rules

class UnsupportedExpressionException(message: String) : RuntimeException(message)

class FormulaEvaluator {
    
    fun isSupported(expr: ValueExpr): Boolean {
        return when (expr) {
            is ValueExpr.Constant,
            is ValueExpr.Variable,
            is ValueExpr.Parameter -> true
            is ValueExpr.Add -> isSupported(expr.left) && isSupported(expr.right)
            is ValueExpr.Subtract -> isSupported(expr.left) && isSupported(expr.right)
            is ValueExpr.Multiply -> isSupported(expr.left) && isSupported(expr.right)
            is ValueExpr.Divide -> isSupported(expr.left) && isSupported(expr.right)
            is ValueExpr.Power -> isSupported(expr.base) && isSupported(expr.exponent)
            is ValueExpr.Negate -> isSupported(expr.expr)
            is ValueExpr.Min -> expr.exprs.all { isSupported(it) }
            is ValueExpr.Max -> expr.exprs.all { isSupported(it) }
            is ValueExpr.Clamp -> isSupported(expr.expr) && isSupported(expr.min) && isSupported(expr.max)
            is ValueExpr.Abs -> isSupported(expr.expr)
            is ValueExpr.Floor -> isSupported(expr.expr)
            is ValueExpr.Ceil -> isSupported(expr.expr)
            is ValueExpr.Round -> isSupported(expr.expr)
            is ValueExpr.Piecewise -> expr.cases.all { isSupportedCondition(it.first) && isSupported(it.second) } && isSupported(expr.defaultExpr)
            is ValueExpr.Conditional -> isSupportedCondition(expr.condition) && isSupported(expr.trueExpr) && isSupported(expr.falseExpr)
            
            // Unsupported Operations
            is ValueExpr.Lookup,
            is ValueExpr.Sum,
            is ValueExpr.Product,
            is ValueExpr.Count,
            is ValueExpr.DurationRemaining,
            is ValueExpr.StackCount,
            is ValueExpr.ExpectedValue,
            is ValueExpr.Interpolate,
            is ValueExpr.CustomVerifiedFunction -> false
        }
    }
    
    fun isSupportedCondition(cond: ConditionExpr): Boolean {
        return when (cond) {
            is ConditionExpr.True,
            is ConditionExpr.False -> true
            is ConditionExpr.And -> cond.conditions.all { isSupportedCondition(it) }
            is ConditionExpr.Or -> cond.conditions.all { isSupportedCondition(it) }
            is ConditionExpr.Not -> isSupportedCondition(cond.condition)
            is ConditionExpr.Compare -> isSupported(cond.left) && isSupported(cond.right)
            
            // State-based and context queries are not fully supported in the pure evaluator yet
            else -> false
        }
    }
    
    fun evaluate(expr: ValueExpr, env: Map<String, Double>): Double {
        return when (expr) {
            is ValueExpr.Constant -> expr.value
            is ValueExpr.Variable -> env[expr.name] ?: throw IllegalArgumentException("Missing variable: \${expr.name}")
            is ValueExpr.Parameter -> env[expr.name] ?: throw IllegalArgumentException("Missing parameter: \${expr.name}")
            is ValueExpr.Add -> evaluate(expr.left, env) + evaluate(expr.right, env)
            is ValueExpr.Subtract -> evaluate(expr.left, env) - evaluate(expr.right, env)
            is ValueExpr.Multiply -> evaluate(expr.left, env) * evaluate(expr.right, env)
            is ValueExpr.Divide -> {
                val rightVal = evaluate(expr.right, env)
                if (rightVal == 0.0) throw ArithmeticException("Division by zero")
                evaluate(expr.left, env) / rightVal
            }
            is ValueExpr.Power -> Math.pow(evaluate(expr.base, env), evaluate(expr.exponent, env))
            is ValueExpr.Negate -> -evaluate(expr.expr, env)
            is ValueExpr.Min -> expr.exprs.minOf { evaluate(it, env) }
            is ValueExpr.Max -> expr.exprs.maxOf { evaluate(it, env) }
            is ValueExpr.Clamp -> {
                val v = evaluate(expr.expr, env)
                val min = evaluate(expr.min, env)
                val max = evaluate(expr.max, env)
                v.coerceIn(min, max)
            }
            is ValueExpr.Abs -> Math.abs(evaluate(expr.expr, env))
            is ValueExpr.Floor -> Math.floor(evaluate(expr.expr, env))
            is ValueExpr.Ceil -> Math.ceil(evaluate(expr.expr, env))
            is ValueExpr.Round -> Math.round(evaluate(expr.expr, env)).toDouble()
            is ValueExpr.Lookup -> throw UnsupportedExpressionException("Lookup not implemented in mock evaluator")
            is ValueExpr.Piecewise -> {
                for (case in expr.cases) {
                    if (evaluateCondition(case.first, env)) {
                        return evaluate(case.second, env)
                    }
                }
                evaluate(expr.defaultExpr, env)
            }
            is ValueExpr.Conditional -> {
                if (evaluateCondition(expr.condition, env)) {
                    evaluate(expr.trueExpr, env)
                } else {
                    evaluate(expr.falseExpr, env)
                }
            }
            is ValueExpr.Sum -> throw UnsupportedExpressionException("List operations not implemented")
            is ValueExpr.Product -> throw UnsupportedExpressionException("List operations not implemented")
            is ValueExpr.Count -> throw UnsupportedExpressionException("List operations not implemented")
            is ValueExpr.DurationRemaining -> throw UnsupportedExpressionException("Contextual operations not implemented")
            is ValueExpr.StackCount -> throw UnsupportedExpressionException("Contextual operations not implemented")
            is ValueExpr.ExpectedValue -> throw UnsupportedExpressionException("Probabilistic operations not implemented")
            is ValueExpr.Interpolate -> throw UnsupportedExpressionException("Interpolation not implemented")
            is ValueExpr.CustomVerifiedFunction -> throw UnsupportedExpressionException("Custom functions not implemented")
        }
    }

    fun evaluateCondition(cond: ConditionExpr, env: Map<String, Double>): Boolean {
        return when (cond) {
            is ConditionExpr.True -> true
            is ConditionExpr.False -> false
            is ConditionExpr.And -> cond.conditions.all { evaluateCondition(it, env) }
            is ConditionExpr.Or -> cond.conditions.any { evaluateCondition(it, env) }
            is ConditionExpr.Not -> !evaluateCondition(cond.condition, env)
            is ConditionExpr.Compare -> {
                val leftVal = evaluate(cond.left, env)
                val rightVal = evaluate(cond.right, env)
                when (cond.operator) {
                    CompareOp.EQ -> leftVal == rightVal
                    CompareOp.NE -> leftVal != rightVal
                    CompareOp.LT -> leftVal < rightVal
                    CompareOp.LTE -> leftVal <= rightVal
                    CompareOp.GT -> leftVal > rightVal
                    CompareOp.GTE -> leftVal >= rightVal
                }
            }
            // State-based queries omitted from this pure mock
            else -> throw UnsupportedExpressionException("Complex condition not implemented in mock evaluator")
        }
    }
}
