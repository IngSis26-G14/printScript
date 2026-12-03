package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.node.NodeType
import common.model.node.UnaryOperationNode
import common.model.value.Value
import common.model.value.operation.OperationResult
import common.model.value.operation.UnaryValueOperation
import common.model.value.type.NumberValueType
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.malformed
import interpreter.internal.util.runtimeError
import interpreter.internal.util.semanticError

/** [operations] maps each operator node to the candidate operations, tried in order. */
internal class UnaryOperationExpression(
    private val operations: Map<NodeType, Collection<UnaryValueOperation>>,
) : Expression {
    override val type = UnaryOperationNode

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        if (children.size != 2) return malformed(node)
        val (operator, operand) = children
        val candidates = operations[operator.type]
            ?: return semanticError("Unsupported unary operator", operator.span)

        val value = table.dispatchExpression(operand, context, NumberValueType)
            .getOrElse { return Outcome.Error(it) }

        for (operation in candidates) {
            when (val result = operation.apply(value)) {
                is OperationResult.Ok -> return Outcome.Ok(result.value)
                is OperationResult.Error -> return runtimeError(result.message, operator.span)
                is OperationResult.Unsupported -> continue
            }
        }
        return semanticError("Unary operators require a number, got '${value.type.name}'", operand.span)
    }
}
