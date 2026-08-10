package com.example.core.schema

data class ChargeModel(
    val chargeTimeExpression: Any,
    val unchargedDamageExpression: Any,
    val chargedDamageExpression: Any,
    val partialChargeRule: String,
    val emittedEvents: List<String>,
    val interactionTags: List<String>
)

data class ProjectileDefinition(
    val id: String,
    val projectileSpeedExpression: Any?,
    val lifetimeExpression: Any?,
    val hitCountRule: String,
    val pierceRule: String,
    val ricochetRule: String,
    val childProjectileRule: String,
    val explosionRule: String,
    val damageLineagePolicy: String,
    val killCreditPolicy: String,
    val tags: List<String>
)

data class RangedWeaponMechanics(
    val itemId: String,
    val baseDamageCurveId: String,
    val fireIntervalExpression: Any,
    val chargeModelId: String?,
    val ammoModelId: String,
    val projectileDefinitionId: String,
    val projectilesPerShotExpression: Any,
    val spreadModel: String,
    val pierceModel: String,
    val ricochetModel: String,
    val explosionEffectIds: List<String>,
    val soulGatheringModel: String,
    val defaultDamageTags: List<String>,
    val mechanicalEffectIds: List<String>,
    val unknownMechanics: List<String>
)
