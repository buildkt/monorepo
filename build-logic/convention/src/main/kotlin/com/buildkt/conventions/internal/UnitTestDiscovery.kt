package com.buildkt.conventions.internal

import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test

/**
 * Configures JUnit Platform discovery for Android unit tests.
 *
 * Modules such as `:library:coroutines:di` have no handwritten tests, but the
 * Android Gradle Plugin still compiles generated `R` classes into the unit-test
 * variant when a dependency (Hilt) ships resources. Gradle 9.9 treats those
 * classes as test sources and fails the task when JUnit discovers nothing.
 */
internal fun Test.configureDiscoveredTests(project: Project) {
    useJUnitPlatform()

    val handwrittenTests = project.fileTree(project.file("src/test")) {
        include("**/*.kt", "**/*.java")
    }
    if (handwrittenTests.isEmpty) {
        failOnNoDiscoveredTests.set(false)
    }
}
