package com.example.core.rules

import org.junit.Assert.assertEquals
import org.junit.Test

class FormulaEvaluatorTest {

    @Test
    fun testSimpleArithmetic() {
        val evaluator = FormulaEvaluator()
        val env = mapOf("event.damage" to 100.0, "bonus_fraction" to 0.5)

        // Formula: event.damage * (1 + bonus_fraction)
        val formulaAst = ValueExpr.Multiply(
            ValueExpr.Variable("event.damage"),
            ValueExpr.Add(
                ValueExpr.Constant(1.0),
                ValueExpr.Parameter("bonus_fraction")
            )
        )

        val result = evaluator.evaluate(formulaAst, env)
        assertEquals(150.0, result, 0.001)
    }

    @Test
    fun testConditionals() {
        val evaluator = FormulaEvaluator()
        val env = mapOf("target.health_fraction" to 0.25)

        // Formula: if (target.health_fraction < 0.5) 200 else 100
        val formulaAst = ValueExpr.Conditional(
            ConditionExpr.Compare(
                ValueExpr.Variable("target.health_fraction"),
                CompareOp.LT,
                ValueExpr.Constant(0.5)
            ),
            ValueExpr.Constant(200.0),
            ValueExpr.Constant(100.0)
        )

        val result = evaluator.evaluate(formulaAst, env)
        assertEquals(200.0, result, 0.001)
    }
}
