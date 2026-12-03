package interpreter.internal.model.statement

import common.model.diagnostic.Diagnostic
import common.model.node.BlockNode
import common.model.node.LeftBraceNode
import common.model.node.Node
import common.model.node.RightBraceNode
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.malformed

internal class BlockStatement : Statement {
    override val type = BlockNode

    override fun execute(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic> {
        val children = node.childList() ?: return malformed(node)
        for (statement in children) {
            if (statement.type == LeftBraceNode || statement.type == RightBraceNode) continue
            val outcome = table.dispatchStatement(statement, context)
            if (outcome is Outcome.Error) return outcome
        }
        return Outcome.Ok(Unit)
    }
}
