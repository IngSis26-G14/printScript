package linter.visitor.factory

import common.model.rule.BooleanRuleValue
import common.model.rule.Rule
import common.model.rule.RuleType
import common.model.visitor.Visitor
import linter.model.rule.SpacingAroundEqualsRule
import linter.table.VisitorFactory
import linter.visitor.SpacingAroundEqualsVisitor

internal class SpacingAroundEqualsVisitorFactory : VisitorFactory {
    override val ruleType: RuleType = SpacingAroundEqualsRule

    override fun create(rule: Rule): Visitor =
        SpacingAroundEqualsVisitor((rule.value as BooleanRuleValue).value)
}
