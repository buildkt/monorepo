package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.AndroidLibraryPlugin.Companion.JDK_VERSION
import com.buildkt.conventions.AndroidLibraryPlugin.Companion.SDK_COMPILE
import com.buildkt.conventions.AndroidLibraryPlugin.Companion.SDK_MIN
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidDataPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("com.android.library")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("org.jetbrains.kotlin.android")
        project.plugins.apply("com.google.devtools.ksp")
        project.plugins.apply("org.jetbrains.kotlin.plugin.serialization")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")

        project.extensions.configure<LibraryExtension> {
            compileSdk = SDK_COMPILE

            defaultConfig {
                minSdk = SDK_MIN

                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                consumerProguardFiles("consumer-rules.pro")
            }

            testOptions {
                unitTests {
                    isIncludeAndroidResources = true

                    all { it.useJUnitPlatform() }
                }
            }

            project.extensions.configure<KotlinAndroidProjectExtension> { jvmToolchain(jdkVersion = JDK_VERSION) }
        }

        project.extensions.configure<KotlinAndroidProjectExtension> {
            jvmToolchain(jdkVersion = JDK_VERSION)
        }

        project.dependencies {
            // Common modules
            add("implementation", project.project(":library:coroutines:core"))
        }
    }
}
