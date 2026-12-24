package com.buildkt.conventions

import androidx.room.gradle.RoomExtension
import com.android.build.api.dsl.LibraryExtension
import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.bundle
import com.buildkt.conventions.internal.configureAndroidLibrary
import com.buildkt.conventions.internal.configureModuleGraph
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/**
 * Data layer (`samples/<app>/data`): Room, remote data sources, sync. Implements the app's `domain`.
 *
 * Room exports each database version's schema to the module's `schemas/` folder, which is checked in: a schema change
 * then shows up in review, and migration tests (Robolectric, `MigrationTestHelper`) read the old versions from it.
 */
class AndroidDataPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("org.jetbrains.dokka")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("androidx.room")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()
        configureModuleGraph()

        extensions.configure<LibraryExtension> {
            configureAndroidLibrary(android = this)

            // Migration tests run on Robolectric, so the unit tests need the exported schemas as assets
            sourceSets.getByName("test").assets.directories.add("schemas")
        }

        extensions.configure<RoomExtension> {
            schemaDirectory("$projectDir/schemas")
        }

        dependencies {
            sampleLayerPath("domain")?.let { add("implementation", project(it)) }
            // The app's API contract (routes, DTOs, error codes), shared with its server, when it has one
            sampleLayerPath("api-contract")?.let { add("implementation", project(it)) }

            add("implementation", project(":library:coroutines:core"))
            add("implementation", libs.bundle("android.data"))
            add("implementation", libs.library("hilt.android"))

            add("ksp", libs.library("room.compiler"))
            // androidx.hilt compiler, for @HiltWorker (WorkManager sync): it generates each worker's `@InstallIn`
            // module (`SyncWorker_HiltModule`)
            add("ksp", libs.library("hilt.compiler"))
            // Hilt's own compiler, which gives those generated modules the aggregation metadata
            // (`hilt_aggregated_deps`) that puts them in the app's component. Without it HiltWorkerFactory knows no
            // workers, and WorkManager falls back to reflection, which can't build an @AssistedInject worker.
            add("ksp", libs.library("hilt.android.compiler"))

            add("testImplementation", libs.bundle("test.unit"))
            add("testImplementation", libs.library("room.testing"))
            add("testRuntimeOnly", libs.library("junit.vintage.engine"))
        }
    }
}
