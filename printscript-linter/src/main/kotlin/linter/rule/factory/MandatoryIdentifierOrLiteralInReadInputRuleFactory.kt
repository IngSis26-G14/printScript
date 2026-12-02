package linter.rule.factory

import common.model.rule.BooleanRuleValue
import common.model.rule.Rule
import common.model.rule.RuleType
import linter.model.rule.MandatoryIdentifierOrLiteralInReadInputRule
import linter.rule.AstLintRule
import linter.rule.SimpleReadInputArgumentCheck
import linter.table.RuleFactory

internal class MandatoryIdentifierOrLiteralInReadInputRuleFactory : RuleFactory {
    override val ruleType: RuleType = MandatoryIdentifierOrLiteralInReadInputRule

    override fun create(rule: Rule): AstLintRule {
        val enforce = (rule.value as BooleanRuleValue).value
        return SimpleReadInputArgumentCheck(enforce)
    }
}
