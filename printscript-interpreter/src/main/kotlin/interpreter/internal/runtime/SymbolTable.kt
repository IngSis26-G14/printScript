package interpreter.internal.runtime

import common.model.value.Value
import common.model.value.type.ValueType

internal data class Variable(
    val declaredType: ValueType,
    val value: Value?,
    val isMutable: Boolean,
)

// StatementExecutor validates declarations and assignments before updating this state.
internal class SymbolTable {
    private val variables = mutableMapOf<String, Variable>()

    fun find(name: String): Variable? = variables[name]

    fun declare(name: String, type: ValueType, value: Value?, isMutable: Boolean) {
        variables[name] = Variable(type, value, isMutable)
    }

    fun assign(name: String, value: Value) {
        val current = checkNotNull(variables[name]) { "Assignment must refer to a declared variable" }
        variables[name] = current.copy(value = value)
    }
}
