import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

plugins {
    alias(libs.plugins.convention.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.buildkt.feature.restaurants"

    android {
        testOptions {
            unitTests {
                isIncludeAndroidResources = true
                all { it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware" }
            }
        }
    }
}

dependencies {
    implementation(projects.library.mvi.android)
    implementation(projects.library.designSystem)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.icons.core)
    implementation(libs.androidx.material3.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.paging.compose)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.compose.shimmer)
    implementation(libs.hilt.navigation.compose)

    debugImplementation(libs.androidx.ui.tooling)

    ksp(projects.library.mvi.annotationProcessor)

    testImplementation(libs.androidx.paging.common)
    testImplementation(libs.androidx.ui.test.junit4)
    testImplementation(libs.junit)
    testImplementation(libs.preview.scanner.compose)
    testImplementation(libs.preview.scanner.roborazzi)
    testImplementation(libs.robolectric)
}

roborazzi {
    @OptIn(ExperimentalRoborazziApi::class)
    generateComposePreviewRobolectricTests {
        enable = true
        packages = listOf("com.buildkt.feature.restaurants")
    }
    outputDir.set(file("screenshots"))
}