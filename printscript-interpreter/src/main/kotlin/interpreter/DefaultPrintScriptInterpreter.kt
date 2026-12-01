package interpreter

import Interpreter
import common.io.reader.env.EnvReader
import common.io.reader.input.InputReader
import common.io.writer.OutputWriter
import common.model.diagnostic.Diagnostic
import common.model.node.Node
import interpreter.internal.ExpressionEvaluator
import interpreter.internal.RuntimeReader
import interpreter.internal.StatementExecutor
import interpreter.internal.SymbolTable
import interpreter.internal.diagnostic.Runtime

class DefaultPrintScriptInterpreter : Interpreter {
    override fun interpret(
        nodes: Sequence<Node>,
        input: InputReader,
        output: OutputWriter,
        env: EnvReader,
    ): Sequence<Diagnostic> = sequence {
        val symbols = SymbolTable()
        val evaluator = ExpressionEvaluator(symbols, RuntimeReader(input, output, env))
        val executor = StatementExecutor(symbols, evaluator, output)

        nodes.forEach { node ->
            executor.execute(node)?.let {
                yield(it)
                if (it.category == Runtime) return@sequence
            }
        }
    }.constrainOnce()
}
