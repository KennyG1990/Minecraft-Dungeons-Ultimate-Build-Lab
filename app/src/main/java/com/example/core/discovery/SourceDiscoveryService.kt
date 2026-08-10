package com.example.core.discovery

import com.example.core.source.*
import java.io.File
import java.security.MessageDigest
import java.time.Instant

class SourceDiscoveryService {

    fun discover(customPath: File? = null): GameSourceSnapshot {
        val searchPaths = mutableListOf<File>()
        if (customPath != null) {
            searchPaths.add(customPath)
        } else {
            // Default common paths
            searchPaths.add(File("C:/Program Files (x86)/Steam/steamapps/common/Minecraft Dungeons/Dungeons/Content/Paks"))
            searchPaths.add(File("C:/Program Files (x86)/Minecraft Dungeons/dungeons/dungeons/Dungeons/Content/Paks"))
            // Linux fallback for testing or proton
            searchPaths.add(File("/var/lib/minecraft_dungeons/paks"))
        }

        var foundDir: File? = null
        for (path in searchPaths) {
            if (path.exists() && path.isDirectory) {
                foundDir = path
                break
            }
        }

        if (foundDir == null) {
            return GameSourceSnapshot(
                snapshotId = "discovery_failed_\${Instant.now().toEpochMilli()}",
                gameVersionLabel = "UNKNOWN",
                buildIdentifier = "UNKNOWN",
                platformDistribution = PlatformDistribution.UNKNOWN,
                createdAtUtc = Instant.now(),
                extractorVersion = "0.1.0",
                normalizerVersion = "0.1.0",
                rulesetVersion = "0.1.0",
                sourcePackages = emptyList(),
                sourceRootFingerprint = "NONE",
                canonicalOutputHash = "NONE",
                status = SnapshotStatus.RESEARCH,
                notes = listOf("No Minecraft Dungeons installation found in searched paths.")
            )
        }

        val pakFiles = foundDir.walkTopDown().filter { it.extension.lowercase() == "pak" }.toList()
        
        val sourcePackages = pakFiles.map { file ->
            val sha256 = try {
                hashFile(file)
            } catch (e: Exception) {
                "UNKNOWN"
            }
            SourcePackage(
                packageId = "pkg_\${file.name}",
                relativePath = file.relativeTo(foundDir).path,
                fileName = file.name,
                sizeBytes = file.length(),
                sha256 = sha256,
                containerType = ContainerType.PAK,
                parseStatus = ParseStatus.UNSUPPORTED, // Will be updated by extractor
                parseErrorCodes = emptyList(),
                extractorPlugin = "none",
                discoveredEntityCount = 0,
                modifiedTime = Instant.ofEpochMilli(file.lastModified())
            )
        }
        
        val rootFingerprint = if (sourcePackages.isNotEmpty()) {
            hashString(sourcePackages.sortedBy { it.relativePath }.joinToString(",") { it.sha256 })
        } else {
            "EMPTY"
        }

        return GameSourceSnapshot(
            snapshotId = "snap_\${Instant.now().toEpochMilli()}",
            gameVersionLabel = "UNKNOWN", // Would require parsing executable or config
            buildIdentifier = "UNKNOWN",
            platformDistribution = PlatformDistribution.UNKNOWN,
            createdAtUtc = Instant.now(),
            extractorVersion = "0.1.0",
            normalizerVersion = "0.1.0",
            rulesetVersion = "0.1.0",
            sourcePackages = sourcePackages,
            sourceRootFingerprint = rootFingerprint,
            canonicalOutputHash = "PENDING",
            status = SnapshotStatus.RESEARCH,
            notes = listOf("Found \${pakFiles.size} pak files in \${foundDir.absolutePath}")
        )
    }

    private fun hashFile(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { fis ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (fis.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
    
    private fun hashString(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        return digest.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}
