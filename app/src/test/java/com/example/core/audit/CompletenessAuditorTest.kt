package com.example.core.audit

import com.example.core.extractor.MechanicalRelevance
import com.example.core.extractor.RawAssetRecord
import com.example.core.normalizer.*
import com.example.core.source.*
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

class CompletenessAuditorTest {

    private fun createDummySnapshot(packages: List<SourcePackage> = emptyList(), fingerprint: String = "hash123") = GameSourceSnapshot(
        snapshotId = "snap1",
        gameVersionLabel = "1.0",
        buildIdentifier = "1.0",
        platformDistribution = PlatformDistribution.UNKNOWN,
        createdAtUtc = Instant.now(),
        extractorVersion = "0.1",
        normalizerVersion = "0.1",
        rulesetVersion = "0.1.0",
        sourcePackages = packages,
        sourceRootFingerprint = fingerprint,
        canonicalOutputHash = "hash",
        status = SnapshotStatus.PRODUCTION,
        notes = emptyList()
    )

    @Test
    fun testClosedSetReconciliation_PassesWhenEverythingMappedOrExcluded() {
        val rawRecords = listOf(
            createRawRecord("raw1", MechanicalRelevance.RELEVANT),
            createRawRecord("raw2", MechanicalRelevance.PROBABLY_RELEVANT),
            createRawRecord("raw3", MechanicalRelevance.NOT_RELEVANT) // Should be excluded from scope mapping requirements
        )
        
        val mappings = listOf(
            CanonicalMappingRecord(
                mappingId = "map1",
                snapshotId = "snap1",
                rawAssetIds = listOf("raw1"),
                canonicalId = "can1",
                mappingType = MappingType.IDENTITY,
                transformVersion = "1.0",
                mappingRuleId = "rule1",
                reviewState = ReviewState.REVIEWED,
                reviewer = "tester",
                notes = ""
            )
        )
        
        val exclusions = listOf(
            ExclusionRecord(
                rawAssetId = "raw2",
                reasonCode = "DEV_ONLY",
                reason = "Not player accessible",
                mechanicalRelevance = "PROBABLY_RELEVANT",
                reviewer = "tester",
                evidence = emptyList(),
                expiresOnRulesetChange = false
            )
        )
        
        val canonicalEntities = listOf(
            createCanonicalEntity("can1", listOf(RawLineage("raw1", LineageRelationship.IDENTITY, emptyList(), "high", "")))
        )
        
        val pkg = SourcePackage("pkg1", "path", "file.pak", 100, "hash", ContainerType.PAK, ParseStatus.PARSED, emptyList(), "none", 1, Instant.now())
        val auditor = CompletenessAuditor()
        val report = auditor.runAudit(rawRecords, canonicalEntities, mappings, exclusions, emptyMap(), 0, createDummySnapshot(listOf(pkg)))
        
        assertEquals(2, report.rawEntitiesInScope)
        assertEquals(1, report.rawEntitiesMapped)
        assertEquals(1, report.rawEntitiesExcludedReviewed)
        assertEquals(0, report.rawEntitiesUnmapped)
        assertEquals(GateStatus.PASS, report.gates["Gate C - Closed-Set Reconciliation"]?.status)
        assertEquals(GateStatus.PASS, report.gates["Gate D - Inverse Lineage"]?.status)
        assertFalse("Should not be production ready due to unimplemented gates", report.isProductionReady)
    }
    
    @Test
    fun testClosedSetReconciliation_FailsWhenUnmappedItemsExist() {
        val rawRecords = listOf(
            createRawRecord("raw1", MechanicalRelevance.RELEVANT)
        )
        val mappings = emptyList<CanonicalMappingRecord>()
        val exclusions = emptyList<ExclusionRecord>()
        val canonicalEntities = emptyList<CanonicalEntityBase>()
        
        val auditor = CompletenessAuditor()
        val report = auditor.runAudit(rawRecords, canonicalEntities, mappings, exclusions, emptyMap(), 0, createDummySnapshot())
        
        assertEquals(1, report.rawEntitiesUnmapped)
        assertEquals(GateStatus.FAIL, report.gates["Gate C - Closed-Set Reconciliation"]?.status)
        assertFalse("Should not be production ready", report.isProductionReady)
    }
    
    @Test
    fun testInverseLineage_FailsWhenCanonicalEntityHasNoLineage() {
        val rawRecords = emptyList<RawAssetRecord>()
        val mappings = emptyList<CanonicalMappingRecord>()
        val exclusions = emptyList<ExclusionRecord>()
        
        val canonicalEntities = listOf(
            createCanonicalEntity("can1", emptyList()) // No raw lineage
        )
        
        val auditor = CompletenessAuditor()
        val report = auditor.runAudit(rawRecords, canonicalEntities, mappings, exclusions, emptyMap(), 0, createDummySnapshot())
        
        assertEquals(1, report.canonicalEntitiesWithoutLineage)
        assertEquals(GateStatus.FAIL, report.gates["Gate D - Inverse Lineage"]?.status)
        assertFalse("Should not be production ready", report.isProductionReady)
    }

    @Test
    fun testEmptyDataset_DoesNotPass() {
        val rawRecords = emptyList<RawAssetRecord>()
        val mappings = emptyList<CanonicalMappingRecord>()
        val exclusions = emptyList<ExclusionRecord>()
        val canonicalEntities = emptyList<CanonicalEntityBase>()
        
        val auditor = CompletenessAuditor()
        val report = auditor.runAudit(rawRecords, canonicalEntities, mappings, exclusions, emptyMap(), 0, createDummySnapshot(fingerprint = "EMPTY"))
        
        assertEquals(GateStatus.BLOCKED, report.gates["Gate A - Source Identity"]?.status)
        assertEquals(GateStatus.BLOCKED, report.gates["Gate B - Extraction"]?.status)
        assertEquals(GateStatus.BLOCKED, report.gates["Gate C - Closed-Set Reconciliation"]?.status)
        assertEquals(GateStatus.BLOCKED, report.gates["Gate D - Inverse Lineage"]?.status)
        assertFalse("Should not be production ready", report.isProductionReady)
    }

    private fun createRawRecord(id: String, relevance: MechanicalRelevance): RawAssetRecord {
        return RawAssetRecord(
            rawAssetId = id,
            snapshotId = "snap1",
            sourcePackageId = "pkg1",
            assetPath = "/path",
            assetClass = "Class",
            assetName = id,
            assetParentPath = "/",
            rawExportType = "json",
            rawPayloadFingerprint = "hash",
            parserVersion = "1.0",
            parseStatus = ParseStatus.PARSED,
            parseWarnings = emptyList(),
            referencesRawAssetIds = emptyList(),
            properties = emptyMap(),
            unparsedFragments = emptyList(),
            mechanicalRelevance = relevance,
            classificationReason = "test",
            discoveredAt = Instant.now()
        )
    }

    private fun createCanonicalEntity(id: String, lineage: List<RawLineage>): CanonicalEntityBase {
        return object : CanonicalEntityBase {
            override val id = id
            override val entityType = EntityType.ITEM
            override val internalName = id
            override val displayName = null
            override val localizationKey = null
            override val description = null
            override val introducedIn = null
            override val removedIn = null
            override val obtainability = ObtainabilityState.OBTAINABLE
            override val dlcRequirements = emptyList<String>()
            override val eventRequirements = emptyList<String>()
            override val tags = emptyList<String>()
            override val rawLineage = lineage
            override val semanticEvidence = emptyList<EvidenceRef>()
            override val confidence = ConfidenceState.GAME_DATA_DIRECT
            override val reviewState = ReviewState.REVIEWED
            override val extensions = emptyMap<String, Any?>()
            override val schemaVersion = 1
        }
    }
}
