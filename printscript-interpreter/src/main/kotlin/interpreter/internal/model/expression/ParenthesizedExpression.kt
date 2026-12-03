package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.LeftParenthesisNode
import common.model.node.Node
import common.model.node.ParenthesizedExpressionNode
import common.model.node.RightParenthesisNode
import common.model.value.Value
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.malformed

internal class ParenthesizedExpression : Expression {
    override val type = ParenthesizedExpressionNode

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val inner = node.childList()
            ?.firstOrNull { it.type != LeftParenthesisNode && it.type != RightParenthesisNode }
            ?: return malformed(node)
        return table.dispatchExpression(inner, context, expectedType)
    }
}
