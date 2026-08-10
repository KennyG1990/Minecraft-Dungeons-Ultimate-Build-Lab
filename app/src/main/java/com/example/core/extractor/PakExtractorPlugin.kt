package com.example.core.extractor

import com.example.core.source.ContainerType
import java.io.InputStream

class PakExtractorPlugin : ExtractorPlugin {
    override val pluginId = "ue4_pak_extractor"
    override val supportedContainerTypes = setOf(ContainerType.PAK)
    override val supportedAssetClasses = setOf("uasset", "uexp", "locres")
    override val version = "0.1.0"

    private var filesSeen = 0
    private var filesParsed = 0
    private var filesFailed = 0
    private var assetsSeen = 0
    private var assetsExported = 0
    private val unknownClasses = mutableSetOf<String>()
    private val unknownProperties = mutableSetOf<String>()
    private val warnings = mutableListOf<String>()

    override fun detect(input: InputStream): Boolean {
        // Just simulate true if we somehow have input here
        return true
    }

    override fun extract(input: InputStream, context: ExtractionContext): List<RawAssetRecord> {
        filesSeen++
        filesFailed++
        warnings.add("Encrypted UE4 Pak index parsing is not fully implemented in Phase 0 without keys.")
        return emptyList()
    }

    override fun diagnostics(): ExtractorDiagnostics {
        return ExtractorDiagnostics(
            filesSeen = filesSeen,
            filesParsed = filesParsed,
            filesFailed = filesFailed,
            assetsSeen = assetsSeen,
            assetsExported = assetsExported,
            unknownClasses = unknownClasses.toList(),
            unknownProperties = unknownProperties.toList(),
            warnings = warnings.toList()
        )
    }
}
