import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.buildkt.material3"

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.useJUnit()
                it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware"
            }
        }
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.activity.compose)
    api(libs.androidx.core.ktx)
    api(libs.androidx.lifecycle.runtime.ktx)
    api(libs.androidx.material3)
    api(libs.androidx.material3.icons.core)
    api(libs.androidx.material3.icons.extended)
    api(libs.androidx.ui)
    api(libs.androidx.ui.graphics)
    api(libs.androidx.ui.tooling.preview)
    implementation(libs.compose.shimmer)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.coil.svg)
    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(libs.bundles.test.unit)
    testImplementation(libs.bundles.test.screenshot)
    // The generated screenshot tests are JUnit 4; without this engine the JUnit Platform runs none of them
    testRuntimeOnly(libs.junit.vintage.engine)
}

roborazzi {
    @OptIn(ExperimentalRoborazziApi::class)
    generateComposePreviewRobolectricTests {
        enable = true
        includePrivatePreviews = true
        packages = listOf("com.buildkt.material3.components")
    }
    outputDir.set(file("snapshots"))
}
