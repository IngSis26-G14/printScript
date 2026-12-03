package interpreter

import Interpreter
import common.io.reader.env.EnvReader
import common.io.reader.input.InputReader
import common.io.writer.OutputWriter
import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.type.option.Option
import common.type.outcome.Outcome
import interpreter.internal.diagnostic.ConfigurationError
import interpreter.internal.diagnostic.Runtime
import interpreter.internal.runtime.ExecutionContext
import interpreter.internal.runtime.SymbolTable
import interpreter.internal.table.InterpreterTable
import interpreter.internal.table.InterpreterTableRegistry

class DefaultPrintScriptInterpreter : Interpreter {

    override fun interpret(
        version: String,
        nodes: Sequence<Node>,
        input: InputReader,
        output: OutputWriter,
        env: EnvReader,
    ): Sequence<Diagnostic> = sequence {
        val table = when (val option = getInterpreterTable(version)) {
            is Option.Some -> option.value
            is Option.None -> {
                yield(ConfigurationError("Unsupported language version '$version'"))
                return@sequence
            }
        }

        val context = ExecutionContext(SymbolTable(), input, output, env)

        for (node in nodes) {
            val outcome = table.dispatchStatement(node, context)
            if (outcome is Outcome.Error) {
                yield(outcome.error)
                if (outcome.error.category == Runtime) return@sequence
            }
        }
    }.constrainOnce()

    private fun getInterpreterTable(version: String): Option<InterpreterTable> {
        return InterpreterTableRegistry.get(version)
    }
}
