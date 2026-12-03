package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.node.NodeType
import common.model.value.Value
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.malformed

/** Literals whose leaf already holds the runtime value (numbers, booleans). */
internal class LiteralExpression(override val type: NodeType) : Expression {

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val leaf = node as? Node.Leaf ?: return malformed(node)
        return Outcome.Ok(leaf.value)
    }
}
