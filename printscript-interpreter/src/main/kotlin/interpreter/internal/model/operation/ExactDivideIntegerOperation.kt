package interpreter.internal.model.operation

import common.model.value.FloatValue
import common.model.value.IntegerValue
import common.model.value.Value
import common.model.value.operation.BinaryValueOperation
import common.model.value.operation.OperationResult
import common.model.value.type.NumberValueType
import common.model.value.type.ValueType

/**
 * Integer division that keeps an integer when the division is exact (`12 / 4` -> `3`)
 * and falls back to a decimal otherwise (`5 / 2` -> `2.5`).
 */
internal object ExactDivideIntegerOperation : BinaryValueOperation {
    override val symbol = "/"
    override val resultType = NumberValueType

    override fun supports(lhs: ValueType, rhs: ValueType): Boolean =
        lhs == NumberValueType && rhs == NumberValueType

    override fun apply(lhs: Value, rhs: Value): OperationResult = when {
        lhs !is IntegerValue || rhs !is IntegerValue -> OperationResult.Unsupported
        rhs.value == 0 -> OperationResult.Error("Division by zero")
        lhs.value % rhs.value == 0 -> OperationResult.Ok(IntegerValue(lhs.value / rhs.value))
        else -> OperationResult.Ok(FloatValue(lhs.value.toFloat() / rhs.value.toFloat()))
    }
}
