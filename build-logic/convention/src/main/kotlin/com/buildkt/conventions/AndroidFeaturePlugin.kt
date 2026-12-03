package com.buildkt.conventions

import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureDiscoveredTests
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")

        project.plugins.apply("com.android.library")
        project.plugins.apply("org.jetbrains.kotlin.plugin.compose")
        project.plugins.apply("com.google.devtools.ksp")
        project.plugins.apply("com.google.dagger.hilt.android")
        project.plugins.apply("org.jlleitschuh.gradle.ktlint")
        project.plugins.apply("io.github.takahirom.roborazzi")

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

                    all {
                        it.configureDiscoveredTests(project)
                        it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware"
                    }
                }
            }
        }

        project.extensions.configure<KotlinAndroidProjectExtension> {
            jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        }

        project.dependencies {
            add("implementation", project.project(":library:activity-provider"))
            add("implementation", project.project(":library:coroutines:core"))
            add("implementation", project.project(":library:design-system:compose"))
            add("implementation", project.project(":library:mvi:android"))
            add("ksp", project.project(":library:mvi:annotation-processor"))

            // Hilt dependencies for VM injection
            add("implementation", libs.findLibrary("hilt.android").get())
            add("ksp", libs.findLibrary("hilt.android.compiler").get())
            add("implementation", libs.findLibrary("hilt.navigation.compose").get())
        }

        project.afterEvaluate {
            val androidExtension = extensions.findByType(LibraryExtension::class.java)
            val moduleNamespace = androidExtension?.namespace

            extensions.configure<RoborazziExtension> {
                @OptIn(ExperimentalRoborazziApi::class)
                generateComposePreviewRobolectricTests {
                    enable.set(true)
                    includePrivatePreviews.set(true)

                    if (!moduleNamespace.isNullOrBlank()) {
                        packages.set(listOf(moduleNamespace))
                    }
                }
                outputDir.set(file("snapshots"))
            }
        }
    }
}
