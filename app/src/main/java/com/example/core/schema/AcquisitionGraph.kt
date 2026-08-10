package com.example.core.schema

import com.example.core.normalizer.EvidenceRef

data class AcquisitionSource(
    val id: String,
    val sourceType: String, // mission | merchant | tower | ancient | event | special_reward | other
    val name: String,
    val availabilityCondition: String,
    val powerModel: String,
    val gildedRule: String,
    val dropTableRef: String?,
    val itemPoolRule: String,
    val costModel: String?,
    val progressionRequirements: List<String>,
    val dlcRequirements: List<String>,
    val evidence: List<EvidenceRef>,
    val confidence: String
)

data class MissionDefinition(
    val id: String,
    val difficultyAvailability: String,
    val normalDropPoolRule: String,
    val secretMissionRelationships: List<String>,
    val rewardSourceIds: List<String>,
    val dlcRequirement: String?
)

data class AncientDefinition(
    val id: String,
    val requiredRuneMultiset: Map<String, Int>,
    val dropPoolRule: String,
    val spawnEligibilityRule: String,
    val sourceContext: String,
    val evidence: List<EvidenceRef>
)

data class RuneDefinition(
    val id: String,
    val internalIdentity: String,
    val eligibleSacrificeRelationships: List<String>,
    val evidence: List<EvidenceRef>
)
