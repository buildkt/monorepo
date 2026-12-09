package com.buildkt.lint

import com.android.tools.lint.detector.api.JavaContext
import org.jetbrains.uast.UAnnotated
import org.jetbrains.uast.UElement
import org.jetbrains.uast.UMethod
import org.jetbrains.uast.getParentOfType

/** The MVI file conventions the checks key on: one `*Pane.kt`, `*Reducer.kt` and `*SideEffects.kt` per screen. */
internal val JavaContext.isPaneFile: Boolean get() = file.name.endsWith("Pane.kt")

internal val JavaContext.isReducerFile: Boolean get() = file.name.endsWith("Reducer.kt")

/**
 * Whether [element] sits inside a Compose preview: a function annotated `@Preview` or a multipreview annotation
 * (`@PreviewLightDark`, `@PreviewScreenSizes`, …). Previews may use literal sample data.
 */
internal fun isInPreview(element: UElement): Boolean {
    var method = element.getParentOfType<UMethod>()
    while (method != null) {
        if (method.isPreview()) return true
        method = method.getParentOfType<UMethod>()
    }
    return false
}

private fun UAnnotated.isPreview(): Boolean =
    uAnnotations.any { annotation ->
        val name = annotation.qualifiedName ?: return@any false
        name.substringAfterLast('.').startsWith("Preview")
    }
