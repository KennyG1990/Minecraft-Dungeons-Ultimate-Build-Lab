package com.example.core

import com.example.core.audit.*
import com.example.core.compiler.*
import com.example.core.discovery.*
import com.example.core.extractor.*
import com.example.core.normalizer.*
import com.example.core.rules.*
import com.example.core.schema.*
import com.example.core.source.*
import java.io.File
import java.time.Instant

data class DataBuildResult(
    val report: CompletenessReport,
    val snapshot: CompiledSnapshot?,
    val outputDir: File?
)

class PipelineHarness {
    private val plugins = mutableListOf<ExtractorPlugin>()
    
    init {
        plugins.add(PakExtractorPlugin())
    }

    fun runExtraction(customPath: File? = null): DataBuildResult {
        // 1. Source Discovery
        val discovery = SourceDiscoveryService()
        val snapshotInput = discovery.discover(customPath)
        
        var parseFailedCount = 0
        val allRawRecords = mutableListOf<RawAssetRecord>()
        
        // 2. Extraction
        val sourceDir = customPath ?: File("C:/Program Files (x86)/Steam/steamapps/common/Minecraft Dungeons/Dungeons/Content/Paks")
        
        snapshotInput.sourcePackages.forEach { pkg ->
            val handled = plugins.any { plugin ->
                // Simulate ExtractionContext 
                val ctx = ExtractionContext(snapshotInput.snapshotId, pkg.packageId)
                // In a real implementation we would open stream
                // We'll pass a dummy InputStream and the context
                try {
                    // For Phase 0, we can't really read without a file. 
                    // Let's just simulate parsing failed
                    parseFailedCount++
                    true
                } catch (e: Exception) {
                    parseFailedCount++
                    true
                }
            }
            if (!handled) {
                parseFailedCount++
            }
        }
        
        // 3. Normalization (Currently mocking vertical slice if no real records)
        val canonicalEntities = mutableListOf<CanonicalEntityBase>()
        val mappings = mutableListOf<CanonicalMappingRecord>()
        val exclusions = emptyList<ExclusionRecord>()
        
        // Add a mock weapon for UI testing purposes only if in research mode
        if (snapshotInput.status == SnapshotStatus.RESEARCH && allRawRecords.isEmpty()) {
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
        }
        
        // 4. Auditing
        val auditor = CompletenessAuditor()
        val report = auditor.runAudit(
            rawRecords = allRawRecords,
            canonicalEntities = canonicalEntities,
            mappings = mappings,
            exclusions = exclusions,
            formulas = emptyMap(),
            parseFailedCount = parseFailedCount,
            snapshotInput = snapshotInput
        )
        
        // 5. Snapshot Compilation
        val snapshot = if (report.isProductionReady || snapshotInput.status == SnapshotStatus.RESEARCH) {
            CompiledSnapshot(
                snapshotId = "snap_\${Instant.now().toEpochMilli()}",
                gameSourceSnapshotId = snapshotInput.snapshotId,
                schemaVersion = 1,
                rulesetVersion = "0.1.0",
                generatedAt = Instant.now(),
                contentHash = generateDeterministicHash(snapshotInput.sourceRootFingerprint, canonicalEntities),
                entities = canonicalEntities.associateBy { it.id },
                effects = emptyMap(),
                formulas = emptyMap(),
                compatibilityMetadata = emptyMap()
            )
        } else null

        // 6. Reports Generation
        val outputDir = File(System.getProperty("java.io.tmpdir"), "mcd_build_lab_reports_\${Instant.now().toEpochMilli()}")
        ReportGenerator().generateReports(
            outputDir = outputDir,
            snapshotInput = snapshotInput,
            rawRecords = allRawRecords,
            canonicalEntities = canonicalEntities,
            mappings = mappings,
            exclusions = exclusions,
            report = report,
            snapshot = snapshot
        )
        
        return DataBuildResult(report, snapshot, outputDir)
    }
    
    private fun generateDeterministicHash(sourceRootHash: String, entities: List<CanonicalEntityBase>): String {
        val input = sourceRootHash + entities.sortedBy { it.id }.joinToString { it.id }
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        return digest.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
