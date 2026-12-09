package com.buildkt.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API
import com.android.tools.lint.detector.api.Issue

/**
 * The monorepo's architecture rules as Android Lint checks.
 *
 * Module-level rules (a feature never depends on `data`, `domain` is a leaf) are enforced by the build's
 * `assertModuleGraph` task instead: a dependency that isn't declared can't be imported.
 */
class ArchitectureIssueRegistry : IssueRegistry() {

    override val issues: List<Issue> = listOf(
        InjectedDispatcherDetector.ISSUE,
        PaneInlineIoDetector.ISSUE,
        HardcodedUiTextDetector.ISSUE,
        RawErrorMessageDetector.ISSUE,
    )

    override val api: Int = CURRENT_API

    override val minApi: Int = 10

    override val vendor: Vendor = Vendor(
        vendorName = "BuildKT monorepo",
        identifier = "com.buildkt:lint-rules",
        feedbackUrl = "https://github.com/buildkt/monorepo/issues",
    )
}
