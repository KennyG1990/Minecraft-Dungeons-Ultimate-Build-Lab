package com.example.core.extractor

import java.time.Instant
import com.example.core.source.ParseStatus

enum class MechanicalRelevance {
    RELEVANT, PROBABLY_RELEVANT, NOT_RELEVANT, UNKNOWN
}

data class RawAssetRecord(
    val rawAssetId: String,
    val snapshotId: String,
    val sourcePackageId: String,
    val assetPath: String,
    val assetClass: String,
    val assetName: String,
    val assetParentPath: String,
    val rawExportType: String,
    val rawPayloadFingerprint: String,
    val parserVersion: String,
    val parseStatus: ParseStatus,
    val parseWarnings: List<String>,
    val referencesRawAssetIds: List<String>,
    val properties: Map<String, Any?>,
    val unparsedFragments: List<String>,
    val mechanicalRelevance: MechanicalRelevance,
    val classificationReason: String,
    val discoveredAt: Instant
)
