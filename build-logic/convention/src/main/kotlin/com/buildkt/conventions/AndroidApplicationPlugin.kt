package com.buildkt.conventions

import com.android.build.api.dsl.ApplicationExtension
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureDiscoveredTests
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidApplicationPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        project.plugins.apply("com.android.application")
        project.plugins.apply("com.google.devtools.ksp")
        project.plugins.apply("com.google.dagger.hilt.android")
        project.plugins.apply("org.jetbrains.kotlin.plugin.compose")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")

        project.extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(AndroidConfiguration.SDK_COMPILE_VERSION) {
                    minorApiLevel = AndroidConfiguration.SDK_COMPILE_MINOR_VERSION
                }
            }

            defaultConfig {
                minSdk = AndroidConfiguration.SDK_MIN_VERSION
                targetSdk = AndroidConfiguration.SDK_COMPILE_VERSION

                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

                vectorDrawables {
                    useSupportLibrary = true
                }
            }

            buildFeatures {
                compose = true
            }

            packaging {
                resources {
                    excludes += "/META-INF/{AL2.0,LGPL2.1}"
                }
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
            add("implementation", project.project(":library:activity-provider"))
            add("implementation", project.project(":library:coroutines:di"))
            add("implementation", project.project(":library:design-system:compose"))
            add("implementation", project.project(":library:mvi:android"))
        }
    }
}
