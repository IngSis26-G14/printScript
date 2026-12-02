package linter.table

import common.model.diagnostic.Diagnostic
import common.model.rule.Rule
import common.type.outcome.Outcome
import linter.model.error.ConfigurationError
import linter.rule.AstLintRule

internal object RuleRegistry {

    private val builders: Map<String, Lazy<RuleBuilder>> = mapOf(
        "1.0" to lazy { PrintScriptV10 },
        "1.1" to lazy { PrintScriptV11 },
    )

    fun get(
        version: String,
        rules: Collection<Rule>,
    ): Outcome<List<AstLintRule>, Diagnostic> {
        val error = ConfigurationError("Unsupported language version '$version'")
        val lazyBuilder = builders[version.lowercase()] ?: return Outcome.Error(error)

        val builder = lazyBuilder.value
        return when (val rulesOutcome = builder.build(rules)) {
            is Outcome.Ok -> {
                Outcome.Ok(rulesOutcome.value)
            }
            is Outcome.Error -> Outcome.Error(rulesOutcome.error)
        }
    }
}
