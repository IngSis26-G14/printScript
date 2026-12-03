package interpreter.internal.runtime

import common.io.reader.env.EnvReader
import common.io.reader.input.InputReader
import common.io.writer.OutputWriter

internal class ExecutionContext(
    val symbols: SymbolTable,
    val input: InputReader,
    val output: OutputWriter,
    val env: EnvReader,
)
