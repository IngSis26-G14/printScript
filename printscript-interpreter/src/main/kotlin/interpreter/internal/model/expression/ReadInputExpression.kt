package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.node.ReadInputExpressionNode
import common.model.value.transformer.ValueTransformer
import common.model.value.type.ValueType
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext

/** Prints the prompt and reads one line from the input reader. */
internal class ReadInputExpression(
    transformers: Map<ValueType, Collection<ValueTransformer>>,
) : ReadExpression(transformers) {
    override val type = ReadInputExpressionNode

    override fun read(
        argument: String,
        node: Node,
        context: ExecutionContext,
    ): Outcome<String, Diagnostic> {
        context.output.write(sequenceOf(argument))
        val line = context.input.read().joinToString("").removeSuffix("\n").removeSuffix("\r")
        return Outcome.Ok(line)
    }
}
