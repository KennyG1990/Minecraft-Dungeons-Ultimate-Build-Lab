package com.example.core.schema

import com.example.core.normalizer.*

enum class ItemKind {
    MELEE_WEAPON, RANGED_WEAPON, ARMOR, ARTIFACT
}

enum class UniqueRank {
    BASE, UNIQUE, SPECIAL, UNKNOWN
}

data class SourceConstraint(
    val constraintId: String,
    val type: String
)

data class ItemDefinition(
    override val id: String,
    override val entityType: EntityType = EntityType.ITEM,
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
    
    val itemKind: ItemKind,
    val familyId: String?,
    val variantOfId: String?,
    val uniqueRank: UniqueRank,
    val rarityRuleId: String?,
    val soulItem: Boolean?,
    val builtInEffectIds: List<String>,
    val intrinsicPropertyIds: List<String>,
    val powerModelId: String?,
    val acquisitionRuleIds: List<String>,
    val enchantmentProfileId: String?,
    val salvageRuleId: String?,
    val iconAssetRef: String?,
    val mechanicsRef: Any?,
    val sourceConstraints: List<SourceConstraint>,
    val legalityTags: List<String>
) : CanonicalEntityBase
