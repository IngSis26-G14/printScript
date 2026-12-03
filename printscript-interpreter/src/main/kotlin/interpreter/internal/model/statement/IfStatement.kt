package interpreter.internal.model.statement

import common.model.diagnostic.Diagnostic
import common.model.node.BlockNode
import common.model.node.ElseBlockNode
import common.model.node.IfStatementNode
import common.model.node.Node
import common.model.value.BooleanValue
import common.model.value.type.BooleanValueType
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.malformed
import interpreter.internal.util.semanticError

internal class IfStatement : Statement {
    override val type = IfStatementNode

    override fun execute(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        val condition = children.getOrNull(CONDITION_INDEX) ?: return malformed(node)
        val value = table.dispatchExpression(condition, context, BooleanValueType)
            .getOrElse { return Outcome.Error(it) }
        if (value !is BooleanValue) {
            return semanticError("If condition must be a boolean", condition.span)
        }

        if (value.value) {
            val thenBlock = children.firstOrNull { it.type == BlockNode } ?: return malformed(node)
            return table.dispatchStatement(thenBlock, context)
        }

        val elseBlock = children.firstOrNull { it.type == ElseBlockNode } ?: return Outcome.Ok(Unit)
        val body = elseBlock.childList()?.firstOrNull { it.type == BlockNode } ?: return malformed(elseBlock)
        return table.dispatchStatement(body, context)
    }

    private companion object {
        const val CONDITION_INDEX = 2
    }
}
