package interpreter.internal.model.transformer

import common.model.value.FloatValue
import common.model.value.Value
import common.model.value.transformer.ValueTransformer
import common.type.option.Option

/** Ignores surrounding whitespace in the read text (strings are read verbatim and do not use it). */
internal class TrimmedValueTransformer(
    private val delegate: ValueTransformer,
) : ValueTransformer {
    override fun parse(input: String): Option<Value> = delegate.parse(input.trim())
}

/** Rejects `NaN` and `Infinity`, which Kotlin parses as floats but are not PrintScript numbers. */
internal class FiniteValueTransformer(
    private val delegate: ValueTransformer,
) : ValueTransformer {
    override fun parse(input: String): Option<Value> = when (val result = delegate.parse(input)) {
        is Option.Some -> {
            val value = result.value
            if (value is FloatValue && !value.value.isFinite()) Option.None else result
        }
        is Option.None -> result
    }
}
