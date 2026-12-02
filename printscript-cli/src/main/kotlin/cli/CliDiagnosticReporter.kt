package cli

import common.io.reporter.DiagnosticReporter
import common.model.diagnostic.Diagnostic
import common.model.span.Span
import java.io.IOException
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path

class CliDiagnosticReporter(
    private val output: PrintStream,
    private val source: Path? = null,
) : DiagnosticReporter {
    var hasDiagnostics: Boolean = false
        private set

    override fun report(diagnostic: Diagnostic) {
        hasDiagnostics = true
        output.println(diagnostic.format())
        val span = diagnostic.span ?: return
        val path = source ?: return
        showSource(path, span)
    }

    private fun showSource(path: Path, span: Span) {
        if (span.start.line < 1 || span.start.column < 1) return
        try {
            // Read only as far as the diagnostic; do not retain the whole source.
            val line = Files.newBufferedReader(path).use { reader ->
                reader.lineSequence().drop(span.start.line - 1).firstOrNull()
            } ?: return
            val start = (span.start.column - 1).coerceAtMost(line.length)
            val end = if (span.end.line == span.start.line) {
                (span.end.column - 1).coerceIn(start, line.length)
            } else {
                line.length
            }
            val prefix = line.take(start).replace("\t", "    ")
            val marked = line.substring(start, end).replace("\t", "    ")
            val gutter = span.start.line.toString()
            output.println("  --> $path:${span.start.line}:${span.start.column}")
            output.println("$gutter | ${line.replace("\t", "    ")}")
            output.println("${" ".repeat(gutter.length)} | ${" ".repeat(prefix.length)}${"^".repeat(marked.length.coerceAtLeast(1))}")
        } catch (_: IOException) {
            // The diagnostic remains useful if the source is no longer available.
        }
    }
}
