package com.buildkt.conventions

import com.buildkt.conventions.internal.configureKmpCompose
import com.buildkt.conventions.internal.configureKmpPreviewScreenshotTests
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Compose Multiplatform library under `library/` (Android + desktop), such as the design system.
 *
 * Every `@Preview` in the module also becomes a screenshot test on the Android target.
 *
 * Part of the desktop work: see `docs/plans/2026-12-10-desktop-support-plan.md`.
 */
class KmpComposeLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        configureKmpCompose()
        pluginManager.apply("org.jetbrains.dokka")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        configureKmpPreviewScreenshotTests()
    }
}
