package linter.rule.factory

import common.model.rule.Rule
import common.model.rule.RuleType
import common.model.rule.StringRuleValue
import linter.model.rule.IdentifierFormatRule
import linter.rule.AstLintRule
import linter.rule.IdentifierFormatCheck
import linter.table.RuleFactory

internal class IdentifierFormatRuleFactory : RuleFactory {
    override val ruleType: RuleType = IdentifierFormatRule

    private val formatPatterns = mapOf(
        "snake case" to Regex("^[a-z]+(?:_[a-z0-9]+)*$"),
        "camel case" to Regex("^[a-z][a-zA-Z0-9]*$"),
    )

    override fun create(rule: Rule): AstLintRule {
        val format = (rule.value as StringRuleValue).value.lowercase()
        val regex = formatPatterns[format] ?: throw IllegalArgumentException("Unknown identifier format '$format'")
        return IdentifierFormatCheck(format, regex)
    }
}
