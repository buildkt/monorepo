package com.buildkt.conventions

import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureDetekt
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.registerEmptyLintTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

/**
 * A backend library (`library/backend/<name>`): Kotlin/JVM with kotlinx.serialization, for code that Ktor servers
 * share (HTTP setup, persistence, auth, storage, test fixtures).
 *
 * It runs the same checks as every other module without Android code: ktlint, Detekt with the architecture rules (so
 * `InjectedDispatcher` holds on the server too) and the module graph, which keeps backend libraries apart from the
 * Android ones.
 */
class BackendLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        configureModuleGraph()
        configureDetekt("detektMain")
        registerEmptyLintTask()

        extensions.configure<KotlinProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        }

        tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
        }

        dependencies {
            add("implementation", libs.library("kotlinx.coroutines.core"))
            add("testImplementation", libs.library("kotlin.test.junit5"))
            add("testImplementation", libs.library("kotlinx.coroutines.test"))
        }
    }
}
