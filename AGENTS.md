<!-- universal-workflow:pointer:start -->
**Agent entry point** · Load [WORKFLOW.md](WORKFLOW.md) and the project adapter before work. The approved universal procedure supersedes older embedded summaries. Preserve local safety and release controls.
<!-- universal-workflow:pointer:end -->

# System Instructions for AI Agent

These instructions must be strictly followed when working on the Minecraft Dungeons Ultimate Build Lab.

## Absolute Rules
1. **NO HUMAN-MAINTAINED MASTER REGISTRY**: Do not manually list or define game items, weapons, enchantments, etc. They MUST be extracted dynamically through the extraction pipeline.
2. **NO LLM HALLUCINATED GAME DATA**: Do not assume values for mechanics, drop rates, weapon damage, etc. If the extractor does not provide it, mark it as `UNKNOWN`.
3. **MANDATORY COMPLETENESS GATE**: The `CompletenessAuditor` determines if the current extraction can be used for production. If there are unmapped items or parse failures, the state is `RESEARCH`, not `PRODUCTION`.
4. **NO EVAL/SCRIPT EXECUTION**: All game mechanic formulas must be parsed into the `ValueExpr` AST and evaluated by `FormulaEvaluator`. Do not use JavaScript or Python eval/compilation for formulas.
5. **RESPECT DEPENDENCY ORDER**: Work on foundations first. The Canonical Registry comes before UI implementation.

## Phase 0 Implementation Status
We have completed Phase 0 by implementing:
- Extractor interfaces (`ExtractorPlugin`, `RawAssetRecord`)
- Canonical Identity definitions (`CanonicalEntityBase`, `ItemDefinition`, `EnchantmentDefinition`)
- Reconcilitation gates (`CompletenessAuditor`, `CompletenessReport`)
- Formula Engine AST (`ConditionExpr`, `ValueExpr`, `FormulaEvaluator`)
- Unit tests to prove end-to-end slice and completeness gates.
