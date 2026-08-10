package com.example.core.schema

data class ExactItemRoll(
    val itemDefinitionId: String,
    val power: Int,
    val rarity: String,
    val gilded: Boolean,
    val gildedEnchantment: AppliedEnchantment?,
    val normalSlots: List<EnchantmentOfferSlot>,
    val intrinsicProperties: List<String>,
    val sourceContext: String?,
    val legalityResult: Any?
)

data class EnchantmentOfferSlot(
    val slotIndex: Int,
    val offeredEnchantmentIds: List<String>,
    val selectedEnchantmentId: String?,
    val selectedTier: Int?,
    val slotGenerationMetadata: String?
)

enum class EnchantmentOrigin {
    NORMAL_SLOT, GILDED, BUILT_IN, SPECIAL
}

data class AppliedEnchantment(
    val enchantmentId: String,
    val tier: Int,
    val origin: EnchantmentOrigin,
    val effectiveTier: Int,
    val activationState: String
)
