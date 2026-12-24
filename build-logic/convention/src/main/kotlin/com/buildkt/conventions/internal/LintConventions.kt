package com.buildkt.conventions.internal

import com.android.build.api.dsl.Lint
import org.gradle.api.Project

/**
 * Runs Android Lint's built-in checks in this module. The architecture rules are Detekt's: see [configureDetekt].
 *
 * Every warning is an error, so `./gradlew lint` fails on any new finding.
 *
 * Findings that predate this gate are recorded in the module's `lint-baseline.xml` and not reported again. Only
 * modules that have that file use a baseline, since Lint fails the build when it has to create one. Fix baselined
 * findings over time and refresh with `./gradlew :module:updateLintBaseline` (an empty file starts a new baseline).
 *
 * Lint reports land in `build/reports/lint-results-*.{html,sarif}`.
 */
internal fun Project.configureLint(lint: Lint) {
    lint.abortOnError = true
    lint.warningsAsErrors = true
    file("lint-baseline.xml").takeIf { it.isFile }?.let { lint.baseline = it }
    lint.checkDependencies = false
    lint.sarifReport = true
    // These look up newer versions online, so a build would start failing whenever a library ships a release.
    // Dependabot proposes updates instead.
    lint.disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
}

/**
 * For modules without Android code (pure Kotlin and desktop), which don't run Android Lint. CI runs `lint` in every
 * affected module by path, which fails where the task doesn't exist, so they get one that does nothing.
 */
internal fun Project.registerEmptyLintTask() {
    tasks.register("lint")
}
