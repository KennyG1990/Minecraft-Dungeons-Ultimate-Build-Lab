package com.example.core.simulator

import com.example.core.rules.*
import com.example.core.schema.*
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class VerticalSliceSimulatorTest {

    @Test
    fun testVerticalSlice() {
        val env = mutableMapOf<String, Double>()
        
        // 1. One weapon family
        // Power curve mock - at power 100, base damage is 500
        env["item.power"] = 100.0
        val baseDamageExpr = ValueExpr.Multiply(ValueExpr.Variable("item.power"), ValueExpr.Constant(5.0))
        
        val attackSequence = AttackSequence(
            id = "seq1",
            steps = listOf(
                AttackStep(
                    stepIndex = 1,
                    windupSeconds = 0.2,
                    hitTimeSeconds = 0.1,
                    recoverySeconds = 0.2,
                    damageMultiplierExpression = ValueExpr.Constant(1.0),
                    hitCount = 1,
                    areaShapeRef = null,
                    reachExpression = ValueExpr.Constant(2.0),
                    knockbackExpression = ValueExpr.Constant(1.0),
                    emittedEventTags = emptyList(),
                    isComboFinisher = false,
                    condition = null,
                    evidence = emptyList()
                ),
                AttackStep(
                    stepIndex = 2,
                    windupSeconds = 0.3,
                    hitTimeSeconds = 0.1,
                    recoverySeconds = 0.4,
                    damageMultiplierExpression = ValueExpr.Constant(1.5),
                    hitCount = 1,
                    areaShapeRef = null,
                    reachExpression = ValueExpr.Constant(2.5),
                    knockbackExpression = ValueExpr.Constant(2.0),
                    emittedEventTags = emptyList(),
                    isComboFinisher = true,
                    condition = null,
                    evidence = emptyList()
                )
            ),
            comboResetRule = "time_based",
            loopRule = "restart",
            interruptRule = "movement",
            timingSource = "animation",
            confidence = "high"
        )
        
        val mechanics = MeleeWeaponMechanics(
            itemId = "weapon1",
            attackSequenceId = "seq1",
            baseDamageCurveId = "curve1",
            attackSpeedModelId = "speed1",
            reachModel = "reach1",
            areaModel = "area1",
            knockbackModel = "kb1",
            movementDuringAttackModel = "move1",
            soulGatheringModel = "soul1",
            specialStateMachineId = null,
            projectileSpawnEffects = emptyList(),
            defaultDamageTags = listOf("melee"),
            mechanicalEffectIds = emptyList(),
            unknownMechanics = emptyList()
        )
        
        // 2. Enchantment (e.g. Sharpness)
        // Sharpness increases melee damage by 33% at Tier 3
        env["effect.sharpness_multiplier"] = 0.33
        val sharpnessFormula = ValueExpr.Multiply(
            ValueExpr.Variable("event.damage"),
            ValueExpr.Add(ValueExpr.Constant(1.0), ValueExpr.Variable("effect.sharpness_multiplier"))
        )
        
        // 3. Execution - Calculate damage for step 2 in the combo
        val evaluator = FormulaEvaluator()
        
        // Base damage evaluation
        val baseDmg = evaluator.evaluate(baseDamageExpr, env)
        assertEquals(500.0, baseDmg, 0.001)
        
        // Step 2 damage
        val step2Mult = evaluator.evaluate(attackSequence.steps[1].damageMultiplierExpression, env)
        env["event.damage"] = baseDmg * step2Mult
        assertEquals(750.0, env["event.damage"]!!, 0.001)
        
        // Apply sharpness
        val finalDmg = evaluator.evaluate(sharpnessFormula, env)
        assertEquals(997.5, finalDmg, 0.001)
    }
}
