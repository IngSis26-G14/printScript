package linter

import Linter
import common.model.diagnostic.Diagnostic
import common.model.node.Node
import common.model.rule.Rule
import common.type.outcome.Outcome
import linter.rule.AstLintRule
import linter.table.RuleRegistry

class PrintScriptLinter : Linter {

    override fun lint(
        version: String,
        nodes: Sequence<Node>,
        rules: Collection<Rule>,
    ): Sequence<Diagnostic> {
        return sequence {
            when (val table = getRules(version, rules)) {
                is Outcome.Ok -> yieldAll(lintNodes(nodes, table.value))
                is Outcome.Error -> yield(table.error)
            }
        }
    }

    private fun getRules(
        version: String,
        rules: Collection<Rule>,
    ): Outcome<List<AstLintRule>, Diagnostic> = RuleRegistry.get(version, rules)

    private fun lintNodes(
        nodes: Sequence<Node>,
        table: List<AstLintRule>,
    ): Sequence<Diagnostic> {
        return sequence {
            for (node in nodes) {
                yieldAll(collectDiagnostics(node, table))
            }
        }
    }

    private fun collectDiagnostics(
        node: Node,
        table: List<AstLintRule>,
    ): Sequence<Diagnostic> {
        return sequence {
            for (rule in table) {
                yieldAll(rule.check(node))
            }

            if (node is Node.Composite) {
                for (child in node.children) {
                    yieldAll(collectDiagnostics(child, table))
                }
            }
        }
    }
}
