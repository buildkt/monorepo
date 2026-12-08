package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.configureAndroidLibrary
import com.buildkt.conventions.internal.configureModuleGraph
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Plain Android library under `library/`. */
class AndroidLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("org.jetbrains.dokka")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()
        configureModuleGraph()

        extensions.configure<LibraryExtension> {
            configureAndroidLibrary(android = this)
        }
    }
}
