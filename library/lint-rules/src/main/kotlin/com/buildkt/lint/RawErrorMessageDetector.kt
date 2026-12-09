package com.buildkt.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMember
import org.jetbrains.uast.UReferenceExpression

/** Flags a Pane reading `message` / `localizedMessage` from a `Throwable` or an `AppError` to show it. */
class RawErrorMessageDetector :
    Detector(),
    SourceCodeScanner {

    override fun getApplicableReferenceNames(): List<String> = listOf("message", "localizedMessage")

    override fun visitReference(context: JavaContext, reference: UReferenceExpression, referenced: PsiElement) {
        if (!context.isPaneFile || isInPreview(reference)) return
        val owner = (referenced as? PsiMember)?.containingClass ?: return
        if (!owner.isThrowable(context) && !owner.isAppError()) return

        context.report(
            ISSUE,
            reference,
            context.getLocation(reference),
            "Don't show raw error messages: map the error type to a string resource",
        )
    }

    private fun PsiClass.isThrowable(context: JavaContext) =
        context.evaluator.extendsClass(this, "java.lang.Throwable", false)

    private fun PsiClass.isAppError(): Boolean =
        generateSequence(this) { it.containingClass }.any { it.name == "AppError" } ||
            supers.any { it.name == "AppError" }

    companion object {
        val ISSUE: Issue = Issue.create(
            id = "RawErrorMessage",
            briefDescription = "Raw error message shown in the UI",
            explanation = """
                Exception and `AppError` messages are developer diagnostics: untranslated, unreviewed, and \
                sometimes leaking internals. A Pane resolves an error to text by its type, with a `@Composable` \
                extension that maps each `AppError` case to `stringResource(...)`.
            """,
            category = Category.I18N,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(RawErrorMessageDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
