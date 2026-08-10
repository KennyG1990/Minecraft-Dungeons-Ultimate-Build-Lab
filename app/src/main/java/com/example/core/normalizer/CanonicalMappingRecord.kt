package com.example.core.normalizer

enum class MappingType {
    IDENTITY, CONTRIBUTES, ALIAS, EXCLUSION
}

data class CanonicalMappingRecord(
    val mappingId: String,
    val snapshotId: String,
    val rawAssetIds: List<String>,
    val canonicalId: String,
    val mappingType: MappingType,
    val transformVersion: String,
    val mappingRuleId: String,
    val reviewState: ReviewState,
    val reviewer: String?,
    val notes: String
)

data class ExclusionRecord(
    val rawAssetId: String,
    val reasonCode: String,
    val reason: String,
    val mechanicalRelevance: String,
    val reviewer: String,
    val evidence: List<EvidenceRef>,
    val expiresOnRulesetChange: Boolean
)
