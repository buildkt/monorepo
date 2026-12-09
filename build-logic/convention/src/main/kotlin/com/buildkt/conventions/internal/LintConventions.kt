package com.buildkt.conventions.internal

import com.android.build.api.dsl.Lint
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** The module holding the monorepo's custom lint checks (architecture rules). */
internal const val LINT_RULES_PROJECT = ":library:lint-rules"

/**
 * Runs the architecture lint checks from `:library:lint-rules` in this module, on top of Android Lint's own.
 *
 * The custom issues are errors, so `./gradlew lint` fails on a violation. Lint reports land in
 * `build/reports/lint-results-*.{html,sarif}`.
 */
internal fun Project.configureLint(lint: Lint) {
    lint.abortOnError = true
    lint.checkDependencies = false
    lint.sarifReport = true

    if (path != LINT_RULES_PROJECT) {
        dependencies { add("lintChecks", project(LINT_RULES_PROJECT)) }
    }
}
