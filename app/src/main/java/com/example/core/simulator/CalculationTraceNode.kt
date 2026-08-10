package com.example.core.simulator

import com.example.core.normalizer.EvidenceRef

data class CalculationTraceNode(
    val traceId: String,
    val label: String,
    val operation: String,
    val inputNodes: List<CalculationTraceNode>,
    val sourceEntityIds: List<String>,
    val sourceEffectIds: List<String>,
    val formulaId: String?,
    val rawValue: Double,
    val finalValue: Double,
    val unit: String,
    val stage: String,
    val assumptions: List<String>,
    val confidence: String,
    val evidenceRefs: List<EvidenceRef>,
    val children: List<CalculationTraceNode>
)
