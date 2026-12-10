import com.github.takahirom.roborazzi.ExperimentalRoborazziApi

plugins {
    alias(libs.plugins.convention.kmp.compose.library)
    alias(libs.plugins.roborazzi)
}

kotlin {
    android {
        namespace = "com.buildkt.material3"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.cmp.runtime)
            api(libs.cmp.foundation)
            api(libs.cmp.ui)
            api(libs.cmp.material3)
            api(libs.cmp.material.icons.core)
            api(libs.cmp.material.icons.extended)
            api(libs.cmp.ui.tooling.preview)
            implementation(libs.compose.shimmer)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.okhttp)
            implementation(libs.coil.svg)
        }
        androidMain.dependencies {
            api(libs.androidx.activity.compose)
            api(libs.androidx.core.ktx)
            api(libs.androidx.lifecycle.runtime.ktx)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.bundles.test.unit)
            implementation(libs.bundles.test.screenshot)
            // The generated screenshot tests are JUnit 4; without this engine the JUnit Platform runs none of them
            runtimeOnly(libs.junit.vintage.engine)
        }
    }
}

compose.resources {
    packageOfResClass = "com.buildkt.material3.resources"
    // Features read the design system's strings through its components, never through its Res class
    publicResClass = false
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
