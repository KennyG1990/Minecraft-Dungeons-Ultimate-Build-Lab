package com.example.core.schema

import com.example.core.normalizer.EvidenceRef

enum class StackingMode {
    ADDITIVE, MULTIPLICATIVE, MULTIPLICATIVE_REMAINING, HIGHEST_ONLY, LOWEST_ONLY, REPLACE,
    INDEPENDENT_INSTANCES, INDEPENDENT_PROBABILITY, REFRESH_DURATION, EXTEND_DURATION,
    STACK_COUNT, CAPPED_ADDITIVE, CAPPED_MULTIPLICATIVE, CUSTOM_VERIFIED
}

data class StackingSpec(
    val stackGroupId: String,
    val mode: StackingMode,
    val maxStacks: Int?,
    val refreshPolicy: String,
    val durationPolicy: String,
    val aggregationFormulaRef: String?,
    val applicationStage: String,
    val instanceIdentity: String,
    val crossSourceBehavior: String,
    val evidence: List<EvidenceRef>
)
