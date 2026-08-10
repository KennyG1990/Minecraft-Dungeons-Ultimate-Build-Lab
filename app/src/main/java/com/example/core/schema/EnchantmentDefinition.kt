package com.example.core.schema

import com.example.core.normalizer.*

enum class EnchantmentClassification {
    COMMON, POWERFUL, SPECIAL, UNKNOWN
}

data class TierParameterSet(
    val id: String,
    val tiers: Map<Int, Map<String, Any>>, // map<tier, ParameterMap>
    val parameterUnits: Map<String, String>,
    val evidencePerParameter: Map<String, List<EvidenceRef>>
)

data class EnchantmentDefinition(
    override val id: String,
    override val entityType: EntityType = EntityType.ENCHANTMENT,
    override val internalName: String?,
    override val displayName: String?,
    override val localizationKey: String?,
    override val description: String?,
    override val introducedIn: String?,
    override val removedIn: String?,
    override val obtainability: ObtainabilityState,
    override val dlcRequirements: List<String>,
    override val eventRequirements: List<String>,
    override val tags: List<String>,
    override val rawLineage: List<RawLineage>,
    override val semanticEvidence: List<EvidenceRef>,
    override val confidence: ConfidenceState,
    override val reviewState: ReviewState,
    override val extensions: Map<String, Any?>,
    override val schemaVersion: Int = 1,
    
    val classification: EnchantmentClassification,
    val allowedItemKinds: List<ItemKind>,
    val soulRequirement: Boolean,
    val maxTier: Int,
    val tierCostModel: String,
    val tierParameterSetId: String,
    val effectIds: List<String>,
    val stackingPolicyRefs: List<String>,
    val eligibilityRuleId: String,
    val builtInEligibility: String,
    val gildedEligibility: String,
    val duplicatePolicy: String,
    val interactionTags: List<String>,
    val knownConflicts: List<String>,
    val unsupportedReason: String?
) : CanonicalEntityBase
