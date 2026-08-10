package com.example.core.schema

import com.example.core.normalizer.EvidenceRef

enum class EffectKind {
    DAMAGE, HEAL, MODIFIER, RESOURCE, COOLDOWN, STATUS, SUMMON, MOVEMENT, CONTROL, PROC, COMPOSITE, STATE_MACHINE
}

enum class TriggerPhase {
    BEFORE, AFTER, REPLACE, SCHEDULED
}

data class ActivationSpec(
    val triggerEvent: String, // engine:event:*
    val triggerPhase: TriggerPhase,
    val probability: Any?, // ProbabilitySpec
    val cooldownGate: Any?, // CooldownGate
    val chargeRequirement: Any?,
    val comboRequirement: Any?,
    val resourceRequirement: Any?,
    val eventFilter: Any?, // ConditionExpr
    val oncePerEventChain: Boolean,
    val priority: Int,
    val tieBreakKey: String
)

enum class EffectScope {
    SELF, TARGET, NEARBY_ENEMIES, NEARBY_ALLIES, PROJECTILE, PET, ARTIFACT_SLOT, GLOBAL
}

enum class SimulationSupport {
    SUPPORTED, PARTIAL, UNSUPPORTED
}

data class EffectDefinition(
    val id: String,
    val ownerEntityId: String,
    val name: String,
    val effectKind: EffectKind,
    val activation: ActivationSpec,
    val conditions: Any, // ConditionExpr
    val payloads: List<Any>, // EffectPayload
    val duration: Any?, // DurationSpec
    val internalCooldown: Any?, // DurationSpec
    val stacking: Any, // StackingSpec
    val targeting: Any, // TargetingSpec
    val scope: EffectScope,
    val tags: List<String>,
    val dependencies: List<String>,
    val emitsEvents: List<String>,
    val consumesEvents: List<String>,
    val provenance: List<EvidenceRef>,
    val confidence: String,
    val simulationSupport: SimulationSupport,
    val unsupportedReason: String?
)
