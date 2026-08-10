package com.example.core.extractor

import com.example.core.source.ContainerType
import java.io.InputStream

data class ExtractorDiagnostics(
    val filesSeen: Int,
    val filesParsed: Int,
    val filesFailed: Int,
    val assetsSeen: Int,
    val assetsExported: Int,
    val unknownClasses: List<String>,
    val unknownProperties: List<String>,
    val warnings: List<String>
)

data class ExtractionContext(
    val snapshotId: String,
    val sourcePackageId: String
)

interface ExtractorPlugin {
    val pluginId: String
    val supportedContainerTypes: Set<ContainerType>
    val supportedAssetClasses: Set<String>
    val version: String
    
    fun detect(input: InputStream): Boolean
    fun extract(input: InputStream, context: ExtractionContext): List<RawAssetRecord>
    fun diagnostics(): ExtractorDiagnostics
}
