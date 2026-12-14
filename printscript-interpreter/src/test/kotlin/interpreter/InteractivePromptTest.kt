
package interpreter

import common.io.reader.env.EnvReader
import common.io.reader.input.InputReader
import common.io.writer.OutputWriter
import common.model.diagnostic.Diagnostic
import common.model.value.Value
import common.type.option.Option
import common.type.outcome.Outcome
import lexer.PrintScriptLexer
import parser.PrintScriptParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InteractivePromptTest {

    @Test
    fun `println produces ordinary output`() {
        val events = mutableListOf<String>()

        val diagnostics = interpret(
            """println("Hello");""",
            recordingOutput(events),
            inputReader(events),
        )

        assertTrue(diagnostics.isEmpty())
        assertEquals(listOf("OUTPUT:Hello"), events)
    }

    @Test
    fun `prompt is emitted before reading input`() {
        val events = mutableListOf<String>()

        val diagnostics = interpret(
            """
            println("Welcome");
            let name: string = readInput("Name?");
            println(name);
            """.trimIndent(),
            recordingOutput(events),
            inputReader(events),
        )

        assertTrue(diagnostics.isEmpty())
        assertEquals(
            listOf(
                "OUTPUT:Welcome",
                "PROMPT:Name?",
                "INPUT",
                "OUTPUT:Ada",
            ),
            events,
        )
    }

    @Test
    fun `multiple prompts preserve execution order`() {
        val events = mutableListOf<String>()

        val diagnostics = interpret(
            """
            let first: string = readInput("First?");
            println(first);
            let second: string = readInput("Second?");
            println(second);
            """.trimIndent(),
            recordingOutput(events),
            inputReader(events),
        )

        assertTrue(diagnostics.isEmpty())
        assertEquals(
            listOf(
                "PROMPT:First?",
                "INPUT",
                "OUTPUT:Ada",
                "PROMPT:Second?",
                "INPUT",
                "OUTPUT:Ada",
            ),
            events,
        )
    }

    @Test
    fun `legacy writer receives prompts as ordinary output`() {
        val values = mutableListOf<String>()

        val output = object : OutputWriter {
            override fun write(input: Sequence<String>) {
                values.addAll(input.toList())
            }
        }

        val diagnostics = interpret(
            """
            let name: string = readInput("Name?");
            println(name);
            """.trimIndent(),
            output,
            inputReader(mutableListOf()),
        )

        assertTrue(diagnostics.isEmpty())
        assertEquals(listOf("Name?", "Ada"), values)
    }

    private fun recordingOutput(
        events: MutableList<String>,
    ): OutputWriter = object : OutputWriter {

        override fun write(input: Sequence<String>) {
            input.forEach {
                events.add("OUTPUT:$it")
            }
        }

        override fun writePrompt(prompt: String) {
            events.add("PROMPT:$prompt")
        }
    }

    private fun inputReader(
        events: MutableList<String>,
    ): InputReader = object : InputReader {

        override fun read(): Sequence<Char> {
            events.add("INPUT")
            return "Ada\n".asSequence()
        }
    }

    private fun interpret(
        source: String,
        output: OutputWriter,
        input: InputReader,
    ): List<Diagnostic> {
        val version = "1.1"

        val tokens = PrintScriptLexer()
            .lex(version, source.asSequence())
            .map {
                when (it) {
                    is Outcome.Ok -> it.value
                    is Outcome.Error -> error(it.error.format())
                }
            }.toList()

        val nodes = PrintScriptParser()
            .parse(version, tokens.asSequence())
            .map {
                when (it) {
                    is Outcome.Ok -> it.value
                    is Outcome.Error -> error(it.error.format())
                }
            }.toList()

        return DefaultPrintScriptInterpreter().interpret(
            version,
            nodes.asSequence(),
            input,
            output,
            EmptyEnv,
        ).toList()
    }

    private object EmptyEnv : EnvReader {
        override fun read(key: String): Option<Value> = Option.None
    }
}
