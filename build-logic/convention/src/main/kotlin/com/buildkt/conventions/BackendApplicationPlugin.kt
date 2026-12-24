package com.buildkt.conventions

import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * A Ktor server (`samples/<app>/server`): a [BackendLibraryPlugin] module that is also a runnable `application`.
 *
 * Adds the app's `api-contract`, `library/backend/core`, Logback at runtime and the backend test fixtures. The module
 * sets its own `application { mainClass }`. `./gradlew :samples:<app>:server:run` starts it locally;
 * `installDist` builds the distribution the Dockerfile copies.
 */
class BackendApplicationPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply(BackendLibraryPlugin::class.java)
        pluginManager.apply("application")

        dependencies {
            sampleLayerPath("api-contract")?.let { add("implementation", project(it)) }
            add("implementation", project(":library:backend:core"))
            add("runtimeOnly", libs.library("logback.classic"))

            add("testImplementation", project(":library:backend:testing"))
            add("testImplementation", libs.library("ktor.server.test.host"))
            add("testImplementation", libs.library("ktor.client.content.negotiation"))
            add("testImplementation", libs.library("ktor.serialization.kotlinx.json"))
        }
    }
}
