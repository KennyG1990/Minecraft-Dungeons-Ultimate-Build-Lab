package com.example.core.rules

import com.example.core.normalizer.EvidenceRef
import com.example.core.schema.ExactItemRoll
import org.junit.Assert.assertEquals
import org.junit.Test

class LegalityEngineTest {

    @Test
    fun testValidItemRoll() {
        val evaluator = FormulaEvaluator()
        val legalityEngine = LegalityEngine(evaluator)
        
        val itemRoll = ExactItemRoll(
            itemDefinitionId = "weapon1",
            power = 100,
            rarity = "COMMON",
            gilded = false,
            gildedEnchantment = null,
            normalSlots = emptyList(),
            intrinsicProperties = emptyList(),
            sourceContext = null,
            legalityResult = null
        )

        // Empty rules -> should be VALID
        val result = legalityEngine.validateItemRoll(itemRoll, emptyList())
        assertEquals(LegalityStatus.VALID, result.status)
        assertEquals(0, result.violations.size)
    }
    
    @Test
    fun testPowerConstraintViolation() {
        val evaluator = FormulaEvaluator()
        val legalityEngine = LegalityEngine(evaluator)
        
        val itemRoll = ExactItemRoll(
            itemDefinitionId = "weapon1",
            power = 500, // Impossibly high power
            rarity = "COMMON",
            gilded = false,
            gildedEnchantment = null,
            normalSlots = emptyList(),
            intrinsicProperties = emptyList(),
            sourceContext = null,
            legalityResult = null
        )

        // Rule: if power > 251, it's an error
        val rule = LegalityRule(
            id = "rule1",
            scope = RuleScope.ITEM_ROLL,
            condition = ConditionExpr.Compare(
                ValueExpr.Variable("item.power"),
                CompareOp.GT,
                ValueExpr.Constant(251.0)
            ),
            violationCode = "POWER_CAP_EXCEEDED",
            severity = RuleSeverity.ERROR,
            userMessageTemplate = "Power level {item.power} exceeds the maximum legitimate power of 251.",
            evidence = emptyList(),
            confidence = "high"
        )

        val result = legalityEngine.validateItemRoll(itemRoll, listOf(rule))
        assertEquals(LegalityStatus.INVALID, result.status)
        assertEquals(1, result.violations.size)
        assertEquals("[POWER_CAP_EXCEEDED] Power level 500 exceeds the maximum legitimate power of 251.", result.violations[0])
    }
}
