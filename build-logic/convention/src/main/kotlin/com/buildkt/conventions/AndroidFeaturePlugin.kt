package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.configureAndroidLibrary
import com.buildkt.conventions.internal.configureCompose
import com.buildkt.conventions.internal.configurePreviewScreenshotTests
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/** Feature module (`samples/<app>/feature/<screen>`): one MVI screen. */
class AndroidFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")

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
            add("implementation", project(":library:activity-provider"))
            add("implementation", project(":library:coroutines:core"))
            add("implementation", project(":library:design-system:compose"))
            add("implementation", project(":library:mvi:android"))
            add("ksp", project(":library:mvi:annotation-processor"))

            // Hilt, for the generated ViewModels and SideEffects injection
            add("implementation", libs.findLibrary("hilt.android").get())
            add("ksp", libs.findLibrary("hilt.android.compiler").get())
            add("implementation", libs.findLibrary("hilt.navigation.compose").get())
        }
    }
}
