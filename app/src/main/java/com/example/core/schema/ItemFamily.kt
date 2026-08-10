package com.example.core.schema

import com.example.core.normalizer.*

enum class VariantRelation {
    UNIQUE_VARIANT, RESKIN, EVENT_VARIANT, MECHANICAL_VARIANT, UPGRADE_VARIANT, OTHER
}

data class VariantEdge(
    val fromItemId: String,
    val toItemId: String,
    val relation: VariantRelation,
    val mechanicalDeltaEffectIds: List<String>,
    val evidence: List<EvidenceRef>
)

data class ItemFamily(
    override val id: String,
    override val entityType: EntityType = EntityType.ITEM_FAMILY,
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
    
    val familyName: String,
    val memberItemIds: List<String>,
    val baseItemId: String?,
    val variantEdges: List<VariantEdge>,
    val sharedMechanicsRef: Any?,
    val familyConfidence: ConfidenceState
) : CanonicalEntityBase
