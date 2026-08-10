package com.example.core.source

import java.time.Instant

enum class PlatformDistribution {
    PC_LAUNCHER, WINDOWS_STORE, STEAM, XBOX, PLAYSTATION, SWITCH, OTHER, UNKNOWN
}

enum class SnapshotStatus {
    RESEARCH, CANDIDATE, PRODUCTION
}

data class GameSourceSnapshot(
    val snapshotId: String,
    val gameId: String = "minecraft_dungeons_1",
    val gameVersionLabel: String?,
    val buildIdentifier: String?,
    val platformDistribution: PlatformDistribution,
    val createdAtUtc: Instant,
    val extractorVersion: String,
    val normalizerVersion: String,
    val rulesetVersion: String,
    val sourcePackages: List<SourcePackage>,
    val sourceRootFingerprint: String,
    val canonicalOutputHash: String,
    val status: SnapshotStatus,
    val notes: List<String>
)
