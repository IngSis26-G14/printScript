package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.node.StringLiteralNode
import common.model.value.StringValue
import common.model.value.Value
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.leafText
import interpreter.internal.util.malformed

/** String leaves keep their source quotes (the formatter needs them); they are removed here. */
internal class StringLiteralExpression : Expression {
    override val type = StringLiteralNode

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val raw = node.leafText() ?: return malformed(node)
        val quoted = raw.length >= 2 && raw.first() == raw.last() && raw.first() in QUOTES
        val value = if (quoted) raw.substring(1, raw.lastIndex) else raw
        return Outcome.Ok(StringValue(value))
    }

    private companion object {
        const val QUOTES = "\"'"
    }
}
