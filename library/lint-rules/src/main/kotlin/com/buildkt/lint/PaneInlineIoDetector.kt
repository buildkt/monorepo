package com.buildkt.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiMethod
import org.jetbrains.uast.UCallExpression

/** Flags thread switching and stream I/O inside a `*Pane.kt`: that work belongs in the screen's SideEffects. */
class PaneInlineIoDetector :
    Detector(),
    SourceCodeScanner {

    override fun getApplicableMethodNames(): List<String> = IO_CALLS

    override fun visitMethodCall(context: JavaContext, node: UCallExpression, method: PsiMethod) {
        if (!context.isPaneFile || isInPreview(node)) return
        context.report(
            ISSUE,
            node,
            context.getNameLocation(node),
            "Move `${method.name}` out of the Pane: do I/O and thread switching in the screen's SideEffects",
        )
    }

    companion object {
        private val IO_CALLS = listOf("withContext", "openInputStream", "openOutputStream", "readBytes", "readText")

        val ISSUE: Issue = Issue.create(
            id = "PaneInlineIo",
            briefDescription = "I/O or thread switching in a Pane",
            explanation = """
                A `*Pane` composable renders its `UiState` and forwards intents, nothing else. Reading streams, \
                files or switching dispatchers (`withContext`) inside it makes the UI untestable and can block the \
                main thread. Send an intent and do the work in the screen's `SideEffects`, which returns the result \
                as a new intent.
            """,
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(PaneInlineIoDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
