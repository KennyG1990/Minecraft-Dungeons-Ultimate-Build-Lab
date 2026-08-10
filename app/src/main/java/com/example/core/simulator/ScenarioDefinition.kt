package com.example.core.simulator

data class EnemyProfile(
    val id: String,
    val healthExpression: Any,
    val defenseResistanceModel: String,
    val tags: List<String>,
    val enchanted: Boolean,
    val boss: Boolean,
    val attackRate: Any,
    val attackDamage: Any,
    val distanceBehavior: String,
    val statusImmunities: List<String>,
    val crowdControlResponse: String,
    val spawnWeight: Double
)

data class ScenarioDefinition(
    val id: String,
    val name: String,
    val durationSeconds: Double,
    val enemyProfiles: List<EnemyProfile>,
    val spawnModel: String,
    val averageActiveEnemyCount: Double,
    val averageAoeTargets: Double,
    val distanceModel: String,
    val incomingAttackModel: String,
    val incomingDamageModel: String,
    val playerActionPolicy: String,
    val artifactPolicy: String,
    val rollPolicy: String,
    val potionPolicy: String,
    val initialHealthFraction: Double,
    val initialSouls: Double,
    val initialAmmo: Double,
    val bossMode: Boolean,
    val enchantedMode: Boolean,
    val movementUptime: Double,
    val petUptime: Double,
    val randomSeedPolicy: String,
    val approximationFlags: List<String>
)
