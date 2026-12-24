package com.buildkt.conventions

import com.android.build.api.dsl.Lint
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureLint
import com.buildkt.conventions.internal.configureModuleGraph
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

/** Pure Kotlin (JVM) module: `samples/<app>/domain` and platform-agnostic libraries. */
class KotlinLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("org.jetbrains.kotlin.jvm")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")
        // Android Lint for JVM modules, so the architecture checks run here too
        project.plugins.apply("com.android.lint")

        project.configureModuleGraph()

        project.extensions.configure<Lint> {
            project.configureLint(lint = this)
        }

        project.extensions.configure<KotlinJvmProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)

            val jvmTargetVersion = AndroidConfiguration.JVM_TARGET_VERSION.toString()
            compilerOptions {
                jvmTarget.set(JvmTarget.fromTarget(jvmTargetVersion))
                // Also hide the JDK's newer APIs, which would compile but be missing at runtime on the target version
                freeCompilerArgs.add("-Xjdk-release=$jvmTargetVersion")
            }
        }

        project.tasks.withType(JavaCompile::class.java).configureEach {
            options.release.set(AndroidConfiguration.JVM_TARGET_VERSION)
        }

        project.tasks.withType(Test::class.java).configureEach {
            useJUnitPlatform()
        }
    }
}
