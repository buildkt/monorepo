package com.buildkt.conventions

import com.android.build.api.dsl.ApplicationExtension
import com.buildkt.conventions.internal.AndroidConfiguration
import com.buildkt.conventions.internal.configureAndroidCommon
import com.buildkt.conventions.internal.configureCompose
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Launcher application (`samples/<app>/app`, showcase apps). */
class AndroidApplicationPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("com.google.dagger.hilt.android")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        extensions.configure<ApplicationExtension> {
            configureAndroidCommon(android = this)
            configureCompose(android = this)

            defaultConfig {
                targetSdk = AndroidConfiguration.SDK_COMPILE_VERSION
                vectorDrawables { useSupportLibrary = true }
            }

            packaging {
                resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
            }
        }

        dependencies {
            add("implementation", project(":library:activity-provider"))
            add("implementation", project(":library:coroutines:di"))
            add("implementation", project(":library:design-system:compose"))
            add("implementation", project(":library:mvi:android"))
        }
    }
}
