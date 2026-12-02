package linter.rule

import common.model.diagnostic.Diagnostic
import common.model.diagnostic.severity.Warning
import common.model.node.IdentifierNode
import common.model.node.Node
import linter.model.lint.Lint
import linter.model.rule.IdentifierFormatRule

internal class IdentifierFormatCheck(
    private val formatName: String,
    private val regex: Regex,
) : AstLintRule {

    override fun check(
        node: Node,
    ): List<Diagnostic> {
        if (node !is Node.Leaf || node.type != IdentifierNode) {
            return emptyList()
        }

        val identifier = node.value.format()
        val isValid = regex.matches(identifier)

        return if (isValid) {
            emptyList()
        } else {
            listOf(
                Lint(
                    message = "Identifier '$identifier' does not follow $formatName format",
                    span = node.span,
                    rule = IdentifierFormatRule,
                    severity = Warning,
                ),
            )
        }
    }
}
