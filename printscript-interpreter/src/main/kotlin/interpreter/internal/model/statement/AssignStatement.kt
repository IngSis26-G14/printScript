package interpreter.internal.model.statement

import common.model.diagnostic.Diagnostic
import common.model.node.AssignNode
import common.model.node.AssignStatementNode
import common.model.node.IdentifierNode
import common.model.node.Node
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.leafText
import interpreter.internal.util.malformed
import interpreter.internal.util.semanticError

internal class AssignStatement : Statement {
    override val type = AssignStatementNode

    override fun execute(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        val identifier = children.firstOrNull { it.type == IdentifierNode } ?: return malformed(node)
        val name = identifier.leafText() ?: return malformed(node)
        val variable = context.symbols.find(name)
            ?: return semanticError("Variable '$name' is not declared", identifier.span)
        if (!variable.isMutable) {
            return semanticError("Cannot reassign constant '$name'", identifier.span)
        }

        val assignIndex = children.indexOfFirst { it.type == AssignNode }
        val expression = children.getOrNull(assignIndex + 1) ?: return malformed(node)
        val value = table.dispatchExpression(expression, context, variable.declaredType)
            .getOrElse { return Outcome.Error(it) }
        if (value.type != variable.declaredType) {
            return semanticError(
                "Cannot assign '${value.type.name}' to '$name' of type '${variable.declaredType.name}'",
                expression.span,
            )
        }
        context.symbols.assign(name, value)
        return Outcome.Ok(Unit)
    }
}
