package linter.rule.factory

import common.model.rule.BooleanRuleValue
import common.model.rule.Rule
import common.model.rule.RuleType
import linter.model.rule.MandatoryIdentifierOrLiteralInPrintlnRule
import linter.rule.AstLintRule
import linter.rule.SimplePrintlnArgumentCheck
import linter.table.RuleFactory

internal class MandatoryIdentifierOrLiteralInPrintlnRuleFactory : RuleFactory {
    override val ruleType: RuleType = MandatoryIdentifierOrLiteralInPrintlnRule

    override fun create(rule: Rule): AstLintRule {
        val enforce = (rule.value as BooleanRuleValue).value
        return SimplePrintlnArgumentCheck(enforce)
    }
}
