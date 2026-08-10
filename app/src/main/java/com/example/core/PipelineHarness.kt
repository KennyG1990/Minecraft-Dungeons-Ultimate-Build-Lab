package com.example.core

import com.example.core.source.*
import com.example.core.extractor.*
import com.example.core.audit.*
import com.example.core.normalizer.*
import com.example.core.compiler.*
import com.example.core.schema.*
import java.time.Instant

data class DataBuildResult(
    val report: CompletenessReport,
    val snapshot: CompiledSnapshot?
)

class PipelineHarness {
    private val plugins = mutableListOf<ExtractorPlugin>()
    
    fun registerPlugin(plugin: ExtractorPlugin) {
        plugins.add(plugin)
    }

    fun runExtraction(snapshotInput: GameSourceSnapshot, dataDirectory: java.io.File? = null): DataBuildResult {
        var parseFailedCount = 0
        val allRawRecords = mutableListOf<RawAssetRecord>()
        
        // 1. Source Discovery & Extraction
        if (dataDirectory != null && dataDirectory.exists() && dataDirectory.isDirectory) {
            val pakFiles = dataDirectory.walkTopDown().filter { it.extension == "pak" }.toList()
            if (pakFiles.isNotEmpty()) {
                // Real processing would occur here
                // For now, we simulate finding the files but unable to decrypt/parse them without UE4 key
                pakFiles.forEach { file ->
                    // Simulated parsing attempt
                    parseFailedCount++
                }
            } else {
                // Empty directory
            }
        }
        
        // We still check any pre-defined source packages (for tests)
        snapshotInput.sourcePackages.forEach { pkg ->
            if (pkg.parseStatus == ParseStatus.UNSUPPORTED || pkg.parseStatus == ParseStatus.PARTIALLY_PARSED) {
                parseFailedCount++
            } else {
                // If we had a mock extractor for tests
            }
        }
        
        // Mock canonical entities and mappings for Phase 0 vertical slice
        val canonicalEntities = mutableListOf<CanonicalEntityBase>()
        val mappings = mutableListOf<CanonicalMappingRecord>()
        val exclusions = emptyList<ExclusionRecord>()
        
        // Add a mock weapon for UI testing purposes (Must not be used as real production truth)
        val mockWeapon = ItemDefinition(
            id = "mcd:item:mock_sword",
            internalName = "MockSword",
            displayName = "Mock Sword (Dev Only)",
            localizationKey = "item.mock_sword.name",
            description = "A simulated weapon for testing the builder.",
            introducedIn = "1.0",
            removedIn = null,
            obtainability = ObtainabilityState.DEVELOPMENT_ONLY,
            dlcRequirements = emptyList(),
            eventRequirements = emptyList(),
            tags = listOf("melee", "sword"),
            rawLineage = listOf(
                RawLineage("mock_raw_1", LineageRelationship.IDENTITY, emptyList(), "high", "Mock lineage")
            ),
            semanticEvidence = emptyList(),
            confidence = ConfidenceState.UNKNOWN,
            reviewState = ReviewState.UNREVIEWED,
            extensions = emptyMap(),
            itemKind = ItemKind.MELEE_WEAPON,
            familyId = null,
            variantOfId = null,
            uniqueRank = UniqueRank.BASE,
            rarityRuleId = null,
            soulItem = false,
            builtInEffectIds = emptyList(),
            intrinsicPropertyIds = emptyList(),
            powerModelId = "mcd:curve:mock_sword:damage",
            acquisitionRuleIds = emptyList(),
            enchantmentProfileId = null,
            salvageRuleId = null,
            iconAssetRef = null,
            mechanicsRef = null,
            sourceConstraints = emptyList(),
            legalityTags = emptyList()
        )
        canonicalEntities.add(mockWeapon)
        
        val auditor = CompletenessAuditor()
        val report = auditor.runAudit(
            rawRecords = allRawRecords,
            canonicalEntities = canonicalEntities,
            mappings = mappings,
            exclusions = exclusions,
            formulas = emptyMap(),
            parseFailedCount = parseFailedCount
        )
        
        val snapshot = if (report.isProductionReady || snapshotInput.status == SnapshotStatus.RESEARCH) {
            CompiledSnapshot(
                snapshotId = "snap_\${Instant.now().toEpochMilli()}",
                gameSourceSnapshotId = snapshotInput.snapshotId,
                schemaVersion = 1,
                rulesetVersion = "0.1.0",
                generatedAt = Instant.now(),
                contentHash = "mock_hash",
                entities = canonicalEntities.associateBy { it.id },
                effects = emptyMap(),
                formulas = emptyMap(),
                compatibilityMetadata = emptyMap()
            )
        } else null

        return DataBuildResult(report, snapshot)
    }
}
