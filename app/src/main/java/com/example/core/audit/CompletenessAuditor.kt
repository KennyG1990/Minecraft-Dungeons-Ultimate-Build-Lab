package com.example.core.audit

import com.example.core.extractor.RawAssetRecord
import com.example.core.extractor.MechanicalRelevance
import com.example.core.normalizer.CanonicalEntityBase
import com.example.core.normalizer.CanonicalMappingRecord
import com.example.core.normalizer.ExclusionRecord
import com.example.core.normalizer.MappingType

class CompletenessAuditor {

    fun runAudit(
        rawRecords: List<RawAssetRecord>,
        canonicalEntities: List<CanonicalEntityBase>,
        mappings: List<CanonicalMappingRecord>,
        exclusions: List<ExclusionRecord>,
        formulas: Map<String, com.example.core.rules.ValueExpr>,
        parseFailedCount: Int
    ): CompletenessReport {
        
        val inScopeRaw = rawRecords.filter { 
            it.mechanicalRelevance == MechanicalRelevance.RELEVANT || 
            it.mechanicalRelevance == MechanicalRelevance.PROBABLY_RELEVANT 
        }
        
        val mappedRawIds = mappings.filter { it.mappingType != MappingType.EXCLUSION }
            .flatMap { it.rawAssetIds }
            .toSet()
            
        val excludedRawIds = exclusions.map { it.rawAssetId }.toSet()
        
        var mappedCount = 0
        var excludedCount = 0
        var unmappedCount = 0
        var simultaneouslyMappedAndExcluded = 0
        
        for (raw in inScopeRaw) {
            val isMapped = mappedRawIds.contains(raw.rawAssetId)
            val isExcluded = excludedRawIds.contains(raw.rawAssetId)
            
            if (isMapped && isExcluded) {
                simultaneouslyMappedAndExcluded++
            } else if (isMapped) mappedCount++
            else if (isExcluded) excludedCount++
            else unmappedCount++
        }
        
        val canonicalIds = mutableSetOf<String>()
        var duplicateIdentities = 0
        var withoutLineage = 0
        
        for (entity in canonicalEntities) {
            if (!canonicalIds.add(entity.id)) {
                duplicateIdentities++
            }
            if (entity.rawLineage.isEmpty()) {
                withoutLineage++
            }
        }
        
        val gates = mutableMapOf<String, GateResult>()

        // Gate A: Source Identity
        if (rawRecords.isEmpty() && parseFailedCount == 0) {
            gates["Gate A - Source Identity"] = GateResult(GateStatus.BLOCKED, "No source snapshot data found.", "rawRecords=0")
        } else {
            gates["Gate A - Source Identity"] = GateResult(GateStatus.PASS, "Source snapshot identified.", "rawRecords=${rawRecords.size}")
        }

        // Gate B: Extraction
        if (parseFailedCount > 0) {
            gates["Gate B - Extraction"] = GateResult(GateStatus.FAIL, "Some records failed parsing.", "parseFailedCount=$parseFailedCount")
        } else if (rawRecords.isEmpty()) {
            gates["Gate B - Extraction"] = GateResult(GateStatus.BLOCKED, "No records to extract.", "rawRecords=0")
        } else {
            gates["Gate B - Extraction"] = GateResult(GateStatus.PASS, "All records parsed successfully.", "rawRecords=${rawRecords.size}")
        }

        // Gate C: Closed-Set Reconciliation
        if (rawRecords.isEmpty()) {
            gates["Gate C - Closed-Set Reconciliation"] = GateResult(GateStatus.BLOCKED, "No records to reconcile.", "rawRecords=0")
        } else if (unmappedCount > 0) {
            gates["Gate C - Closed-Set Reconciliation"] = GateResult(GateStatus.FAIL, "There are unmapped raw entities.", "unmappedCount=$unmappedCount")
        } else if (simultaneouslyMappedAndExcluded > 0) {
            gates["Gate C - Closed-Set Reconciliation"] = GateResult(GateStatus.FAIL, "Entities simultaneously mapped and excluded.", "simultaneouslyMappedAndExcluded=$simultaneouslyMappedAndExcluded")
        } else {
            gates["Gate C - Closed-Set Reconciliation"] = GateResult(GateStatus.PASS, "All in-scope entities mapped or excluded.", "mappedCount=$mappedCount, excludedCount=$excludedCount")
        }

        // Gate D: Inverse Lineage
        if (canonicalEntities.isEmpty()) {
            gates["Gate D - Inverse Lineage"] = GateResult(GateStatus.BLOCKED, "No canonical entities.", "canonicalEntities=0")
        } else if (withoutLineage > 0) {
            gates["Gate D - Inverse Lineage"] = GateResult(GateStatus.FAIL, "Entities missing raw lineage.", "withoutLineage=$withoutLineage")
        } else if (duplicateIdentities > 0) {
            gates["Gate D - Inverse Lineage"] = GateResult(GateStatus.FAIL, "Duplicate canonical identities.", "duplicateIdentities=$duplicateIdentities")
        } else {
            gates["Gate D - Inverse Lineage"] = GateResult(GateStatus.PASS, "All canonical entities have valid lineage.", "canonicalEntities=${canonicalEntities.size}")
        }

        gates["Gate E - Referential Integrity"] = GateResult(GateStatus.BLOCKED, "Not fully implemented yet.", "canonicalRelationshipsDangling=UNKNOWN")
        gates["Gate F - Required Semantics"] = GateResult(GateStatus.BLOCKED, "Not fully implemented yet.", "unknownRequiredSemantics=UNKNOWN")
        val evaluator = com.example.core.rules.FormulaEvaluator()
        var unsupportedCount = 0
        for ((_, expr) in formulas) {
            if (!evaluator.isSupported(expr)) {
                unsupportedCount++
            }
        }
        
        val formulaCoveragePercent = if (formulas.isEmpty()) {
            null
        } else {
            ((formulas.size - unsupportedCount).toDouble() / formulas.size) * 100.0
        }

        if (formulas.isEmpty()) {
            gates["Gate G - Formula Coverage"] = GateResult(GateStatus.BLOCKED, "No formulas provided to check.", "formulas=0")
        } else if (unsupportedCount > 0) {
            gates["Gate G - Formula Coverage"] = GateResult(GateStatus.FAIL, "Some formulas use unsupported expression types.", "unsupportedCount=$unsupportedCount, coverage=$formulaCoveragePercent%")
        } else {
            gates["Gate G - Formula Coverage"] = GateResult(GateStatus.PASS, "All formulas use fully supported expression types.", "formulas=${formulas.size}")
        }
        gates["Gate H - Provenance"] = GateResult(GateStatus.BLOCKED, "Not fully implemented yet.", "provenanceCoveragePercent=UNKNOWN")
        gates["Gate I - Determinism"] = GateResult(GateStatus.BLOCKED, "Not fully implemented yet.", "Not verified")
        gates["Gate J - Regression Tests"] = GateResult(GateStatus.BLOCKED, "Not fully implemented yet.", "goldenTestsPassed=UNKNOWN")
        gates["Gate K - Snapshot Compatibility"] = GateResult(GateStatus.BLOCKED, "Not fully implemented yet.", "Not verified")

        return CompletenessReport(
            rawEntitiesTotal = rawRecords.size + parseFailedCount,
            rawEntitiesInScope = inScopeRaw.size,
            rawEntitiesMapped = mappedCount,
            rawEntitiesExcludedReviewed = excludedCount,
            rawEntitiesUnmapped = unmappedCount,
            rawEntitiesParseFailed = parseFailedCount,
            simultaneouslyMappedAndExcluded = simultaneouslyMappedAndExcluded,
            canonicalEntitiesTotal = canonicalEntities.size,
            canonicalEntitiesWithoutLineage = withoutLineage,
            canonicalEntitiesDuplicateIdentity = duplicateIdentities,
            canonicalRelationshipsDangling = -1, // Unknown
            unknownRequiredSemantics = -1, // Unknown
            unsupportedSimulationEffects = -1, // Unknown
            formulaCoveragePercent = formulaCoveragePercent,
            provenanceCoveragePercent = null, // Unknown
            goldenTestsPassed = 0,
            goldenTestsFailed = 0,
            gates = gates
        )
    }
}
