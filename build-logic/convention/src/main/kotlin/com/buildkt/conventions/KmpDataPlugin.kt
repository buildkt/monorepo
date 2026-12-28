package com.buildkt.conventions

import androidx.room.gradle.RoomExtension
import com.android.build.api.variant.HasHostTests
import com.android.build.api.variant.KotlinMultiplatformAndroidComponentsExtension
import com.buildkt.conventions.internal.DESKTOP_TARGET
import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.bundle
import com.buildkt.conventions.internal.configureKmpLibrary
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Multiplatform data layer (`samples/<app>/data`), the counterpart of [AndroidDataPlugin] for apps with a desktop app.
 *
 * - `commonMain`: the Room database, its DAOs, entities and migrations. Room's compiler runs for each target.
 * - `androidMain`: what still needs Android, such as WorkManager and Credential Manager. Room uses the phone's SQLite.
 * - `desktopMain`: Room uses the SQLite bundled with the app, as a JVM has none of its own.
 *
 * Both targets export the schema to `schemas/`, and Room fails the build if they differ.
 *
 * Part of the desktop work: see `docs/plans/2026-12-10-desktop-support-plan.md`.
 */
class KmpDataPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        configureKmpLibrary()
        pluginManager.apply("org.jetbrains.dokka")
        pluginManager.apply("com.google.devtools.ksp")
        pluginManager.apply("androidx.room")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()

        extensions.configure<RoomExtension> {
            schemaDirectory("$projectDir/schemas")
        }
        // The Android migration tests read the exported schemas as assets
        extensions.configure<KotlinMultiplatformAndroidComponentsExtension> {
            onVariants { variant ->
                (variant as HasHostTests).hostTests.values.forEach {
                    it.sources.assets?.addStaticSourceDirectory("$projectDir/schemas")
                }
            }
        }

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                sampleLayerPath("domain")?.let { implementation(project(it)) }

                implementation(project(":library:coroutines:core"))
                implementation(libs.library("kotlinx.coroutines.core"))
                implementation(libs.library("room.runtime"))
                implementation(libs.library("room.paging"))
                implementation(libs.library("androidx.paging.common"))
            }
            sourceSets.getByName("androidMain").dependencies {
                implementation(libs.bundle("android.data"))
                implementation(libs.library("hilt.android"))
            }
            sourceSets.getByName("${DESKTOP_TARGET}Main").dependencies {
                implementation(libs.library("androidx.sqlite.bundled"))
            }
            sourceSets.getByName("androidHostTest").dependencies {
                // The Android host test doesn't inherit commonMain's plain-JVM project dependencies (desktopTest does)
                sampleLayerPath("domain")?.let { implementation(project(it)) }
                implementation(libs.bundle("test.unit"))
                implementation(libs.library("room.testing"))
                runtimeOnly(libs.library("junit.vintage.engine"))
            }
            sourceSets.getByName("${DESKTOP_TARGET}Test").dependencies {
                implementation(libs.library("room.testing"))
                // Room's MigrationTestHelper is a JUnit 4 rule
                runtimeOnly(libs.library("junit.vintage.engine"))
            }
        }

        dependencies {
            add("kspAndroid", libs.library("room.compiler"))
            add("kspDesktop", libs.library("room.compiler"))
            // For the WorkManager workers; AndroidDataPlugin explains why both are needed
            add("kspAndroid", libs.library("hilt.compiler"))
            add("kspAndroid", libs.library("hilt.android.compiler"))
        }
    }
}
