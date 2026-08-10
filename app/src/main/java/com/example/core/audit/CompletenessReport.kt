package com.example.core.audit

enum class GateStatus {
    PASS, FAIL, BLOCKED
}

data class GateResult(
    val status: GateStatus,
    val reason: String,
    val evidence: String,
    val issues: List<String> = emptyList()
)

data class CompletenessReport(
    val rawEntitiesTotal: Int,
    val rawEntitiesInScope: Int,
    val rawEntitiesMapped: Int,
    val rawEntitiesExcludedReviewed: Int,
    val rawEntitiesUnmapped: Int,
    val rawEntitiesParseFailed: Int,
    val simultaneouslyMappedAndExcluded: Int,
    
    val canonicalEntitiesTotal: Int,
    val canonicalEntitiesWithoutLineage: Int,
    val canonicalEntitiesDuplicateIdentity: Int,
    val canonicalRelationshipsDangling: Int,
    
    val unknownRequiredSemantics: Int,
    val unsupportedSimulationEffects: Int,
    
    val formulaCoveragePercent: Double?,
    val provenanceCoveragePercent: Double?,
    
    val goldenTestsPassed: Int,
    val goldenTestsFailed: Int,
    
    val gates: Map<String, GateResult>
) {
    val isProductionReady: Boolean
        get() = gates.values.all { it.status == GateStatus.PASS }
}
