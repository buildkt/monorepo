package com.buildkt.conventions

import com.android.build.gradle.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("com.android.library")
        project.plugins.apply("org.jetbrains.kotlin.android")
        project.plugins.apply("org.jetbrains.kotlin.plugin.compose")
        project.plugins.apply("com.google.devtools.ksp")

        project.extensions.configure<LibraryExtension> {
            compileSdk = AndroidLibraryPlugin.SDK_COMPILE

            defaultConfig {
                minSdk = AndroidLibraryPlugin.SDK_MIN

                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                consumerProguardFiles("consumer-rules.pro")
            }

            buildTypes {
                release {
                    isMinifyEnabled = false
                }
            }

            buildFeatures {
                compose = true
            }

            testOptions {
                unitTests {
                    isIncludeAndroidResources = true
                }
            }
        }

        project.extensions.configure<KotlinAndroidProjectExtension> {
            jvmToolchain(jdkVersion = AndroidLibraryPlugin.JDK_VERSION)
        }

        project.dependencies {
            add("implementation", project.project(":library:mvi:android"))
            add("implementation", project.project(":library:design-system"))
            add("ksp", project.project(":library:mvi:annotation-processor"))
        }
    }
}
