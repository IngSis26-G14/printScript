package cli

import common.io.reporter.DiagnosticReporter
import common.model.diagnostic.Diagnostic
import java.io.IOException
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path

class CliDiagnosticReporter(
    private val output: PrintStream,
    private val sourcePath: Path? = null,
) : DiagnosticReporter {
    var hasDiagnostics: Boolean = false
        private set

    override fun report(diagnostic: Diagnostic) {
        hasDiagnostics = true
        // Progress is printed on the current line with carriage returns.
        output.println()
        output.println(diagnostic.format())
        val span = diagnostic.span ?: return
        val path = sourcePath ?: return
        if (span.start.line < 1 || span.start.column < 1) return
        val line = readLine(path, span.start.line) ?: return
        val start = (span.start.column - 1).coerceAtMost(line.length)
        val end = if (span.end.line == span.start.line) {
            (span.end.column - 1).coerceIn(start, line.length)
        } else {
            line.length
        }
        val prefix = line.take(start).replace("\t", "    ")
        val width = line.substring(start, end).replace("\t", "    ").length.coerceAtLeast(1)
        val gutter = span.start.line.toString()
        output.println("--> $path:${span.start.line}:${span.start.column}")
        output.println("$gutter | ${line.replace("\t", "    ")}")
        output.println("${" ".repeat(gutter.length)} | ${" ".repeat(prefix.length)}${"^".repeat(width)}")
    }

    private fun readLine(path: Path, number: Int): String? = try {
        Files.newBufferedReader(path).use { reader ->
            reader.lineSequence().drop(number - 1).firstOrNull()
        }
    } catch (_: IOException) {
        // Keep the original diagnostic if the source became unavailable.
        null
    }
}
