package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.bundle
import com.buildkt.conventions.internal.configureAndroidLibrary
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Data layer (`samples/<app>/data`): Room, remote data sources, sync. Implements the app's `domain`. */
class AndroidDataPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("org.jetbrains.dokka")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()
        configureModuleGraph()

        extensions.configure<LibraryExtension> {
            configureAndroidLibrary(android = this)
        }

        dependencies {
            sampleLayerPath("domain")?.let { add("implementation", project(it)) }

            add("implementation", project(":library:coroutines:core"))
            add("implementation", libs.bundle("android.data"))
            add("implementation", libs.library("hilt.android"))

            add("ksp", libs.library("room.compiler"))
            // androidx.hilt compiler, for @HiltWorker (WorkManager sync)
            add("ksp", libs.library("hilt.compiler"))

            add("testImplementation", libs.bundle("test.unit"))
        }
    }
}
