package com.territory.tools.detekt

import dev.detekt.api.RuleName
import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

/** Набір правил `determinism` (CLAUDE.md правило 2). */
class DeterminismRuleSetProvider : RuleSetProvider {
    override val ruleSetId: RuleSetId = RuleSetId("determinism")

    override fun instance(): RuleSet =
        RuleSet(
            ruleSetId,
            mapOf(RuleName("DeterminismViolation") to ::DeterminismViolation),
        )
}
