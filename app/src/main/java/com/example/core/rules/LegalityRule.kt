package com.example.core.rules

import com.example.core.normalizer.EvidenceRef

enum class RuleScope {
    ITEM_DEFINITION, ITEM_ROLL, ENCHANTMENT_SLOT, GILDED, BUILD, ACQUISITION
}

enum class RuleSeverity {
    ERROR, WARNING, UNKNOWN
}

data class LegalityRule(
    val id: String,
    val scope: RuleScope,
    val condition: ConditionExpr,
    val violationCode: String,
    val severity: RuleSeverity,
    val userMessageTemplate: String,
    val evidence: List<EvidenceRef>,
    val confidence: String
)

enum class LegalityStatus {
    VALID, INVALID, CONSTRAINED, UNKNOWN
}

data class LegalityResult(
    val status: LegalityStatus,
    val violations: List<String>,
    val warnings: List<String>,
    val requiredConditions: List<String>,
    val possibleSources: List<String>,
    val impossibleReasons: List<String>,
    val evidenceRefs: List<EvidenceRef>
)
