package com.buildkt.conventions

import com.buildkt.conventions.internal.alignKotlinMetadataJvm
import com.buildkt.conventions.internal.bundle
import com.buildkt.conventions.internal.configureKmpCompose
import com.buildkt.conventions.internal.configureKmpPreviewScreenshotTests
import com.buildkt.conventions.internal.libs
import com.buildkt.conventions.internal.library
import com.buildkt.conventions.internal.sampleLayerPath
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/**
 * Multiplatform feature module (`samples/<app>/feature/<screen>`): one MVI screen shared by Android and desktop.
 *
 * - `commonMain`: the screen itself (`*Pane`, `*UiState`, `*Intent`, `*Reducer`) and the side-effect logic.
 * - `androidMain`: what the MVI code generator and Hilt need today (the `@MviSideEffects` class). KSP runs for the
 *   Android target only, so the generated ViewModel, navigation and Hilt module exist only there.
 *
 * Hilt's Gradle plugin needs `com.android.library`, so it is not applied: a library only needs Hilt's compiler, and
 * the app's aggregating task still finds the generated modules on the classpath.
 *
 * Spike (2026-12-09): see `docs/plans/2026-12-09-compose-multiplatform-feasibility.md`.
 */
class KmpFeaturePlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        configureKmpCompose()
        pluginManager.apply("com.google.devtools.ksp")
        // For the @Serializable navigation routes @MviScreen generates
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")
        pluginManager.apply("org.jlleitschuh.gradle.ktlint")

        alignKotlinMetadataJvm()

        extensions.configure<KotlinMultiplatformExtension> {
            sourceSets.getByName("commonMain").dependencies {
                // A feature sees its app's domain only, never data or another feature
                sampleLayerPath("domain")?.let { implementation(project(it)) }

                implementation(project(":library:coroutines:core"))
                implementation(project(":library:design-system:compose"))
                implementation(project(":library:mvi:annotation"))
                implementation(project(":library:mvi:core"))

                implementation(libs.library("cmp.material.icons.core"))
                implementation(libs.library("coil.compose"))
                implementation(libs.library("javax.inject"))
            }
            // The androidx artifacts in the Android bundles take their versions from the Compose BOM
            val composeBom = this@with.dependencies.platform(libs.library("androidx.compose.bom").get())
            sourceSets.getByName("androidMain").dependencies {
                implementation(composeBom)
                implementation(project(":library:activity-provider"))
                implementation(project(":library:mvi:android"))

                implementation(libs.bundle("android.feature"))
                implementation(libs.library("hilt.android"))
                implementation(libs.library("hilt.navigation.compose"))
            }
            sourceSets.getByName("androidHostTest").dependencies {
                // The Android host test doesn't inherit commonMain's plain-JVM project dependencies (desktopTest does)
                sampleLayerPath("domain")?.let { implementation(project(it)) }
                implementation(project(":library:mvi:core"))
                implementation(composeBom)
                implementation(libs.bundle("test.unit"))
                implementation(libs.bundle("test.screenshot"))
                runtimeOnly(libs.library("junit.vintage.engine"))
            }
        }

        configureKmpPreviewScreenshotTests()

        dependencies {
            add("kspAndroid", project(":library:mvi:annotation-processor"))
            add("kspAndroid", libs.library("hilt.android.compiler"))
        }
    }
}
