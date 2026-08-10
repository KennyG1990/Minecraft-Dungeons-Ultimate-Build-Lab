package com.example.core.rules

import com.example.core.schema.ExactItemRoll
import com.example.core.schema.BuildDocument

class LegalityEngine(private val evaluator: FormulaEvaluator) {

    fun validateItemRoll(roll: ExactItemRoll, rules: List<LegalityRule>): LegalityResult {
        val violations = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val evidenceRefs = mutableListOf<com.example.core.normalizer.EvidenceRef>()

        // For item rolls, build an environment
        val env = mapOf(
            "item.power" to roll.power.toDouble(),
            // In a complete implementation, this environment would be much richer,
            // populated from intrinsic properties, slot counts, etc.
        )

        for (rule in rules) {
            if (rule.scope == RuleScope.ITEM_ROLL || rule.scope == RuleScope.ITEM_DEFINITION || rule.scope == RuleScope.GILDED || rule.scope == RuleScope.ENCHANTMENT_SLOT) {
                // Legality conditions are evaluated such that if the condition is TRUE, 
                // it is a violation (i.e. condition describes the illegal state).
                // Or if it describes the *legal* state, we'd need to know. Let's assume it describes the violation.
                val isViolation = evaluator.evaluateCondition(rule.condition, env)
                
                if (isViolation) {
                    val message = formatMessage(rule.userMessageTemplate, roll, env)
                    if (rule.severity == RuleSeverity.ERROR) {
                        violations.add("[${rule.violationCode}] $message")
                    } else if (rule.severity == RuleSeverity.WARNING) {
                        warnings.add("[${rule.violationCode}] $message")
                    }
                    evidenceRefs.addAll(rule.evidence)
                }
            }
        }

        val status = if (violations.isNotEmpty()) {
            LegalityStatus.INVALID
        } else if (warnings.isNotEmpty()) {
            LegalityStatus.CONSTRAINED
        } else {
            LegalityStatus.VALID
        }

        return LegalityResult(
            status = status,
            violations = violations,
            warnings = warnings,
            requiredConditions = emptyList(),
            possibleSources = emptyList(),
            impossibleReasons = emptyList(),
            evidenceRefs = evidenceRefs.distinct()
        )
    }

    fun validateBuild(build: BuildDocument, rules: List<LegalityRule>): LegalityResult {
        // Similar to above, but across the entire build
        return LegalityResult(
            status = LegalityStatus.VALID,
            violations = emptyList(),
            warnings = emptyList(),
            requiredConditions = emptyList(),
            possibleSources = emptyList(),
            impossibleReasons = emptyList(),
            evidenceRefs = emptyList()
        )
    }

    private fun formatMessage(template: String, roll: ExactItemRoll, env: Map<String, Double>): String {
        // Mock template substitution
        var msg = template
        msg = msg.replace("{item.power}", roll.power.toString())
        return msg
    }
}
