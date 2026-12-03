package interpreter.internal.table

import common.type.option.Option

internal object InterpreterTableRegistry {
    private val tables: Map<String, Lazy<InterpreterTable>> = mapOf(
        "1.0" to lazy { PrintScriptV10 },
        "1.1" to lazy { PrintScriptV11 },
    )

    fun get(version: String): Option<InterpreterTable> {
        val lazy = tables[version.lowercase()]
        return if (lazy != null) {
            Option.Some(lazy.value)
        } else {
            Option.None
        }
    }
}
