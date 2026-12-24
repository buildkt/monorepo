package com.buildkt.detekt

import dev.detekt.api.Config
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtFile

/**
 * Flags thread switching and stream I/O inside a `*Pane.kt`.
 *
 * A `*Pane` composable renders its `UiState` and forwards intents, nothing else. Reading streams, files or switching
 * dispatchers (`withContext`) inside it makes the UI untestable and can block the main thread. Send an intent and do
 * the work in the screen's `SideEffects`, which returns the result as a new intent.
 */
class PaneInlineIo(config: Config) : Rule(config, "I/O or thread switching in a Pane") {

    override fun visitKtFile(file: KtFile) {
        if (file.isPaneFile) super.visitKtFile(file)
    }

    override fun visitCallExpression(expression: KtCallExpression) {
        super.visitCallExpression(expression)
        val callee = expression.calleeExpression ?: return
        if (callee.text !in IO_CALLS || expression.isInPreview()) return

        report(
            Finding(
                Entity.from(callee),
                "Move `${callee.text}` out of the Pane: do I/O and thread switching in the screen's SideEffects",
            ),
        )
    }

    private companion object {
        val IO_CALLS = setOf("withContext", "openInputStream", "openOutputStream", "readBytes", "readText")
    }
}
