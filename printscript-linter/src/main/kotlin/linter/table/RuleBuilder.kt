package linter.table

import common.model.diagnostic.Diagnostic
import common.model.rule.Rule
import common.type.outcome.Outcome
import linter.model.error.ConfigurationError
import linter.rule.AstLintRule

internal interface RuleBuilder {

    val factories: Map<String, RuleFactory>

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    fun build(rules: Collection<Rule>): Outcome<List<AstLintRule>, Diagnostic> {
        val checks = mutableListOf<AstLintRule>()

        for (rule in rules) {
            val factory = factories[rule.signature]
                ?: return Outcome.Error(ConfigurationError("Unknown rule '${rule.signature}'"))
            try {
                checks.add(factory.create(rule))
            } catch (e: IllegalArgumentException) {
                return Outcome.Error(ConfigurationError(e.message ?: "Invalid rule value"))
            } catch (e: ClassCastException) {
                val type = rule.value.type()
                val message = "Rule '${rule.signature}' value has invalid type '$type'"
                return Outcome.Error(ConfigurationError(message))
            }
        }

        return Outcome.Ok(checks)
    }
}
