package com.example.core.compiler

import com.example.core.schema.*
import com.example.core.rules.FormulaDefinition
import com.example.core.normalizer.*
import java.time.Instant

data class CompiledSnapshot(
    val snapshotId: String,
    val gameSourceSnapshotId: String,
    val schemaVersion: Int,
    val rulesetVersion: String,
    val generatedAt: Instant,
    val contentHash: String,
    
    val entities: Map<String, CanonicalEntityBase>,
    val effects: Map<String, EffectDefinition>,
    val formulas: Map<String, FormulaDefinition>,
    // Other registries like curves, legality rules, etc.
    
    val compatibilityMetadata: Map<String, Any>
)
