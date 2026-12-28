package com.buildkt.conventions.internal

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import com.android.build.api.dsl.Lint
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.util.PatternFilterable
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.jetbrains.compose.ComposeExtension
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

/** Name of the desktop (JVM) target: its source sets are `desktopMain` and `desktopTest`. */
internal const val DESKTOP_TARGET = "desktop"

/** The task that runs the Android target's unit tests on this machine, Robolectric and Roborazzi included. */
private const val ANDROID_HOST_TEST_TASK = "testAndroidHostTest"

/**
 * A Compose Multiplatform module: [configureKmpLibrary] plus Compose, on the versions the Android-only modules use.
 */
internal fun Project.configureKmpCompose() {
    configureKmpLibrary()
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    pluginManager.apply("org.jetbrains.compose")

    extensions.configure<KotlinMultiplatformExtension> {
        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            // Compose resources (Res.string.…) are packaged as Android resources
            androidResources.enable = true
        }

        sourceSets.getByName("commonMain").dependencies {
            implementation(libs.library("cmp.runtime"))
            implementation(libs.library("cmp.foundation"))
            implementation(libs.library("cmp.ui"))
            implementation(libs.library("cmp.material3"))
            implementation(libs.library("cmp.components.resources"))
            implementation(libs.library("cmp.ui.tooling.preview"))
        }
        // On Android, the JetBrains artifacts are the androidx ones. The BOM keeps them on the version the Android-only
        // modules use; see the version policy at composeMultiplatform in libs.versions.toml
        val composeBom = this@configureKmpCompose.dependencies.platform(libs.library("androidx.compose.bom").get())
        sourceSets.getByName("androidMain").dependencies { implementation(composeBom) }
    }

    configureResClass()
}

/**
 * A multiplatform module with two targets: Android (AGP's `com.android.kotlin.multiplatform.library`, the only
 * way AGP 9 builds a multiplatform Android library) and desktop (JVM).
 *
 * Both targets run on a JVM, so `commonMain` may still use JVM-only libraries such as `javax.inject` or the plain
 * Kotlin/JVM modules (`mvi:core`, `domain`). That leniency ends the day a non-JVM target (web, iOS) is added.
 *
 * The module sets its own namespace in `kotlin { android { namespace = "…" } }`.
 */
internal fun Project.configureKmpLibrary() {
    pluginManager.apply("org.jetbrains.kotlin.multiplatform")
    pluginManager.apply("com.android.kotlin.multiplatform.library")
    // Without it the module has no `lint` task: AGP's multiplatform plugin only registers lint's building blocks, and
    // `./gradlew :module:lint` would silently run lintAnalyzeAndroidHostTest instead
    pluginManager.apply("com.android.lint")

    configureModuleGraph()
    // Each covers commonMain and its target's own source set
    configureDetekt("detektMainAndroid", "detektMain${DESKTOP_TARGET.replaceFirstChar(Char::uppercase)}")
    // For the desktop target; the Android target has its own lint block, below
    extensions.configure<Lint> { configureLint(lint = this) }

    excludeGeneratedSourcesFromKtlint()

    extensions.configure<KotlinMultiplatformExtension> {
        jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)

        extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
            compileSdk {
                version = release(AndroidConfiguration.SDK_COMPILE_VERSION) {
                    minorApiLevel = AndroidConfiguration.SDK_COMPILE_MINOR_VERSION
                }
            }
            minSdk = AndroidConfiguration.SDK_MIN_VERSION
            withHostTest { isIncludeAndroidResources = true }
            configureLint(lint = lint)
        }

        jvm(DESKTOP_TARGET)

        sourceSets.getByName("commonTest").dependencies {
            implementation(libs.library("kotlin.test.junit5"))
            implementation(libs.library("kotlinx.coroutines.test"))
        }
    }

    configureKmpTests()
}

/**
 * ktlint lints every Kotlin source directory, including the Res accessors Compose resources generate. The tasks that
 * read the sources (runKtlintCheckOver…, runKtlintFormatOver…) aren't SourceTasks, but are [PatternFilterable].
 */
internal fun Project.excludeGeneratedSourcesFromKtlint() {
    tasks.matching { it is PatternFilterable && it.name.contains("ktlint", ignoreCase = true) }.configureEach {
        (this as PatternFilterable).exclude { it.file.invariantSeparatorsPath.contains("/build/generated/") }
    }
}

private fun Project.configureKmpTests() {
    val robolectricRuntime = registerRobolectricRuntime(testDependencies = "androidHostTestImplementation")

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        if (name == ANDROID_HOST_TEST_TASK) {
            systemProperty("robolectric.pixelCopyRenderMode", "hardware")
            useRobolectricRuntime(this@configureKmpTests, robolectricRuntime)
        }
    }

    // CI runs `test` in every kind of module. The multiplatform plugin has only one task per target and `allTests`,
    // so without this `./gradlew test` would skip the module without failing
    tasks.register("test") {
        group = "verification"
        description = "Runs the tests of every target."
        dependsOn("allTests")
    }
}

/**
 * The generated `Res` class goes to `<namespace>.resources` and is internal to the module, as `R` is per module on
 * Android. Without this, Compose names the package after the root project and module path, and the root project's
 * name is its checkout folder, so imports would change between clones and worktrees. A module that sets
 * `compose.resources { packageOfResClass = … }` itself keeps its value.
 */
private fun Project.configureResClass() {
    val resources = extensions.getByType<ComposeExtension>().extensions.getByType<ResourcesExtension>()
    resources.publicResClass = false
    afterEvaluate {
        if (resources.packageOfResClass.isEmpty()) {
            val namespace = extensions.getByType<KotlinMultiplatformExtension>()
                .extensions.getByType<KotlinMultiplatformAndroidLibraryExtension>().namespace
            checkNotNull(namespace) { "Module $path needs a namespace in kotlin { android { } }." }
            resources.packageOfResClass = "$namespace.resources"
        }
    }
}

/**
 * The multiplatform counterpart of [configurePreviewScreenshotTests]: a Roborazzi test for every `@Preview` in the
 * module's namespace package, rendered on the Android target (Robolectric), snapshots in `snapshots/`.
 */
internal fun Project.configureKmpPreviewScreenshotTests() {
    pluginManager.apply("io.github.takahirom.roborazzi")

    extensions.configure<KotlinMultiplatformExtension> {
        sourceSets.getByName("androidHostTest").dependencies {
            implementation(libs.bundle("test.unit"))
            implementation(libs.bundle("test.screenshot"))
            // The generated tests are JUnit 4; without this engine the JUnit Platform finds none of them
            runtimeOnly(libs.library("junit.vintage.engine"))
        }
    }

    val android = extensions.getByType<KotlinMultiplatformExtension>()
        .extensions.getByType<KotlinMultiplatformAndroidLibraryExtension>()

    extensions.configure<RoborazziExtension> {
        @OptIn(ExperimentalRoborazziApi::class)
        generateComposePreviewRobolectricTests {
            enable.set(true)
            includePrivatePreviews.set(true)
            packages.set(
                provider {
                    listOf(
                        checkNotNull(android.namespace?.takeIf { it.isNotBlank() }) {
                            "Module $path needs a namespace in kotlin { android { } } for preview screenshot tests."
                        },
                    )
                },
            )
        }
        outputDir.set(file("snapshots"))
    }
}
