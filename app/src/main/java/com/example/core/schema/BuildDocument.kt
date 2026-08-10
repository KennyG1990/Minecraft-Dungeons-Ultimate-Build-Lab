package com.example.core.schema

import java.time.Instant

data class ItemInstance(
    val definitionId: String,
    val power: Int,
    val rarity: String,
    val gilded: Boolean,
    val gildedEnchantment: Any?, // AppliedEnchantment
    val normalSlots: List<Any>, // EnchantmentOfferSlot
    val intrinsicRollProperties: List<String>,
    val sourceContext: String?,
    val inventoryRef: String?
)

data class ArtifactInstance(
    val definitionId: String,
    val power: Int
)

data class BuildDocument(
    val buildSchemaVersion: Int = 1,
    val gameSnapshotId: String,
    val rulesetVersion: String,
    val buildId: String,
    val name: String,
    val playerProfileRef: String?,
    val melee: ItemInstance?,
    val armor: ItemInstance?,
    val ranged: ItemInstance?,
    val artifacts: List<ArtifactInstance>, // Size exactly 3 usually
    val scenarioId: String,
    val notes: String,
    val createdAt: Instant,
    val updatedAt: Instant,
    val simulationSeed: Long?,
    val sandboxMode: Boolean,
    val validationSnapshot: Any?,
    val calculationSnapshotHash: String?
)
