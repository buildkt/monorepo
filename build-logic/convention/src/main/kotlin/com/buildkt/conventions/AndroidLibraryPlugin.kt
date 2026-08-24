package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidLibraryPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("com.android.library")
        project.plugins.apply("org.jetbrains.dokka")
        project.plugins.apply("com.google.devtools.ksp")
        project.plugins.apply("org.jetbrains.kotlin.android")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")

        project.extensions.configure<LibraryExtension> {
            compileSdk = SDK_COMPILE

            buildTypes { release { isMinifyEnabled = false } }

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
    }

    companion object {
        const val SDK_COMPILE = 36
        const val SDK_MIN = 26
        const val JDK_VERSION = 17
    }
}
