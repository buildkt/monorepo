package com.buildkt.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.analysis.api.components.resolveToSymbol
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.analysis.api.symbols.KaClassSymbol
import org.jetbrains.kotlin.analysis.api.symbols.containingDeclaration
import org.jetbrains.kotlin.analysis.api.types.allSupertypes
import org.jetbrains.kotlin.analysis.api.types.symbol
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtSimpleNameExpression

/**
 * Flags a Pane reading `message` / `localizedMessage` from a `Throwable` or an `AppError` to show it.
 *
 * Exception and `AppError` messages are developer diagnostics: untranslated, unreviewed, and sometimes leaking
 * internals. A Pane resolves an error to text by its type, with a `@Composable` extension that maps each `AppError`
 * case to `stringResource(...)`.
 */
class RawErrorMessage(config: Config) :
    Rule(config, "Raw error message shown in the UI"),
    RequiresAnalysisApi {

    override fun visitKtFile(file: KtFile) {
        if (file.isPaneFile) super.visitKtFile(file)
    }

    override fun visitSimpleNameExpression(expression: KtSimpleNameExpression) {
        super.visitSimpleNameExpression(expression)
        if (expression.getReferencedName() !in MESSAGE_PROPERTIES || expression.isInPreview()) return
        if (!expression.isDeclaredByError()) return

        report(
            Finding(
                Entity.from(expression),
                "Don't show raw error messages: map the error type to a string resource",
            ),
        )
    }

    /** The property belongs to a `Throwable`, an `AppError`, or a class nested in `AppError`. */
    private fun KtSimpleNameExpression.isDeclaredByError(): Boolean =
        analyze(this) {
            val owner = kotlinReference?.resolveToSymbol()?.containingDeclaration as? KaClassSymbol ?: return false
            val supertypes = owner.superTypes.flatMap { listOf(it) + it.allSupertypes }.mapNotNull { it.symbol }
            val enclosing = generateSequence(owner.containingDeclaration) { it.containingDeclaration }

            (supertypes + owner).any { it.classId?.asFqNameString() in THROWABLES } ||
                (supertypes + owner + enclosing.filterIsInstance<KaClassSymbol>())
                    .any { it.classId?.shortClassName?.asString() == "AppError" }
        }

    private companion object {
        val MESSAGE_PROPERTIES = setOf("message", "localizedMessage")
        val THROWABLES = setOf("kotlin.Throwable", "java.lang.Throwable")
    }
}
