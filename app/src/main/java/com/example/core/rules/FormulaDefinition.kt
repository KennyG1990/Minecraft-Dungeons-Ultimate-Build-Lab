package com.example.core.rules

import com.example.core.normalizer.EvidenceRef

data class FormulaDefinition(
    val id: String,
    val ast: ValueExpr,
    val inputSchema: Map<String, String>, // varName -> unit
    val outputUnit: String,
    val validDomain: String?,
    val roundingRule: String,
    val clampRule: String,
    val lookupTableId: String?,
    val interpolationPolicy: String?,
    val evidence: List<EvidenceRef>,
    val confidence: String,
    val testVectors: List<Any>,
    val notes: List<String>
)
