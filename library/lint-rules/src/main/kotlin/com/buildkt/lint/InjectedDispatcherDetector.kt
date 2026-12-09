package com.buildkt.lint

import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.android.tools.lint.detector.api.SourceCodeScanner
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMember
import org.jetbrains.uast.UReferenceExpression

/** Flags `Dispatchers.IO`, `Dispatchers.Main` and `Dispatchers.Default`: inject a qualified dispatcher instead. */
class InjectedDispatcherDetector :
    Detector(),
    SourceCodeScanner {

    override fun getApplicableReferenceNames(): List<String> = QUALIFIERS.keys.toList()

    override fun visitReference(context: JavaContext, reference: UReferenceExpression, referenced: PsiElement) {
        val member = referenced as? PsiMember ?: return
        if (member.containingClass?.qualifiedName != DISPATCHERS) return

        val name = reference.resolvedName?.removePrefix("get") ?: return
        val qualifier = QUALIFIERS[name] ?: return
        context.report(
            ISSUE,
            reference,
            context.getLocation(reference),
            "Use an injected `@$qualifier CoroutineDispatcher` instead of `Dispatchers.$name`",
        )
    }

    companion object {
        private const val DISPATCHERS = "kotlinx.coroutines.Dispatchers"
        private val QUALIFIERS = mapOf(
            "IO" to "IoDispatcher",
            "Main" to "MainDispatcher",
            "Default" to "DefaultDispatcher",
        )

        val ISSUE: Issue = Issue.create(
            id = "InjectedDispatcher",
            briefDescription = "Hard-coded coroutine dispatcher",
            explanation = """
                Inject dispatchers with the `@IoDispatcher`, `@MainDispatcher` or `@DefaultDispatcher` qualifiers \
                from `:library:coroutines:core` instead of using `Dispatchers.IO`, `Dispatchers.Main` or \
                `Dispatchers.Default` directly. Injected dispatchers keep threading consistent and let tests swap in \
                a test dispatcher.

                Only the module that provides the dispatchers (`:library:coroutines:di`) should reference them, with \
                `@Suppress("InjectedDispatcher")`.
            """,
            category = Category.CORRECTNESS,
            priority = 6,
            severity = Severity.ERROR,
            implementation = Implementation(InjectedDispatcherDetector::class.java, Scope.JAVA_FILE_SCOPE),
        )
    }
}
