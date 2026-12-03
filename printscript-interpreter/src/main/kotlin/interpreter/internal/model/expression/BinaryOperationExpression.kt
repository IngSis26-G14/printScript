package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.BinaryOperationExpressionNode
import common.model.node.Node
import common.model.node.NodeType
import common.model.node.PlusNode
import common.model.value.Value
import common.model.value.operation.BinaryValueOperation
import common.model.value.operation.OperationResult
import common.model.value.type.NumberValueType
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.leafText
import interpreter.internal.util.malformed
import interpreter.internal.util.runtimeError
import interpreter.internal.util.semanticError

/** [operations] maps each operator node to the candidate operations, tried in order. */
internal class BinaryOperationExpression(
    private val operations: Map<NodeType, Collection<BinaryValueOperation>>,
) : Expression {
    override val type = BinaryOperationExpressionNode

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        if (children.size != 3) return malformed(node)
        val (lhs, operator, rhs) = children
        val symbol = operator.leafText() ?: operator.type.toString()
        val candidates = operations[operator.type]
            ?: return semanticError("Unsupported binary operator '$symbol'", operator.span)

        // Only '+' can produce a non-number, so only its operands inherit the expected type.
        val operandType = if (operator.type == PlusNode) expectedType else NumberValueType
        val left = table.dispatchExpression(lhs, context, operandType).getOrElse { return Outcome.Error(it) }
        val right = table.dispatchExpression(rhs, context, operandType).getOrElse { return Outcome.Error(it) }

        for (operation in candidates) {
            when (val result = operation.apply(left, right)) {
                is OperationResult.Ok -> return Outcome.Ok(result.value)
                is OperationResult.Error -> return runtimeError(result.message, operator.span)
                is OperationResult.Unsupported -> continue
            }
        }
        return semanticError(
            "Operator '$symbol' cannot be applied to '${left.type.name}' and '${right.type.name}'",
            operator.span,
        )
    }
}
