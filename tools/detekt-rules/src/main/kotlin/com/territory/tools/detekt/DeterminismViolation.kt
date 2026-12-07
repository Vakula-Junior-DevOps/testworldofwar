package com.territory.tools.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.KtNodeTypes
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtUserType
import java.net.URI

/**
 * Забороняє в детермінованій симуляції все, що дає різний результат на різних пристроях
 * або між запусками (CLAUDE.md правило 2, ARCHITECTURE.md §3.5):
 * `Float`/`Double` (типи, літерали, `toFloat`/`toDouble`), `Random` (будь-який, крім власного xorshift),
 * `HashMap`/`HashSet` (порядок ітерації не гарантований) і системний час.
 *
 * Перевірка синтаксична (без type resolution): ловить імена, тож обійти її можна
 * лише навмисно — наприклад, через typealias.
 */
class DeterminismViolation(
    config: Config,
) : Rule(
        config,
        "Float/Double, Random, HashMap/HashSet and system time are forbidden in the deterministic simulation.",
        URI("https://github.com/Vakula-Junior-DevOps/testworldofwar/blob/main/CLAUDE.md"),
    ) {
    override fun visitUserType(type: KtUserType) {
        super.visitUserType(type)
        val name = type.referencedName ?: return
        if (name in FORBIDDEN_TYPES) report(type, "type $name")
    }

    override fun visitConstantExpression(expression: KtConstantExpression) {
        super.visitConstantExpression(expression)
        if (expression.node.elementType == KtNodeTypes.FLOAT_CONSTANT) {
            report(expression, "floating-point literal ${expression.text}")
        }
    }

    override fun visitImportDirective(importDirective: KtImportDirective) {
        super.visitImportDirective(importDirective)
        val path = importDirective.importedFqName?.asString() ?: return
        if (FORBIDDEN_IMPORT_PREFIXES.any {
                path == it ||
                    path.startsWith(
                        "$it.",
                    )
            }
        ) {
            report(importDirective, "import $path")
        }
    }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val name = (expression.calleeExpression as? KtNameReferenceExpression)?.getReferencedName() ?: return
        if (name in FORBIDDEN_CALLS) report(expression, "call $name()")
    }

    override fun visitReferenceExpression(expression: org.jetbrains.kotlin.psi.KtReferenceExpression) {
        super.visitReferenceExpression(expression)
        val name = (expression as? KtNameReferenceExpression)?.getReferencedName() ?: return
        // `Random.nextInt()`, `kotlin.random.Random` — посилання на об'єкт, а не виклик.
        if (name in FORBIDDEN_RECEIVERS && expression.parent !is KtCallExpression) report(expression, "reference $name")
    }

    private fun report(
        element: KtElement,
        what: String,
    ) {
        report(Finding(Entity.from(element), "Non-deterministic $what in the simulation (CLAUDE.md rule 2)."))
    }

    private companion object {
        val FORBIDDEN_TYPES = setOf("Float", "Double", "Random", "HashMap", "HashSet")
        val FORBIDDEN_CALLS =
            setOf(
                "Random",
                "HashMap",
                "HashSet",
                "hashMapOf",
                "hashSetOf",
                "toFloat",
                "toDouble",
                "currentTimeMillis",
                "nanoTime",
            )
        val FORBIDDEN_RECEIVERS = setOf("Random", "System", "Instant", "Clock", "LocalDateTime")
        val FORBIDDEN_IMPORT_PREFIXES =
            listOf(
                "kotlin.random",
                "java.util.Random",
                "java.util.HashMap",
                "java.util.HashSet",
                "kotlin.collections.HashMap",
                "kotlin.collections.HashSet",
                "java.time",
                "kotlin.time",
                "java.util.concurrent.ThreadLocalRandom",
            )
    }
}
