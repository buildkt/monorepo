package com.buildkt.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.RequiresAnalysisApi
import dev.detekt.api.Rule
import org.jetbrains.kotlin.analysis.api.components.resolveToCall
import org.jetbrains.kotlin.analysis.api.resolution.singleFunctionCallOrNull
import org.jetbrains.kotlin.analysis.api.session.analyze
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.psi.KtAnnotationEntry
import org.jetbrains.kotlin.psi.KtBinaryExpression
import org.jetbrains.kotlin.psi.KtBlockStringTemplateEntry
import org.jetbrains.kotlin.psi.KtCallElement
import org.jetbrains.kotlin.psi.KtEscapeStringTemplateEntry
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtLiteralStringTemplateEntry
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtStringTemplateExpression
import org.jetbrains.kotlin.psi.KtValueArgument
import org.jetbrains.kotlin.psi.KtValueArgumentList
import org.jetbrains.kotlin.psi.psiUtil.getStrictParentOfType

/**
 * Flags user-facing text written as a string literal:
 * - in a `*Pane.kt`, a literal passed to a text parameter (`Text("…")`, `label = "…"`, …), outside previews;
 * - in a `*Reducer.kt`, any literal with letters: a reducer maps intents to typed state, never to display text.
 *
 * User-facing text lives in `strings.xml` so it can be translated and reviewed in one place. Panes resolve resources
 * with `stringResource(...)`; reducers and side effects carry typed values (enums, `@StringRes` ids, `AppError` types)
 * that the Pane resolves. In multiplatform modules, `strings.xml` is in `composeResources` and its strings are
 * `Res.string.…`.
 *
 * Previews (`@Preview` functions) may use literal sample data.
 */
class HardcodedUiText(config: Config) :
    Rule(config, "Hard-coded user-facing text"),
    RequiresAnalysisApi {

    override fun visitKtFile(file: KtFile) {
        if (file.isPaneFile || file.isReducerFile) super.visitKtFile(file)
    }

    // Annotation arguments (`@Suppress("…")`) are never displayed
    override fun visitAnnotationEntry(annotationEntry: KtAnnotationEntry) = Unit

    override fun visitStringTemplateExpression(expression: KtStringTemplateExpression) {
        super.visitStringTemplateExpression(expression)
        if (!expression.hasLetters() || expression.isDeveloperMessage()) return

        when {
            expression.containingKtFile.isReducerFile -> report(expression, "Reducers")
            !expression.isInPreview() && expression.isTextArgument() -> report(expression, "Panes")
        }
    }

    private fun report(expression: KtStringTemplateExpression, where: String) {
        report(
            Finding(
                Entity.from(expression),
                "$where must not hard-code user-facing text: use a string resource (`stringResource(R.string.…)`, " +
                    "or `Res.string.…` in multiplatform code)",
            ),
        )
    }

    /** Letters in the literal text itself, not in the names of the values it interpolates. */
    private fun KtStringTemplateExpression.hasLetters(): Boolean =
        entries.any { entry ->
            when (entry) {
                is KtLiteralStringTemplateEntry -> entry.text.any(Char::isLetter)
                is KtEscapeStringTemplateEntry -> entry.unescapedValue.any(Char::isLetter)
                else -> false
            }
        }

    /** The literal, or the string expression it is part of, is passed to a parameter that displays text. */
    private fun KtStringTemplateExpression.isTextArgument(): Boolean {
        val argument = outermostStringExpression().parent as? KtValueArgument ?: return false
        val call = (argument.parent as? KtValueArgumentList)?.parent as? KtCallElement ?: return false

        argument.getArgumentName()?.let { return it.asName.asString() in TEXT_PARAMETERS }
        return analyze(call) {
            when (val resolved = call.resolveToCall()?.singleFunctionCallOrNull()) {
                // An unresolved call: only `Text("…")` is certain to display its first argument
                null -> call.calleeExpression?.text == "Text" && call.valueArguments.firstOrNull() == argument
                else -> {
                    val parameter = resolved.valueArgumentMapping[argument.getArgumentExpression()]
                    parameter?.name?.asString() in TEXT_PARAMETERS
                }
            }
        }
    }

    /** Messages for developers (`error("…")`, `require(…) { "…" }`), not users. */
    private fun KtStringTemplateExpression.isDeveloperMessage(): Boolean =
        getStrictParentOfType<KtCallElement>()?.calleeExpression?.text in DEVELOPER_MESSAGE_CALLS

    private fun KtStringTemplateExpression.outermostStringExpression(): KtExpression {
        var expression: KtExpression = this
        while (true) {
            val parent = expression.parent
            expression = when {
                parent is KtParenthesizedExpression -> parent
                parent is KtBinaryExpression && parent.operationToken == KtTokens.PLUS -> parent
                parent is KtBlockStringTemplateEntry -> parent.parent as KtStringTemplateExpression
                else -> return expression
            }
        }
    }

    private companion object {
        val TEXT_PARAMETERS = setOf(
            "text", "label", "title", "subtitle", "headline", "placeholder", "supportingText", "errorText",
            "message", "actionLabel", "contentDescription",
        )
        val DEVELOPER_MESSAGE_CALLS = setOf(
            "error",
            "require",
            "requireNotNull",
            "check",
            "checkNotNull",
            "TODO",
            "IllegalStateException",
            "IllegalArgumentException",
        )
    }
}
