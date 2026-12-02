package linter.table

import common.model.rule.Rule
import common.model.rule.RuleType
import linter.rule.AstLintRule

internal interface RuleFactory {
    val ruleType: RuleType
    fun create(rule: Rule): AstLintRule
}
