package interpreter.internal.model.expression

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.node.ReadEnvExpressionNode
import common.model.value.transformer.ValueTransformer
import common.model.value.type.ValueType
import common.type.option.Option
import common.type.outcome.Outcome
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.util.runtimeError

/** Reads the environment variable named by the argument. */
internal class ReadEnvExpression(
    transformers: Map<ValueType, Collection<ValueTransformer>>,
) : ReadExpression(transformers) {
    override val type = ReadEnvExpressionNode

    override fun read(
        argument: String,
        node: Node,
        context: ExecutionContext,
    ): Outcome<String, Diagnostic> = when (val value = context.env.read(argument)) {
        is Option.Some -> Outcome.Ok(value.value.format())
        is Option.None -> runtimeError("Environment variable '$argument' is not defined", node.span)
    }
}
