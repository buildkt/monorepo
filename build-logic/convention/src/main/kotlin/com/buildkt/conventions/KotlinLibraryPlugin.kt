package com.buildkt.conventions

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

class KotlinLibraryPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.plugins.apply("org.jetbrains.kotlin.jvm")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")

        project.extensions.configure<KotlinProjectExtension> {
            jvmToolchain(jdkVersion = AndroidLibraryPlugin.JDK_VERSION)
        }
    }
}
