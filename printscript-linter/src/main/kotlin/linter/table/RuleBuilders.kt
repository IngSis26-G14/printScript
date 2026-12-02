package linter.table

import linter.model.rule.IdentifierFormatRule
import linter.model.rule.MandatoryIdentifierOrLiteralInPrintlnRule
import linter.model.rule.MandatoryIdentifierOrLiteralInReadInputRule
import linter.rule.factory.IdentifierFormatRuleFactory
import linter.rule.factory.MandatoryIdentifierOrLiteralInPrintlnRuleFactory
import linter.rule.factory.MandatoryIdentifierOrLiteralInReadInputRuleFactory

internal object PrintScriptV10 : RuleBuilder {
    override val factories: Map<String, RuleFactory> = mapOf(
        IdentifierFormatRule.signature to IdentifierFormatRuleFactory(),
        MandatoryIdentifierOrLiteralInPrintlnRule.signature to
            MandatoryIdentifierOrLiteralInPrintlnRuleFactory(),
    )
}

internal object PrintScriptV11 : RuleBuilder {
    override val factories: Map<String, RuleFactory> = PrintScriptV10.factories + mapOf(
        MandatoryIdentifierOrLiteralInReadInputRule.signature to
            MandatoryIdentifierOrLiteralInReadInputRuleFactory(),
    )
}
