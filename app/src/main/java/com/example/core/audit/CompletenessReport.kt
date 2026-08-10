package com.example.core.audit

data class CompletenessReport(
    val rawEntitiesTotal: Int,
    val rawEntitiesInScope: Int,
    val rawEntitiesMapped: Int,
    val rawEntitiesExcludedReviewed: Int,
    val rawEntitiesUnmapped: Int,
    val rawEntitiesParseFailed: Int,
    
    val canonicalEntitiesTotal: Int,
    val canonicalEntitiesWithoutLineage: Int,
    val canonicalEntitiesDuplicateIdentity: Int,
    val canonicalRelationshipsDangling: Int,
    
    val unknownRequiredSemantics: Int,
    val unsupportedSimulationEffects: Int,
    
    val formulaCoveragePercent: Double,
    val provenanceCoveragePercent: Double,
    
    val goldenTestsPassed: Int,
    val goldenTestsFailed: Int
) {
    val gateC_ClosedSetReconciliationPass: Boolean
        get() = rawEntitiesUnmapped == 0 && (rawEntitiesMapped + rawEntitiesExcludedReviewed) == rawEntitiesInScope
        
    val gateD_InverseLineagePass: Boolean
        get() = canonicalEntitiesWithoutLineage == 0
        
    val isProductionReady: Boolean
        get() = gateC_ClosedSetReconciliationPass && 
                gateD_InverseLineagePass &&
                rawEntitiesParseFailed == 0 &&
                canonicalEntitiesDuplicateIdentity == 0 &&
                canonicalRelationshipsDangling == 0 &&
                unknownRequiredSemantics == 0 &&
                goldenTestsFailed == 0
}
