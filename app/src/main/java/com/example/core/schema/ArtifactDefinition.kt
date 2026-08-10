package com.example.core.schema

import com.example.core.normalizer.*

data class ArtifactDefinition(
    override val id: String,
    override val entityType: EntityType = EntityType.ARTIFACT,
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
    
    val powerModelId: String,
    val activationRule: String,
    val cooldownModelId: String,
    val durationModelId: String?,
    val chargeModelId: String?,
    val soulCostExpression: Any?,
    val ammoCostExpression: Any?,
    val effectIds: List<String>,
    val summonDefinitionId: String?,
    val targetingRule: String,
    val areaModel: String,
    val cancelRule: String,
    val recastRule: String,
    val concurrentInstanceRule: String,
    val legalityRules: List<String>,
    val unknownMechanics: List<String>
) : CanonicalEntityBase
