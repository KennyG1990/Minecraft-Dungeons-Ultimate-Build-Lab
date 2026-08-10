package com.example.core

import com.example.core.source.*
import com.example.core.extractor.*
import com.example.core.audit.*
import com.example.core.normalizer.*

class PipelineHarness {
    private val plugins = mutableListOf<ExtractorPlugin>()
    
    fun registerPlugin(plugin: ExtractorPlugin) {
        plugins.add(plugin)
    }

    fun runExtraction(snapshotInput: GameSourceSnapshot): CompletenessReport {
        var parseFailedCount = 0
        val allRawRecords = mutableListOf<RawAssetRecord>()
        
        snapshotInput.sourcePackages.forEach { pkg ->
            if (pkg.parseStatus == ParseStatus.UNSUPPORTED) {
                parseFailedCount++
            } else {
                // In a real run, plugins.extract would be called here.
                // For now, we rely on test/mock data injected elsewhere or simulated.
            }
        }
        
        // Mock canonical entities and mappings for Phase 0
        val canonicalEntities = emptyList<CanonicalEntityBase>()
        val mappings = emptyList<CanonicalMappingRecord>()
        val exclusions = emptyList<ExclusionRecord>()
        
        val auditor = CompletenessAuditor()
        return auditor.runAudit(
            rawRecords = allRawRecords,
            canonicalEntities = canonicalEntities,
            mappings = mappings,
            exclusions = exclusions,
            parseFailedCount = parseFailedCount
        )
    }
}
