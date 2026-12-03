import common.type.outcome.Outcome
import lexer.PrintScriptLexer
import parser.PrintScriptParser
import kotlin.test.Test
import kotlin.test.assertTrue

class LanguageVersionTest {
    @Test
    fun `version 1_0 rejects newer syntax even with version 1_1 tokens`() {
        val sources = listOf(
            "const n: number = 1;",
            "let flag: boolean = true;",
            "println(true);",
            "if (flag) { println(1); }",
            "println(readInput('prompt'));",
            "println(readEnv('NAME'));",
        )
        for (source in sources) {
            val tokens = PrintScriptLexer().lex("1.1", source.asSequence()).map {
                when (it) {
                    is Outcome.Ok -> it.value
                    is Outcome.Error -> error(it.error.format())
                }
            }
            assertTrue(
                PrintScriptParser().parse("1.0", tokens).any { it is Outcome.Error },
                source,
            )
        }
    }
}
