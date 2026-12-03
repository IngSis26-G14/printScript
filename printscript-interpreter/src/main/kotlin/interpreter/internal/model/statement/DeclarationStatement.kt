package interpreter.internal.model.statement

import common.model.diagnostic.Diagnostic
import common.model.node.AssignNode
import common.model.node.ColonNode
import common.model.node.IdentifierNode
import common.model.node.Node
import common.model.node.NodeType
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.leafText
import interpreter.internal.util.malformed
import interpreter.internal.util.semanticError

/** Executes `let` and `const` declarations; [types] maps type-annotation nodes to runtime types. */
internal class DeclarationStatement(
    override val type: NodeType,
    private val types: Map<NodeType, ValueType>,
    private val isMutable: Boolean,
) : Statement {

    override fun execute(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        val identifier = children.firstOrNull { it.type == IdentifierNode } ?: return malformed(node)
        val name = identifier.leafText() ?: return malformed(node)
        val annotation = children.getOrNull(children.indexOfFirst { it.type == ColonNode } + 1)
            ?: return malformed(node)
        val declaredType = types[annotation.type]
            ?: return semanticError(
                "Type '${annotation.leafText() ?: annotation.type}' is not supported in this version",
                annotation.span,
            )

        if (context.symbols.find(name) != null) {
            return semanticError("Variable '$name' is already declared", identifier.span)
        }

        val assignIndex = children.indexOfFirst { it.type == AssignNode }
        if (assignIndex < 0) {
            if (!isMutable) return malformed(node)
            context.symbols.declare(name, declaredType, null, isMutable)
            return Outcome.Ok(Unit)
        }

        val expression = children.getOrNull(assignIndex + 1) ?: return malformed(node)
        val value = table.dispatchExpression(expression, context, declaredType)
            .getOrElse { return Outcome.Error(it) }
        if (value.type != declaredType) {
            return semanticError(
                "Cannot initialize '$name' of type '${declaredType.name}' with '${value.type.name}'",
                expression.span,
            )
        }
        context.symbols.declare(name, declaredType, value, isMutable)
        return Outcome.Ok(Unit)
    }
}
