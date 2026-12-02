package linter.rule

import common.model.diagnostic.Diagnostic
import common.model.diagnostic.severity.Warning
import common.model.node.Node
import common.model.node.PrintlnStatementNode
import linter.model.lint.Lint
import linter.model.rule.MandatoryIdentifierOrLiteralInPrintlnRule

internal class SimplePrintlnArgumentCheck(
    private val enforce: Boolean,
) : AstLintRule {

    override fun check(
        node: Node,
    ): List<Diagnostic> {
        if (!enforce) return emptyList()

        if (node is Node.Composite && node.type == PrintlnStatementNode) {
            if (node.children.size >= 3) {
                val argument = node.children.toList()[2]

                if (argument.type !in simpleArgumentTypes) {
                    return listOf(
                        Lint(
                            message = "println() must take an identifier or literal argument",
                            span = argument.span,
                            rule = MandatoryIdentifierOrLiteralInPrintlnRule,
                            severity = Warning,
                        ),
                    )
                }
            }
        }
        return emptyList()
    }
}
