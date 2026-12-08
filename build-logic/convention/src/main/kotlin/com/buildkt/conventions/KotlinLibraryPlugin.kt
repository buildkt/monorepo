package com.buildkt.conventions

import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureModuleGraph
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

class KotlinLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("org.jetbrains.kotlin.jvm")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")

        project.configureModuleGraph()

        project.extensions.configure<KotlinProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        }

        project.tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
        }
    }
}
