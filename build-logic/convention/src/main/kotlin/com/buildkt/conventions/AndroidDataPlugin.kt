package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureDiscoveredTests
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidDataPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("com.android.library")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("com.google.devtools.ksp")
        project.plugins.apply("org.jetbrains.kotlin.plugin.serialization")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")

        project.extensions.configure<LibraryExtension> {
            compileSdk {
                version = release(AndroidConfiguration.SDK_COMPILE_VERSION) {
                    minorApiLevel = AndroidConfiguration.SDK_COMPILE_MINOR_VERSION
                }
            }

            defaultConfig {
                minSdk = AndroidConfiguration.SDK_MIN_VERSION

                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                consumerProguardFiles("consumer-rules.pro")
            }

            testOptions {
                unitTests {
                    isIncludeAndroidResources = true

                    all { it.configureDiscoveredTests(project) }
                }
            }
        }

        project.extensions.configure<KotlinAndroidProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        }

        project.dependencies {
            // Common modules
            add("implementation", project.project(":library:coroutines:core"))
        }
    }
}
