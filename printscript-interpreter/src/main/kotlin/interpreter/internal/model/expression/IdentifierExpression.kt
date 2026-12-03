package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.IdentifierNode
import common.model.node.Node
import common.model.value.Value
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.leafText
import interpreter.internal.util.malformed
import interpreter.internal.util.semanticError

internal class IdentifierExpression : Expression {
    override val type = IdentifierNode

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val name = node.leafText() ?: return malformed(node)
        val variable = context.symbols.find(name)
            ?: return semanticError("Variable '$name' is not declared", node.span)
        val value = variable.value
            ?: return semanticError("Variable '$name' has not been initialized", node.span)
        return Outcome.Ok(value)
    }
}
