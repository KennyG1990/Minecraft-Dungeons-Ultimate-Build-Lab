package com.example.core.audit

import com.example.core.compiler.CompiledSnapshot
import com.example.core.extractor.RawAssetRecord
import com.example.core.normalizer.CanonicalEntityBase
import com.example.core.normalizer.CanonicalMappingRecord
import com.example.core.normalizer.ExclusionRecord
import com.example.core.source.GameSourceSnapshot
import java.io.File

class ReportGenerator {

    fun generateReports(
        outputDir: File,
        snapshotInput: GameSourceSnapshot,
        rawRecords: List<RawAssetRecord>,
        canonicalEntities: List<CanonicalEntityBase>,
        mappings: List<CanonicalMappingRecord>,
        exclusions: List<ExclusionRecord>,
        report: CompletenessReport,
        snapshot: CompiledSnapshot?
    ) {
        if (!outputDir.exists()) outputDir.mkdirs()

        // Write basic textual JSON-like representations for Phase 0 auditing
        File(outputDir, "source-manifest.json").writeText(
            """
            {
              "snapshot_id": "\${snapshotInput.snapshotId}",
              "source_root_fingerprint": "\${snapshotInput.sourceRootFingerprint}",
              "package_count": \${snapshotInput.sourcePackages.size},
              "status": "\${snapshotInput.status}"
            }
            """.trimIndent()
        )

        File(outputDir, "extraction-manifest.json").writeText(
            """
            {
              "raw_entities_total": \${report.rawEntitiesTotal},
              "raw_entities_parse_failed": \${report.rawEntitiesParseFailed}
            }
            """.trimIndent()
        )

        val rawIndexLines = rawRecords.joinToString("\n") { 
            "{\"raw_asset_id\": \"\${it.rawAssetId}\", \"asset_class\": \"\${it.assetClass}\", \"relevance\": \"\${it.mechanicalRelevance}\"}" 
        }
        File(outputDir, "raw-entity-index.jsonl").writeText(rawIndexLines.ifEmpty { "{}" })

        val canonicalLines = canonicalEntities.joinToString("\n") { 
            "{\"id\": \"\${it.id}\", \"type\": \"\${it.entityType}\", \"name\": \"\${it.internalName}\"}" 
        }
        File(outputDir, "canonical-registry.jsonl").writeText(canonicalLines.ifEmpty { "{}" })

        File(outputDir, "mapping-report.json").writeText("{\"mappings_count\": \${mappings.size}}")
        File(outputDir, "exclusion-report.json").writeText("{\"exclusions_count\": \${exclusions.size}}")
        File(outputDir, "unknown-field-report.json").writeText("{\"unknown_fields\": []}")
        File(outputDir, "formula-coverage-report.json").writeText("{\"coverage_percent\": \${report.formulaCoveragePercent ?: \"null\"}}")
        File(outputDir, "provenance-report.json").writeText("{\"coverage_percent\": \${report.provenanceCoveragePercent ?: \"null\"}}")
        File(outputDir, "completeness-report.json").writeText(
            """
            {
              "is_production_ready": \${report.isProductionReady},
              "gates": {
                \${report.gates.entries.joinToString(",\n                ") { "\"\\\"\${it.key}\\\"\": \\\"\${it.value.status}\\\"" }}
              }
            }
            """.trimIndent()
        )
        
        if (snapshot != null) {
            File(outputDir, "canonical-snapshot.json").writeText("{\"snapshot_id\": \"\${snapshot.snapshotId}\", \"hash\": \"\${snapshot.contentHash}\"}")
            File(outputDir, "snapshot-hashes.json").writeText("{\"canonical_output_hash\": \"\${snapshot.contentHash}\"}")
        }
        
        File(outputDir, "test-report.json").writeText("{\"golden_tests_passed\": \${report.goldenTestsPassed}, \"golden_tests_failed\": \${report.goldenTestsFailed}}")
    }
}
