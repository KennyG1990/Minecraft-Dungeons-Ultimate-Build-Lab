package com.example.core.schema

data class ArmorMechanics(
    val itemId: String,
    val healthCurveId: String,
    val baseDamageReductionEffectIds: List<String>,
    val movementEffectIds: List<String>,
    val attackSpeedEffectIds: List<String>,
    val rangedEffectIds: List<String>,
    val artifactEffectIds: List<String>,
    val soulEffectIds: List<String>,
    val potionEffectIds: List<String>,
    val healingEffectIds: List<String>,
    val rollEffectIds: List<String>,
    val petEffectIds: List<String>,
    val auraEffectIds: List<String>,
    val mysteryPropertyProfileId: String?,
    val otherEffectIds: List<String>,
    val unknownMechanics: List<String>
)
