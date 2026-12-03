package interpreter.internal.model.statement

import common.model.diagnostic.Diagnostic
import common.model.node.LeftParenthesisNode
import common.model.node.Node
import common.model.node.PrintlnKeywordNode
import common.model.node.PrintlnStatementNode
import common.model.node.RightParenthesisNode
import common.model.node.SemicolonNode
import common.model.value.type.StringValueType
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.malformed

internal class PrintlnStatement : Statement {
    override val type = PrintlnStatementNode

    private val syntax = setOf(PrintlnKeywordNode, LeftParenthesisNode, RightParenthesisNode, SemicolonNode)

    override fun execute(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        val expression = children.firstOrNull { it.type !in syntax }
        val text = if (expression == null) {
            ""
        } else {
            table.dispatchExpression(expression, context, StringValueType)
                .getOrElse { return Outcome.Error(it) }
                .format()
        }
        context.output.write(sequenceOf(text))
        return Outcome.Ok(Unit)
    }
}
