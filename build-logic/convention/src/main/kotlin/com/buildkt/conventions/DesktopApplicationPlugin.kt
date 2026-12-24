package com.buildkt.conventions

import com.android.build.api.dsl.Lint
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureLint
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.excludeGeneratedSourcesFromKtlint
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposePlugin
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/**
 * Desktop app (`samples/<app>/desktop`): a Compose Desktop (JVM) entry point and composition root for the app's
 * multiplatform features. The module sets `compose.desktop.application.mainClass` and
 * `compose.resources.packageOfResClass` itself.
 *
 * Part of the desktop work: see `docs/plans/2026-12-10-desktop-support-plan.md`.
 */
class DesktopApplicationPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        pluginManager.apply("org.jetbrains.compose")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")
        // Android Lint for JVM modules, so the architecture checks run here too
        pluginManager.apply("com.android.lint")

        configureModuleGraph()
        excludeGeneratedSourcesFromKtlint()
        extensions.configure<Lint> { configureLint(lint = this) }

        extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        }
        tasks.withType<Test>().configureEach { useJUnitPlatform() }

        dependencies {
            sampleLayerPath("domain")?.let { add("implementation", project(it)) }

            add("implementation", project(":library:coroutines:core"))
            add("implementation", project(":library:design-system:compose"))
            add("implementation", project(":library:mvi:core"))

            add("implementation", ComposePlugin.DesktopDependencies.currentOs)
            add("implementation", libs.library("cmp.components.resources"))
            add("implementation", libs.library("coil.compose"))
            // Dispatchers.Main on desktop is the Swing event thread
            add("implementation", libs.library("kotlinx.coroutines.swing"))
            add("implementation", libs.library("kotlinx.coroutines.core"))

            add("testImplementation", libs.library("kotlin.test.junit5"))
            add("testImplementation", libs.library("kotlinx.coroutines.test"))
        }
    }
}
