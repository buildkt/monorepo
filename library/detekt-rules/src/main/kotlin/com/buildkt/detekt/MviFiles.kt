package com.buildkt.detekt

import org.jetbrains.kotlin.psi.KtElement
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.psiUtil.parents

/** The MVI file conventions the rules key on: one `*Pane.kt`, `*Reducer.kt` and `*SideEffects.kt` per screen. */
internal val KtFile.isPaneFile: Boolean get() = name.endsWith("Pane.kt")

internal val KtFile.isReducerFile: Boolean get() = name.endsWith("Reducer.kt")

/**
 * Whether this element sits inside a Compose preview: a function annotated `@Preview` or a multipreview annotation
 * (`@PreviewLightDark`, `@PreviewScreenSizes`, …). Previews may use literal sample data.
 */
internal fun KtElement.isInPreview(): Boolean =
    parents.filterIsInstance<KtNamedFunction>().any { function ->
        function.annotationEntries.any { it.shortName?.asString()?.startsWith("Preview") == true }
    }
