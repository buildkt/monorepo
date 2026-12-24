package com.buildkt.conventions

import com.android.build.api.dsl.Lint
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.bundle
import com.buildkt.conventions.internal.configureDetekt
import com.buildkt.conventions.internal.configureLint
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

/** Pure Kotlin (JVM) module: `samples/<app>/domain` and platform-agnostic libraries. */
class KotlinLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("org.jetbrains.kotlin.jvm")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")
        // Android Lint for JVM modules: its built-in checks cover plain Kotlin too
        project.plugins.apply("com.android.lint")

        project.configureModuleGraph()
        project.configureDetekt("detektMain")

        project.extensions.configure<Lint> {
            project.configureLint(lint = this)
        }

        project.extensions.configure<KotlinProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        }

        project.tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
        }

        project.dependencies.add("testImplementation", project.libs.bundle("test.unit"))
    }
}
