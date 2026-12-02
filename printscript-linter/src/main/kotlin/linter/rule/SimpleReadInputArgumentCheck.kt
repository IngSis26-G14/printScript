package linter.rule

import common.model.diagnostic.Diagnostic
import common.model.diagnostic.severity.Warning
import common.model.node.Node
import common.model.node.ReadInputExpressionNode
import linter.model.lint.Lint
import linter.model.rule.MandatoryIdentifierOrLiteralInReadInputRule

internal class SimpleReadInputArgumentCheck(
    private val enforce: Boolean,
) : AstLintRule {

    override fun check(
        node: Node,
    ): List<Diagnostic> {
        if (!enforce) return emptyList()

        if (node is Node.Composite && node.type == ReadInputExpressionNode) {
            if (node.children.size >= 3) {
                val argument = node.children.toList()[2]

                if (argument.type !in simpleArgumentTypes) {
                    return listOf(
                        Lint(
                            message = "readInput() must take an identifier or literal argument",
                            span = argument.span,
                            rule = MandatoryIdentifierOrLiteralInReadInputRule,
                            severity = Warning,
                        ),
                    )
                }
            }
        }
        return emptyList()
    }
}
