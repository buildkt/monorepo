package com.buildkt.conventions

import com.android.build.api.dsl.Lint
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureLint
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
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
 * It runs the same checks as every other module: ktlint, Android Lint with the architecture rules (via
 * `com.android.lint`, so `InjectedDispatcher` holds on the server too) and the module graph, which keeps backend
 * libraries apart from the Android ones.
 */
class BackendLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")
        pluginManager.apply("com.android.lint")

        configureModuleGraph()

        extensions.configure<Lint> {
            configureLint(lint = this)
            // Checks about old Android platform bugs, meaningless on a server JVM
            disable += ANDROID_ONLY_CHECKS
        }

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

    private companion object {
        /** `TrulyRandom`: `SecureRandom` on Android 4.3 and older. */
        val ANDROID_ONLY_CHECKS = setOf("TrulyRandom")
    }
}
