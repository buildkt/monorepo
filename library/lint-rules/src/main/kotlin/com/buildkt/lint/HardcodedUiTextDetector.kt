package com.buildkt.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.ULiteralExpression
import org.jetbrains.uast.UParenthesizedExpression
import org.jetbrains.uast.UPolyadicExpression
import org.jetbrains.uast.getParentOfType

/**
 * Flags user-facing text written as a string literal:
 * - in a `*Pane.kt`, a literal passed to a text parameter (`Text("…")`, `label = "…"`, …), outside previews;
 * - in a `*Reducer.kt`, any literal with letters: a reducer maps intents to typed state, never to display text.
 */
class HardcodedUiTextDetector :
    Detector(),
    SourceCodeScanner {

    override fun getApplicableUastTypes(): List<Class<out UElement>> = listOf(ULiteralExpression::class.java)

    override fun createUastHandler(context: JavaContext): UElementHandler? {
        if (!context.isPaneFile && !context.isReducerFile) return null
        return object : UElementHandler() {
            override fun visitLiteralExpression(node: ULiteralExpression) {
                val text = node.value as? String ?: return
                if (text.none(Char::isLetter) || isDeveloperMessage(node)) return

                when {
                    context.isReducerFile -> report(context, node, "Reducers")
                    !isInPreview(node) && isTextArgument(context, node) -> report(context, node, "Panes")
                }
            }
        }
    }

    private fun report(context: JavaContext, node: ULiteralExpression, where: String) {
        context.report(
            ISSUE,
            node,
            context.getLocation(node),
            "$where must not hard-code user-facing text: use a string resource (`stringResource(R.string.…)`, or " +
                "`Res.string.…` in multiplatform code)",
        )
    }

    /** The literal, or the string template it is part of, is passed to a parameter that displays text. */
    private fun isTextArgument(context: JavaContext, literal: ULiteralExpression): Boolean {
        val argument = outermostStringExpression(literal)
        val call = argument.uastParent as? UCallExpression ?: return false
        val method = call.resolve()
        if (method == null) {
            return call.methodName == "Text" && call.valueArguments.firstOrNull() == argument
        }
        val parameter = context.evaluator.computeArgumentMapping(call, method)[argument] ?: return false
        return parameter.name in TEXT_PARAMETERS || (method.name == "Text" && parameter.name == "text")
    }

    /** Messages for developers (`error("…")`, `require(…) { "…" }`), not users. */
    private fun isDeveloperMessage(literal: ULiteralExpression): Boolean {
        val call = literal.getParentOfType<UCallExpression>() ?: return false
        return call.methodName in DEVELOPER_MESSAGE_CALLS
    }

    private fun outermostStringExpression(literal: ULiteralExpression): UExpression {
        var expression: UExpression = literal
        while (true) {
            val parent = expression.uastParent
            expression = when (parent) {
                is UPolyadicExpression, is UParenthesizedExpression -> parent as UExpression
                else -> return expression
            }
        }
    }

    companion object {
        private val TEXT_PARAMETERS = setOf(
            "text", "label", "title", "subtitle", "headline", "placeholder", "supportingText", "errorText",
            "message", "actionLabel", "contentDescription",
        )
        private val DEVELOPER_MESSAGE_CALLS = setOf(
            "error",
            "require",
            "requireNotNull",
            "check",
            "checkNotNull",
            "TODO",
            "IllegalStateException",
            "IllegalArgumentException",
        )

        val ISSUE: Issue = Issue.create(
            id = "HardcodedUiText",
            briefDescription = "Hard-coded user-facing text",
            explanation = """
                User-facing text lives in `strings.xml` so it can be translated and reviewed in one place. \
                Panes resolve resources with `stringResource(...)`; reducers and side effects carry typed values \
                (enums, `@StringRes` ids, `AppError` types) that the Pane resolves. In multiplatform modules, \
                `strings.xml` is in `composeResources` and its strings are `Res.string.…`.

                Previews (`@Preview` functions) may use literal sample data.
            """,
            category = Category.I18N,
            priority = 5,
            severity = Severity.ERROR,
            implementation = Implementation(HardcodedUiTextDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
