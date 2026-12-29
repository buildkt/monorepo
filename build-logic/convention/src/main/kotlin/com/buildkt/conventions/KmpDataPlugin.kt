package com.buildkt.conventions

import androidx.room.gradle.RoomExtension
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.android.build.api.dsl.Lint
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
 * - `commonMain`: the Room database, its DAOs, entities and migrations, and the Ktor client with its data sources.
 *   Room's compiler runs for each target.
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
            // Hilt's compilers generate Java, which isn't compiled otherwise: without its Hilt module, WorkManager
            // couldn't create the sync worker
            extensions.configure<KotlinMultiplatformAndroidLibraryTarget> { withJava() }

            sourceSets.getByName("commonMain").dependencies {
                sampleLayerPath("domain")?.let { implementation(project(it)) }
                // The app's API contract (routes, DTOs, error codes), shared with its server, when it has one
                sampleLayerPath("api-contract")?.let { implementation(project(it)) }

                implementation(project(":library:coroutines:core"))
                implementation(libs.library("kotlinx.coroutines.core"))
                implementation(libs.library("room.runtime"))
                implementation(libs.library("room.paging"))
                implementation(libs.library("androidx.datastore.preferences"))
                implementation(libs.library("androidx.paging.common"))
                implementation(libs.library("javax.inject"))
                implementation(libs.library("kotlinx.serialization.json"))
                implementation(libs.library("ktor.client.core"))
                implementation(libs.library("ktor.client.content.negotiation"))
                implementation(libs.library("ktor.client.logging"))
                // Both targets run on a JVM, so they share the engine
                implementation(libs.library("ktor.client.okhttp"))
                implementation(libs.library("ktor.serialization.kotlinx.json"))
            }
            sourceSets.getByName("androidMain").dependencies {
                implementation(libs.bundle("android.data"))
                implementation(libs.library("hilt.android"))
            }
            sourceSets.getByName("${DESKTOP_TARGET}Main").dependencies {
                implementation(libs.library("androidx.sqlite.bundled"))
            }
            sourceSets.getByName("commonTest").dependencies {
                implementation(libs.library("ktor.client.mock"))
                // For tests that also run on Robolectric, which only runs JUnit 4
                implementation(libs.library("junit"))
            }
            sourceSets.getByName("androidHostTest").dependencies {
                // The Android host test doesn't inherit commonMain's plain-JVM project dependencies (desktopTest does)
                sampleLayerPath("domain")?.let { implementation(project(it)) }
                sampleLayerPath("api-contract")?.let { implementation(project(it)) }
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

        // Room's generated code uses Room's internal API. On Android, lint skips generated code by itself. commonMain is
        // still checked there; the only code that loses this check is desktopMain
        // TrulyRandom is about Android 4.3 and older
        extensions.configure<Lint> { disable += setOf("RestrictedApi", "TrulyRandom") }

        dependencies {
            // The version the apps run with. The data libraries ask for an older one, whose lint checks no longer load
            constraints.add("androidMainImplementation", libs.library("androidx.lifecycle.runtime.ktx"))

            add("kspAndroid", libs.library("room.compiler"))
            add("kspDesktop", libs.library("room.compiler"))
            // For the WorkManager workers; AndroidDataPlugin explains why both are needed
            add("kspAndroid", libs.library("hilt.compiler"))
            add("kspAndroid", libs.library("hilt.android.compiler"))
        }
    }
}
