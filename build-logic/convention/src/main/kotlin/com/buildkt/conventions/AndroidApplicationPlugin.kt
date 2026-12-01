package com.buildkt.conventions

import com.android.build.api.dsl.ApplicationExtension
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
                version = release(AndroidConfiguration.sdkCompile) {
                    minorApiLevel = AndroidConfiguration.sdkCompileMinor
                }
            }

            defaultConfig {
                minSdk = AndroidConfiguration.sdkMin
                targetSdk = AndroidConfiguration.sdkCompile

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
                    all { it.useJUnitPlatform() }
                }
            }
        }

        project.extensions.configure<KotlinAndroidProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.jdkVersion)
        }

        project.dependencies {
            add("implementation", project.project(":library:activity-provider"))
            add("implementation", project.project(":library:coroutines:di"))
            add("implementation", project.project(":library:design-system"))
            add("implementation", project.project(":library:mvi:android"))
        }
    }
}
