package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.configureAndroidLibrary
import com.buildkt.conventions.internal.configureCompose
import com.buildkt.conventions.internal.configurePreviewScreenshotTests
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Composition root (`samples/<app>/composition`): Hilt modules and the navigation graph. */
class AndroidCompositionPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        extensions.configure<LibraryExtension> {
            configureAndroidLibrary(android = this)
            configureCompose(android = this)
            configurePreviewScreenshotTests(android = this)
        }

        dependencies {
            add("implementation", project(":library:coroutines:core"))
            add("implementation", project(":library:design-system:compose"))
            add("implementation", project(":library:mvi:android"))
            add("ksp", project(":library:mvi:annotation-processor"))
        }
    }
}
