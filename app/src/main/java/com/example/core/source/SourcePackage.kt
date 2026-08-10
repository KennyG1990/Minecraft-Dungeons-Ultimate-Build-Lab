package com.example.core.source

import java.time.Instant

enum class ContainerType {
    PAK, UASSET, UEXP, JSON, LOCALIZATION, SAVE_SCHEMA, OTHER
}

enum class ParseStatus {
    PARSED, PARTIALLY_PARSED, UNSUPPORTED, EXCLUDED
}

data class SourcePackage(
    val packageId: String,
    val relativePath: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val containerType: ContainerType,
    val parseStatus: ParseStatus,
    val parseErrorCodes: List<String>,
    val extractorPlugin: String,
    val discoveredEntityCount: Int,
    val modifiedTime: Instant?
)
