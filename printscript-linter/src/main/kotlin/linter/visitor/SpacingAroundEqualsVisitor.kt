package linter.visitor

import common.model.diagnostic.Diagnostic
import common.model.diagnostic.severity.Warning
import common.model.node.AssignNode
import common.model.node.Node
import common.model.span.Span
import common.model.trivia.Trivia
import common.model.value.NoneValue
import common.model.value.Value
import common.model.visitor.Visitor
import common.model.visitor.VisitorTable
import common.type.outcome.Outcome
import linter.model.lint.Lint
import linter.model.rule.SpacingAroundEqualsRule

internal class SpacingAroundEqualsVisitor(private val enforce: Boolean) : Visitor {
    override fun visit(node: Node.Leaf, table: VisitorTable): Outcome<Value, Diagnostic> =
        Outcome.Ok(node.value)

    override fun visit(node: Node.Composite, table: VisitorTable): Outcome<Value, Diagnostic> =
        diagnostics(node).firstOrNull()?.let { Outcome.Error(it) } ?: Outcome.Ok(NoneValue)

    fun diagnostics(node: Node.Composite): List<Diagnostic> {
        if (!enforce) return emptyList()
        val children = node.children.toList()
        val index = children.indexOfFirst { it is Node.Leaf && it.type == AssignNode }
        if (index < 0) return emptyList()
        val assignment = children[index] as Node.Leaf
        val previous = children.getOrNull(index - 1)?.lastLeaf()
        val next = children.getOrNull(index + 1)?.firstLeaf()
        val before = previous?.trailing.orEmpty() + assignment.leading
        val after = assignment.trailing + next?.leading.orEmpty()
        return listOfNotNull(
            checkSpacing(before, assignment.span, "before"),
            checkSpacing(after, assignment.span, "after"),
        )
    }

    private fun checkSpacing(trivia: Collection<Trivia>, assignment: Span, side: String): Diagnostic? {
        val text = trivia.joinToString("") { it.lexeme }
        if (text == " ") return null
        val span = if (text.isEmpty()) {
            val position = if (side == "before") assignment.start else assignment.end
            Span(position, position)
        } else if (text.all { it == ' ' }) {
            // Keep the first space and underline only the surplus characters.
            val start = trivia.first().span.start
            Span(start.copy(column = start.column + 1, index = start.index + 1), trivia.last().span.end)
        } else {
            Span(trivia.first().span.start, trivia.last().span.end)
        }
        return Lint(
            message = "Assignment '=' must have exactly one space $side it",
            span = span,
            rule = SpacingAroundEqualsRule,
            severity = Warning,
        )
    }

    private fun Node.firstLeaf(): Node.Leaf? = when (this) {
        is Node.Leaf -> this
        is Node.Composite -> children.firstOrNull()?.firstLeaf()
    }

    private fun Node.lastLeaf(): Node.Leaf? = when (this) {
        is Node.Leaf -> this
        is Node.Composite -> children.lastOrNull()?.lastLeaf()
    }
}
