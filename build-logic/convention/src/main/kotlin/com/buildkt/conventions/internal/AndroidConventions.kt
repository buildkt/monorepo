package com.buildkt.conventions.internal

import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

/**
 * Configuration every Android module shares: SDK levels, instrumentation runner,
 * JVM toolchain and bytecode version, and unit tests on the JUnit Platform with Android resources and, for
 * Robolectric, an Android runtime resolved by Gradle.
 */
internal fun Project.configureAndroidCommon(android: CommonExtension) {
    android.compileSdk {
        version = release(AndroidConfiguration.SDK_COMPILE_VERSION) {
            minorApiLevel = AndroidConfiguration.SDK_COMPILE_MINOR_VERSION
        }
    }

    configureLint(android.lint)

    android.defaultConfig.apply {
        minSdk = AndroidConfiguration.SDK_MIN_VERSION
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val javaVersion = JavaVersion.toVersion(AndroidConfiguration.JVM_TARGET_VERSION)
    android.compileOptions.apply {
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    val robolectricRuntime = registerRobolectricRuntime()
    android.testOptions.unitTests.apply {
        isIncludeAndroidResources = true
        all {
            it.configureDiscoveredTests(this@configureAndroidCommon)
            it.useRobolectricRuntime(this@configureAndroidCommon, robolectricRuntime)
        }
    }

    extensions.configure<KotlinAndroidProjectExtension> {
        jvmToolchain(jdkVersion = AndroidConfiguration.JDK_VERSION)
        compilerOptions.jvmTarget.set(JvmTarget.fromTarget(AndroidConfiguration.JVM_TARGET_VERSION.toString()))
    }
}

/**
 * [configureAndroidCommon] plus what every Android library adds: consumer R8 rules
 * (`consumer-rules.pro`) and no minification of its own release build.
 */
internal fun Project.configureAndroidLibrary(android: LibraryExtension) {
    configureAndroidCommon(android)

    android.defaultConfig.consumerProguardFiles("consumer-rules.pro")
    android.buildTypes.getByName("release").isMinifyEnabled = false
}

/** Applies the Compose compiler plugin and enables Compose for the module. */
internal fun Project.configureCompose(android: CommonExtension) {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    android.buildFeatures.compose = true
}

/**
 * Generates a Roborazzi screenshot test for every `@Preview` (private ones included) in the
 * module's namespace package, writing snapshots to the module's `snapshots/` folder.
 *
 * The namespace is read lazily, so the module's own `android { namespace = ... }` is honoured
 * without `afterEvaluate`.
 */
internal fun Project.configurePreviewScreenshotTests(android: LibraryExtension) {
    pluginManager.apply("io.github.takahirom.roborazzi")

    // The generated tests are JUnit 4 (Robolectric); the modules run on the JUnit Platform, which finds JUnit 4
    // tests only through the vintage engine. Without it, verifyRoborazzi passes having run nothing.
    dependencies.add("testRuntimeOnly", libs.library("junit.vintage.engine"))

    android.testOptions.unitTests.all {
        it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware"
    }

    extensions.configure<RoborazziExtension> {
        @OptIn(ExperimentalRoborazziApi::class)
        generateComposePreviewRobolectricTests {
            enable.set(true)
            includePrivatePreviews.set(true)
            packages.set(
                provider {
                    listOf(
                        checkNotNull(android.namespace?.takeIf { it.isNotBlank() }) {
                            "Module $path needs an android namespace for preview screenshot tests."
                        }
                    )
                }
            )
        }
        outputDir.set(file("snapshots"))
    }
}
