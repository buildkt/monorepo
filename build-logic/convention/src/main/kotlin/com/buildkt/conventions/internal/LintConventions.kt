package com.buildkt.conventions.internal

import com.android.build.api.dsl.Lint
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** The module holding the monorepo's custom lint checks (architecture rules). */
internal const val LINT_RULES_PROJECT = ":library:lint-rules"

/**
 * Runs the architecture lint checks from `:library:lint-rules` in this module, on top of Android Lint's own.
 *
 * The custom issues are errors, and so is every warning, so `./gradlew lint` fails on any new finding.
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

    if (path != LINT_RULES_PROJECT) {
        dependencies { add("lintChecks", project(LINT_RULES_PROJECT)) }
    }
}
