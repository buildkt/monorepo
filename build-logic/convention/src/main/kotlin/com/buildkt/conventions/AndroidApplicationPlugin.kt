package com.buildkt.conventions

import com.android.build.api.dsl.ApplicationExtension
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.configureAndroidCommon
import com.buildkt.conventions.internal.configureCompose
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Launcher application (`samples/<app>/app`, showcase apps).
 *
 * Inside a sample app it also adds the app's `composition` module, the only module an app depends on.
 */
class AndroidApplicationPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()
        configureModuleGraph()

        extensions.configure<ApplicationExtension> {
            configureAndroidCommon(android = this)
            configureCompose(android = this)

            defaultConfig {
                targetSdk = AndroidConfiguration.SDK_COMPILE_VERSION
                vectorDrawables { useSupportLibrary = true }
            }

            buildTypes.getByName("release") {
                isMinifyEnabled = false
                isShrinkResources = false
                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            }

            packaging {
                resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
            }
        }

        dependencies {
            sampleLayerPath("composition")?.let { add("implementation", project(it)) }

            add("implementation", project(":library:activity-provider"))
            add("implementation", project(":library:coroutines:di"))
            add("implementation", project(":library:design-system:compose"))
            add("implementation", project(":library:mvi:android"))

            add("implementation", libs.library("hilt.android"))
            add("ksp", libs.library("hilt.android.compiler"))
            add("debugImplementation", libs.library("androidx.ui.tooling"))
        }
    }
}
