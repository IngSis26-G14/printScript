package interpreter.internal.util

import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.span.Span
import common.model.value.StringValue
import common.type.outcome.Outcome
import interpreter.internal.diagnostic.InterpreterDiagnostic
import interpreter.internal.diagnostic.Runtime
import interpreter.internal.diagnostic.Semantic

internal fun Node.childList(): List<Node>? = (this as? Node.Composite)?.children?.toList()

internal fun Node.leafText(): String? = ((this as? Node.Leaf)?.value as? StringValue)?.value

internal fun malformed(node: Node): Outcome<Nothing, Diagnostic> =
    semanticError("Malformed '${node.type}' node", node.span)

internal fun semanticError(message: String, span: Span?): Outcome<Nothing, Diagnostic> =
    Outcome.Error(InterpreterDiagnostic(message, Semantic, span))

internal fun runtimeError(message: String, span: Span?): Outcome<Nothing, Diagnostic> =
    Outcome.Error(InterpreterDiagnostic(message, Runtime, span))
