package interpreter.internal.model.statement

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.node.NodeType
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable

internal interface Statement {
    val type: NodeType

    fun execute(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
    ): Outcome<Unit, Diagnostic>
}
