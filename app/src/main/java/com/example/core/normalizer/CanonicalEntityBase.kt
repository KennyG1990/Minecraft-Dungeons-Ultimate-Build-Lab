package com.example.core.normalizer

enum class EntityType {
    ITEM, ENCHANTMENT, ARTIFACT, PROPERTY, STATUS, MISSION, ANCIENT, RUNE, MERCHANT, EFFECT, CURVE, ITEM_FAMILY
}

enum class ObtainabilityState {
    OBTAINABLE, EVENT_OBTAINABLE, LEGACY_OBTAINABLE, NON_PLAYER, MOB_ONLY, DEVELOPMENT_ONLY, UNUSED, CUT, UNKNOWN, SANDBOX_ONLY
}

enum class ConfidenceState {
    GAME_DATA_DIRECT, OFFICIAL_CONFIRMED, EMPIRICAL_REPRODUCED, MULTI_SOURCE_CONSENSUS, INFERRED, ESTIMATED, UNKNOWN, CONFLICTED
}

enum class ReviewState {
    UNREVIEWED, REVIEWED, DISPUTED, BLOCKED
}

enum class LineageRelationship {
    IDENTITY, PROPERTY_SOURCE, CURVE_SOURCE, ACQUISITION_SOURCE, LOCALIZATION_SOURCE, BEHAVIOR_SOURCE, OTHER
}

data class RawLineage(
    val rawAssetId: String,
    val relationship: LineageRelationship,
    val propertyPaths: List<String>,
    val extractorConfidence: String,
    val notes: String
)

data class EvidenceRef(
    val evidenceId: String
)

interface CanonicalEntityBase {
    val id: String
    val entityType: EntityType
    val internalName: String?
    val displayName: String?
    val localizationKey: String?
    val description: String?
    val introducedIn: String?
    val removedIn: String?
    val obtainability: ObtainabilityState
    val dlcRequirements: List<String>
    val eventRequirements: List<String>
    val tags: List<String>
    val rawLineage: List<RawLineage>
    val semanticEvidence: List<EvidenceRef>
    val confidence: ConfidenceState
    val reviewState: ReviewState
    val extensions: Map<String, Any?>
    val schemaVersion: Int
}
