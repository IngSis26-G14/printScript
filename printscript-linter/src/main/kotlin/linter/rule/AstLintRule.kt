package linter.rule

import common.model.diagnostic.Diagnostic
import common.model.node.BooleanLiteralNode
import common.model.node.IdentifierNode
import common.model.node.Node
import common.model.node.NumberLiteralNode
import common.model.node.StringLiteralNode

internal fun interface AstLintRule {
    fun check(node: Node): List<Diagnostic>
}

internal val simpleArgumentTypes = setOf(
    IdentifierNode,
    NumberLiteralNode,
    StringLiteralNode,
    BooleanLiteralNode,
)
