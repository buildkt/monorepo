package com.buildkt.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.analysis.api.components.resolveToSymbol
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.symbols.KaCallableSymbol
import org.jetbrains.kotlin.psi.KtImportDirective
import org.jetbrains.kotlin.psi.KtSimpleNameExpression

/**
 * Flags `Dispatchers.IO`, `Dispatchers.Main` and `Dispatchers.Default`.
 *
 * Inject dispatchers with the `@IoDispatcher`, `@MainDispatcher` or `@DefaultDispatcher` qualifiers from
 * `:library:coroutines:core` instead. Injected dispatchers keep threading consistent and let tests swap in a test
 * dispatcher.
 *
 * Only the module that provides the dispatchers (`:library:coroutines:di`) should reference them, with
 * `@Suppress("InjectedDispatcher")`.
 */
class InjectedDispatcher(config: Config) :
    Rule(config, "Hard-coded coroutine dispatcher"),
    RequiresAnalysisApi {

    // The reference is flagged where it's used, not where it's imported
    override fun visitImportDirective(importDirective: KtImportDirective) = Unit

    override fun visitSimpleNameExpression(expression: KtSimpleNameExpression) {
        super.visitSimpleNameExpression(expression)
        val name = expression.getReferencedName()
        val qualifier = QUALIFIERS[name] ?: return
        val declaration = analyze(expression) {
            val symbol = expression.kotlinReference?.resolveToSymbol() as? KaCallableSymbol
            symbol?.callableId?.asSingleFqName()?.asString()
        }
        if (declaration != "kotlinx.coroutines.Dispatchers.$name") return

        report(
            Finding(
                Entity.from(expression),
                "Use an injected `@$qualifier CoroutineDispatcher` instead of `Dispatchers.$name`",
            ),
        )
    }

    private companion object {
        val QUALIFIERS = mapOf(
            "IO" to "IoDispatcher",
            "Main" to "MainDispatcher",
            "Default" to "DefaultDispatcher",
        )
    }
}
