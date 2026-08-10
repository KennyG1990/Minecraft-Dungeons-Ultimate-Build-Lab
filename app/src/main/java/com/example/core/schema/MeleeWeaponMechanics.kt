package com.example.core.schema

import com.example.core.normalizer.EvidenceRef
import com.example.core.rules.ValueExpr
import com.example.core.rules.ConditionExpr

data class AttackStep(
    val stepIndex: Int,
    val windupSeconds: Double?,
    val hitTimeSeconds: Double?,
    val recoverySeconds: Double?,
    val damageMultiplierExpression: ValueExpr,
    val hitCount: Int,
    val areaShapeRef: String?,
    val reachExpression: ValueExpr,
    val knockbackExpression: ValueExpr,
    val emittedEventTags: List<String>,
    val isComboFinisher: Boolean,
    val condition: ConditionExpr?,
    val evidence: List<EvidenceRef>
)

data class AttackSequence(
    val id: String,
    val steps: List<AttackStep>,
    val comboResetRule: String,
    val loopRule: String,
    val interruptRule: String,
    val timingSource: String,
    val confidence: String
)

data class MeleeWeaponMechanics(
    val itemId: String,
    val attackSequenceId: String,
    val baseDamageCurveId: String,
    val attackSpeedModelId: String,
    val reachModel: String,
    val areaModel: String,
    val knockbackModel: String,
    val movementDuringAttackModel: String,
    val soulGatheringModel: String,
    val specialStateMachineId: String?,
    val projectileSpawnEffects: List<String>,
    val defaultDamageTags: List<String>,
    val mechanicalEffectIds: List<String>,
    val unknownMechanics: List<String>
)
