package interpreter.internal.table

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.value.Value
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import interpreter.internal.model.expression.Expression
import interpreter.internal.model.statement.Statement
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.util.semanticError

internal interface InterpreterTable {
    val statements: Collection<Statement>
    val expressions: Collection<Expression>

    fun dispatchStatement(
        node: Node,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic> {
        val statement = statements.firstOrNull { it.type == node.type }
            ?: return semanticError("Unsupported statement '${node.type}'", node.span)
        return statement.execute(node, this, context)
    }

    fun dispatchExpression(
        node: Node,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val expression = expressions.firstOrNull { it.type == node.type }
            ?: return semanticError("Unsupported expression '${node.type}'", node.span)
        return expression.evaluate(node, this, context, expectedType)
    }
}
