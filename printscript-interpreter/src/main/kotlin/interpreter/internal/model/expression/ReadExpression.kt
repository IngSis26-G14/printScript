package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.value.StringValue
import common.model.value.Value
import common.model.value.transformer.ValueTransformer
import common.model.value.type.StringValueType
import common.model.value.type.ValueType
import common.type.option.Option
import common.type.outcome.Outcome
import common.type.outcome.getOrElse
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.table.InterpreterTable
import interpreter.internal.util.childList
import interpreter.internal.util.malformed
import interpreter.internal.util.runtimeError
import interpreter.internal.util.semanticError

/**
 * Shared flow of `readInput(...)`/`readEnv(...)`: evaluate the string argument, obtain the raw text
 * from the source of each subclass, and convert it to the type expected by the surrounding statement
 * using [transformers].
 */
internal abstract class ReadExpression(
    private val transformers: Map<ValueType, Collection<ValueTransformer>>,
) : Expression {

    protected abstract fun read(
        argument: String,
        node: Node,
        context: ExecutionContext,
    ): Outcome<String, Diagnostic>

    override fun evaluate(
        node: Node,
        table: InterpreterTable,
        context: ExecutionContext,
        expectedType: ValueType,
    ): Outcome<Value, Diagnostic> {
        val argumentNode = node.childList()?.getOrNull(ARGUMENT_INDEX) ?: return malformed(node)
        val argument = table.dispatchExpression(argumentNode, context, StringValueType)
            .getOrElse { return Outcome.Error(it) }
        if (argument !is StringValue) {
            return semanticError("Read argument must be a string", argumentNode.span)
        }

        val raw = read(argument.value, node, context).getOrElse { return Outcome.Error(it) }
        return convert(raw, expectedType)
            ?.let { Outcome.Ok(it) }
            ?: runtimeError("Cannot convert read value to '${expectedType.name}'", node.span)
    }

    private fun convert(raw: String, expectedType: ValueType): Value? =
        transformers[expectedType].orEmpty().firstNotNullOfOrNull { transformer ->
            (transformer.parse(raw) as? Option.Some)?.value
        }

    private companion object {
        const val ARGUMENT_INDEX = 2
    }
}
