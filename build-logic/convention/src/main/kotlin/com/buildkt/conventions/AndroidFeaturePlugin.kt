package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.bundle
import com.buildkt.conventions.internal.configureAndroidLibrary
import com.buildkt.conventions.internal.configureCompose
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.configurePreviewScreenshotTests
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Feature module (`samples/<app>/feature/<screen>`): one MVI screen.
 *
 * Adds everything a screen needs, including the app's `domain` module, so a feature build file is
 * just its plugins, its namespace and any screen-specific library.
 */
class AndroidFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        // For the @Serializable navigation routes @MviScreen generates
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()
        configureModuleGraph()

        extensions.configure<LibraryExtension> {
            configureAndroidLibrary(android = this)
            configureCompose(android = this)
            configurePreviewScreenshotTests(android = this)
        }

        dependencies {
            // A feature sees its app's domain only, never data or another feature
            sampleLayerPath("domain")?.let { add("implementation", project(it)) }

            add("implementation", project(":library:activity-provider"))
            add("implementation", project(":library:coroutines:core"))
            add("implementation", project(":library:design-system:compose"))
            add("implementation", project(":library:mvi:android"))
            add("ksp", project(":library:mvi:annotation-processor"))

            add("implementation", libs.bundle("android.feature"))
            add("debugImplementation", libs.library("androidx.ui.tooling"))

            // Hilt, for the generated ViewModels and SideEffects injection
            add("implementation", libs.library("hilt.android"))
            add("ksp", libs.library("hilt.android.compiler"))
            add("implementation", libs.library("hilt.navigation.compose"))

            add("testImplementation", libs.bundle("test.unit"))
            add("testImplementation", libs.bundle("test.screenshot"))
        }
    }
}
